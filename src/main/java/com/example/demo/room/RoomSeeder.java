package com.example.demo.room;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RoomSeeder implements ApplicationRunner {

	private static final List<String> SEED_ROOM_NAMES = List.of("Room A101", "Room B202", "Seminar Room C303");

	private final RoomRepository roomRepository;

	public RoomSeeder(RoomRepository roomRepository) {
		this.roomRepository = roomRepository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		seed();
	}

	@Transactional
	public void seed() {
		for (String name : SEED_ROOM_NAMES) {
			if (roomRepository.findByName(name).isEmpty()) {
				roomRepository.save(new Room(name));
			}
		}
	}

}
