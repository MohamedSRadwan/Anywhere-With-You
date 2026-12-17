package com.sweetpotato.anywherewithyou.routing.osm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Downloads drivable roads for a bounding box from Overpass and keeps the raw response in a file,
 * so re-runs do not hit the public server again. Delete the cache file to force a fresh download.
 */
@Component
public class OverpassClient {

	private static final Logger log = LoggerFactory.getLogger(OverpassClient.class);

	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
	private final ObjectMapper mapper;
	private final String endpoint;

	public OverpassClient(ObjectMapper mapper,
	                      @Value("${osm.import.overpass-url:https://overpass-api.de/api/interpreter}") String endpoint) {
		this.mapper = mapper;
		this.endpoint = endpoint;
	}

	/** @param bbox south,west,north,east in decimal degrees */
	public JsonNode fetch(String bbox, Path cache) throws IOException, InterruptedException {
		if (Files.exists(cache) && Files.size(cache) > 0) {
			log.info("Using cached Overpass response {}", cache);
			return mapper.readTree(cache.toFile());
		}
		String ql = """
				[out:json][timeout:300];
				way["highway"~"^((motorway|trunk|primary|secondary|tertiary)(_link)?|unclassified|residential)$"]
				   ["motor_vehicle"!="no"]["access"!~"^(no|private)$"]
				   (%s);
				(._;>;);
				out body;
				""".formatted(bbox);
		HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
				.timeout(Duration.ofMinutes(6))
				.header("User-Agent", "anywherewithyou-dev/1.0 (osm import)")
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(BodyPublishers.ofString("data=" + URLEncoder.encode(ql, StandardCharsets.UTF_8)))
				.build();
		if (cache.getParent() != null) {
			Files.createDirectories(cache.getParent());
		}
		log.info("Downloading roads for bbox {} from {} (this can take a minute)", bbox, endpoint);
		HttpResponse<Path> response = http.send(request, BodyHandlers.ofFile(cache));
		if (response.statusCode() != 200) {
			Files.deleteIfExists(cache);
			throw new IOException("Overpass returned HTTP " + response.statusCode());
		}
		return mapper.readTree(cache.toFile());
	}
}
