package com.sweetpotato.anywherewithyou.road.model;

import org.locationtech.jts.geom.LineString;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Entity
@Table(name = "roads")
public class Road {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "osm_id", nullable = false, unique = true)
	private Long osmId;

	@Column(name = "name_en", length = 200)
	private String nameEn;

	@Column(name = "name_ar", length = 200)
	private String nameAr;

	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = false, length = 20)
	@Builder.Default
	private RoadType type = RoadType.OTHER;

	@Column(name = "geom", nullable = false,
			columnDefinition = "geometry(LineString,4326)")
	private LineString geom;
}
