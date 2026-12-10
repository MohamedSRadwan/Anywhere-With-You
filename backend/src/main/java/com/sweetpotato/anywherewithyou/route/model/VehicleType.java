package com.sweetpotato.anywherewithyou.route.model;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "vehicle_types")
public class VehicleType {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Short id;

	@Column(name = "code", nullable = false, length = 30, unique = true)
	private String code;

	@Column(name = "name_en", nullable = false, length = 100)
	private String nameEn;

	@Column(name = "name_ar", nullable = false, length = 100)
	private String nameAr;

	@Column(name = "color", length = 9)
	private String color;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "icon_asset_id")
	@OnDelete(action = OnDeleteAction.SET_NULL)
	private Asset iconAsset;
}
