package com.sweetpotato.anywherewithyou.route.model;

import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.generator.EventType;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(name = "route_revisions",
		uniqueConstraints = @UniqueConstraint(
				name = "uq_route_revisions_route_revision",
				columnNames = {"route_id", "revision"}))
public class RouteRevision {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "route_id", nullable = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Route route;

	@Column(name = "revision", nullable = false)
	private Integer revision;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "based_on_revision_id")
	private RouteRevision basedOnRevision;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	private User author;

	@Column(name = "title_en", length = 200)
	private String titleEn;

	@Column(name = "title_ar", length = 200)
	private String titleAr;

	@Column(name = "description_en", columnDefinition = "text")
	private String descriptionEn;

	@Column(name = "description_ar", columnDefinition = "text")
	private String descriptionAr;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "vehicle_type_id", nullable = false)
	private VehicleType vehicleType;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "gesture_asset_id")
	@OnDelete(action = OnDeleteAction.SET_NULL)
	private Asset gestureAsset;

	@Column(name = "fare", nullable = false, precision = 8, scale = 2)
	private BigDecimal fare;

	@Column(name = "duration_min", nullable = false)
	private Integer durationMin;

	@Column(name = "path", columnDefinition = "geometry(LineString,4326)")
	private LineString path;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "start_point", columnDefinition = "geometry(Point,4326)",
			insertable = false, updatable = false)
	private Point startPoint;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "end_point", columnDefinition = "geometry(Point,4326)",
			insertable = false, updatable = false)
	private Point endPoint;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "length_m", insertable = false, updatable = false)
	private Integer lengthM;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	@Builder.Default
	private RouteRevisionStatus status = RouteRevisionStatus.DRAFT;

	@Column(name = "rejection_reason", columnDefinition = "text")
	private String rejectionReason;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reviewer_id")
	private User reviewer;

	@Column(name = "submitted_at")
	private Instant submittedAt;

	@Column(name = "reviewed_at")
	private Instant reviewedAt;

	@Generated(event = EventType.INSERT)
	@Column(name = "created_at", nullable = false, insertable = false,
			updatable = false)
	private Instant createdAt;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "updated_at", nullable = false, insertable = false,
			updatable = false)
	private Instant updatedAt;
}
