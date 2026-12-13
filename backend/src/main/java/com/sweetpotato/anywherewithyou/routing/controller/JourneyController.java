package com.sweetpotato.anywherewithyou.routing.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Journey;
import com.sweetpotato.anywherewithyou.routing.service.JourneyService;

@RestController
@RequestMapping("/journeys")
public class JourneyController {
	private final JourneyService service;

	public JourneyController(JourneyService service) {
		this.service = service;
	}

	@GetMapping
	public List<Journey> findJourneys(@RequestParam double originLat,
			@RequestParam double originLon, @RequestParam double destLat,
			@RequestParam double destLon) {
		return service.findJourneys(new GeoPoint(originLat, originLon),
				new GeoPoint(destLat, destLon));
	}
}
