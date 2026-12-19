package com.example.demo.booking;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookingPageTest {

	@Autowired
	MockMvc mockMvc;

	@Test
	void bookingPageListsRoomsAndShowsBookingForm() throws Exception {
		mockMvc.perform(get("/book"))
			.andExpect(status().isOk())
			.andExpect(view().name("booking/book"))
			.andExpect(model().attributeExists("rooms"))
			.andExpect(content().string(containsString("Room A101")))
			.andExpect(content().string(containsString("name=\"roomId\"")))
			.andExpect(content().string(containsString("name=\"bookerName\"")))
			.andExpect(content().string(containsString("name=\"startTime\"")))
			.andExpect(content().string(containsString("name=\"endTime\"")));
	}

}
