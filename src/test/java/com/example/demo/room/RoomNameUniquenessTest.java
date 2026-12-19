package com.example.demo.room;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

@SpringBootTest
class RoomNameUniquenessTest {

	@Autowired
	RoomRepository roomRepository;

	@Test
	void rejectsSavingTwoRoomsWithTheSameName() {
		assertThatThrownBy(() -> roomRepository.saveAndFlush(new Room("Room A101")))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

}
