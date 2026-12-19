package com.example.demo.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.demo.room.Room;
import com.example.demo.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingRulesTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	RoomRepository roomRepository;

	@Autowired
	BookingRepository bookingRepository;

	@Test
	void rejectsBookingWhenEndTimeIsNotAfterStartTime() throws Exception {
		Room room = roomRepository.findAll()
			.stream()
			.filter(r -> r.getName().equals("Room A101"))
			.findFirst()
			.orElseThrow();
		long bookingsBefore = bookingRepository.count();

		mockMvc
			.perform(post("/bookings").param("roomId", room.getId().toString())
				.param("bookerName", "Ada Lovelace")
				.param("startTime", "2026-12-19T11:00")
				.param("endTime", "2026-12-19T10:00"))
			.andExpect(status().isOk())
			.andExpect(view().name("booking/book"))
			.andExpect(model().attributeHasFieldErrors("bookingForm", "endTime"))
			.andExpect(content().string(containsString("End time must be after start time")))
			.andExpect(content().string(containsString("Room A101")));

		assertThat(bookingRepository.count()).isEqualTo(bookingsBefore);
	}

	@Test
	void rejectsOverlappingBookingForSameRoom() throws Exception {
		Room room = roomRepository.findAll()
			.stream()
			.filter(r -> r.getName().equals("Room A101"))
			.findFirst()
			.orElseThrow();
		long bookingsBefore = bookingRepository.count();

		mockMvc
			.perform(post("/bookings").param("roomId", room.getId().toString())
				.param("bookerName", "Ada Lovelace")
				.param("startTime", "2026-12-19T10:00")
				.param("endTime", "2026-12-19T11:00"))
			.andExpect(status().is3xxRedirection());

		mockMvc
			.perform(post("/bookings").param("roomId", room.getId().toString())
				.param("bookerName", "Grace Hopper")
				.param("startTime", "2026-12-19T10:30")
				.param("endTime", "2026-12-19T11:30"))
			.andExpect(status().isOk())
			.andExpect(view().name("booking/book"))
			.andExpect(model().attributeHasFieldErrors("bookingForm", "startTime"))
			.andExpect(content().string(containsString("Room is already booked for that time slot")));

		assertThat(bookingRepository.count()).isEqualTo(bookingsBefore + 1);
	}

	@Test
	void allowsBackToBackSlotsInSameRoom() throws Exception {
		Room room = roomRepository.findAll()
			.stream()
			.filter(r -> r.getName().equals("Room A101"))
			.findFirst()
			.orElseThrow();

		mockMvc
			.perform(post("/bookings").param("roomId", room.getId().toString())
				.param("bookerName", "Ada Lovelace")
				.param("startTime", "2026-12-19T10:00")
				.param("endTime", "2026-12-19T11:00"))
			.andExpect(status().is3xxRedirection());

		mockMvc
			.perform(post("/bookings").param("roomId", room.getId().toString())
				.param("bookerName", "Grace Hopper")
				.param("startTime", "2026-12-19T11:00")
				.param("endTime", "2026-12-19T12:00"))
			.andExpect(status().is3xxRedirection());
	}

	@Test
	void allowsSameTimeSlotInDifferentRoom() throws Exception {
		Room roomA = roomRepository.findAll()
			.stream()
			.filter(r -> r.getName().equals("Room A101"))
			.findFirst()
			.orElseThrow();
		Room roomB = roomRepository.findAll()
			.stream()
			.filter(r -> r.getName().equals("Room B202"))
			.findFirst()
			.orElseThrow();

		mockMvc
			.perform(post("/bookings").param("roomId", roomA.getId().toString())
				.param("bookerName", "Ada Lovelace")
				.param("startTime", "2026-12-19T10:00")
				.param("endTime", "2026-12-19T11:00"))
			.andExpect(status().is3xxRedirection());

		mockMvc
			.perform(post("/bookings").param("roomId", roomB.getId().toString())
				.param("bookerName", "Grace Hopper")
				.param("startTime", "2026-12-19T10:00")
				.param("endTime", "2026-12-19T11:00"))
			.andExpect(status().is3xxRedirection());
	}

}
