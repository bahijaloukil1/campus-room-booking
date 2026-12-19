package com.example.demo.room;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RoomSeedingTest {

	@Autowired
	RoomRepository roomRepository;

	@Autowired
	RoomSeeder roomSeeder;

	@Test
	void seedsMissingRoomsOnceAndNeverDuplicatesThem() {
		roomRepository.deleteAll();

		roomSeeder.seed();

		assertThat(roomRepository.count()).isEqualTo(3);
		assertThat(roomNames()).containsExactlyInAnyOrder("Room A101", "Room B202", "Seminar Room C303");

		roomSeeder.seed();
		roomSeeder.seed();

		assertThat(roomRepository.count()).isEqualTo(3);
		assertThat(roomNames()).containsExactlyInAnyOrder("Room A101", "Room B202", "Seminar Room C303");
	}

	private List<String> roomNames() {
		return roomRepository.findAll().stream().map(Room::getName).toList();
	}

}
