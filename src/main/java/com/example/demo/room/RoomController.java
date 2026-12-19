package com.example.demo.room;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RoomController {

	private final RoomRepository roomRepository;

	public RoomController(RoomRepository roomRepository) {
		this.roomRepository = roomRepository;
	}

	@GetMapping("/")
	public String homePage(Model model) {
		model.addAttribute("rooms", roomRepository.findAll(Sort.by("name")));
		return "room/home";
	}

}
