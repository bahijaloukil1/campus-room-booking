package com.example.demo.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.room.Room;
import com.example.demo.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingCreationTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	RoomRepository roomRepository;

	@Test
	void createsBookingAndShowsConfirmation() throws Exception {
		Room room = roomRepository.findAll()
			.stream()
			.filter(r -> r.getName().equals("Room A101"))
			.findFirst()
			.orElseThrow();

		MvcResult result = mockMvc
			.perform(post("/bookings").param("roomId", room.getId().toString())
				.param("bookerName", "Ada Lovelace")
				.param("startTime", "2026-12-19T10:00")
				.param("endTime", "2026-12-19T11:00"))
			.andExpect(status().is3xxRedirection())
			.andReturn();

		String confirmationUrl = result.getResponse().getRedirectedUrl();
		assertThat(confirmationUrl).matches("/bookings/\\d+");

		mockMvc.perform(get(confirmationUrl))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Room A101")))
			.andExpect(content().string(containsString("Ada Lovelace")))
			.andExpect(content().string(containsString("2026-12-19T10:00")))
			.andExpect(content().string(containsString("2026-12-19T11:00")));
	}

}
