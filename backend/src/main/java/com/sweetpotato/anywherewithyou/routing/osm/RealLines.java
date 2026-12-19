package com.sweetpotato.anywherewithyou.routing.osm;

import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.osm.WaypointRouter.Waypoint;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RealLines {

	public static final String SRC_MASRAWY = "Source: Masrawy, 14 Sep 2026 (replacement lines while the Raml tram is closed).";
	public static final String SRC_TARIFF = "Source: Alexandria Governorate passenger tariff, March 2026.";
	/** Ends every description written by this import. Used to recognise (and skip) its own rows. */
	public static final String OSM_MARKER = "Matched on OpenStreetMap roads.";

	static final Waypoint RAML = new Waypoint("Raml Station", 31.201459, 29.901005);
	static final Waypoint LIBRARY = new Waypoint("Bibliotheca Alexandrina", 31.20889, 29.90917);
	static final Waypoint STANLEY = new Waypoint("Stanley", 31.234307, 29.946485);
	static final Waypoint SIDI_GABER = new Waypoint("Sidi Gaber", 31.219371, 29.942787);
	static final Waypoint BAKOS = new Waypoint("Bakos", 31.235555, 29.957213);
	static final Waypoint VICTORIA = new Waypoint("Victoria", 31.248617, 29.969745);
	static final Waypoint SIDI_BISHR = new Waypoint("Sidi Bishr (Midan El-Fasha)", 31.252066, 29.994464);
	static final Waypoint ABU_QIR = new Waypoint("Abu Qir", 31.316667, 30.066667);

	public record Line(String viaEn, String viaAr, VehicleType vehicleType, BigDecimal fare, int durationMin,
					   String source, List<Waypoint> waypoints) {

		public Line reversed() {
			List<Waypoint> back = new ArrayList<>(waypoints);
			Collections.reverse(back);
			return new Line(viaEn, viaAr, vehicleType, fare, durationMin, source, List.copyOf(back));
		}

		public String titleEn() {
			return waypoints.getFirst().label() + " – " + waypoints.getLast().label() + " (" + viaEn + ")";
		}
	}

	private RealLines() {
	}

	/** One entry per line; the caller runs {@link Line#reversed()} for the other direction. */
	public static List<Line> oneWay() {
		return List.of(
				new Line("Corniche", "طريق الكورنيش", VehicleType.MICROBUS, bd("10.00"), 32, SRC_MASRAWY,
						List.of(RAML, LIBRARY, STANLEY, BAKOS, SIDI_BISHR)),
				new Line("Abu Qir Road", "طريق أبو قير", VehicleType.MICROBUS, bd("10.00"), 26, SRC_MASRAWY,
						List.of(RAML, SIDI_GABER, VICTORIA)),
				new Line("Corniche", "طريق الكورنيش", VehicleType.MICROBUS, bd("9.00"), 20, SRC_MASRAWY,
						List.of(RAML, LIBRARY, STANLEY, BAKOS)),
				new Line("Corniche, minibus", "طريق الكورنيش، ميني باص", VehicleType.BUS, bd("10.00"), 20, SRC_MASRAWY,
						List.of(RAML, LIBRARY, STANLEY, BAKOS)),
				new Line("tram line", "خط الترام", VehicleType.MICROBUS, bd("10.00"), 26, SRC_MASRAWY,
						List.of(RAML, SIDI_GABER, BAKOS, VICTORIA)),
				new Line("connector", "الوصلة", VehicleType.MICROBUS, bd("6.00"), 6, SRC_MASRAWY,
						List.of(BAKOS, VICTORIA)),
				new Line("Abu Qir Road", "طريق أبو قير", VehicleType.MICROBUS, bd("8.50"), 29, SRC_TARIFF,
						List.of(VICTORIA, ABU_QIR)));
	}

	private static BigDecimal bd(String s) {
		return new BigDecimal(s);
	}
}
