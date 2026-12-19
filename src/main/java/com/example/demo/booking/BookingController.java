package com.example.demo.booking;

import com.example.demo.room.Room;
import com.example.demo.room.RoomRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookingController {

	private final RoomRepository roomRepository;

	private final BookingRepository bookingRepository;

	public BookingController(RoomRepository roomRepository, BookingRepository bookingRepository) {
		this.roomRepository = roomRepository;
		this.bookingRepository = bookingRepository;
	}

	@GetMapping("/book")
	public String bookingPage(Model model) {
		model.addAttribute("rooms", roomRepository.findAll());
		model.addAttribute("bookingForm", new BookingForm());
		return "booking/book";
	}

	@PostMapping("/bookings")
	public String createBooking(@Valid @ModelAttribute("bookingForm") BookingForm form, BindingResult bindingResult,
			Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("rooms", roomRepository.findAll());
			return "booking/book";
		}
		if (!form.getEndTime().isAfter(form.getStartTime())) {
			bindingResult.rejectValue("endTime", "invalid.range", "End time must be after start time");
			model.addAttribute("rooms", roomRepository.findAll());
			return "booking/book";
		}
		if (bookingRepository.existsByRoomIdAndStartTimeLessThanAndEndTimeGreaterThan(form.getRoomId(),
				form.getEndTime(), form.getStartTime())) {
			bindingResult.rejectValue("startTime", "overlap", "Room is already booked for that time slot");
			model.addAttribute("rooms", roomRepository.findAll());
			return "booking/book";
		}
		Room room = roomRepository.findById(form.getRoomId()).orElseThrow();
		Booking booking = bookingRepository.save(
				new Booking(room, form.getBookerName(), form.getStartTime(), form.getEndTime()));
		redirectAttributes.addAttribute("id", booking.getId());
		return "redirect:/bookings/{id}";
	}

	@GetMapping("/bookings/{id}")
	public String bookingConfirmation(@PathVariable Long id, Model model) {
		Booking booking = bookingRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		model.addAttribute("booking", booking);
		return "booking/confirmation";
	}

}
