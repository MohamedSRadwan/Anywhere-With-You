package com.sweetpotato.anywherewithyou.routing.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;

@Entity
@Table(
		name = "route_revisions",
		uniqueConstraints = @UniqueConstraint(
				name = "uq_route_revisions_route_revision",
				columnNames = {"route_id", "revision"}
		)
)
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class RouteRevision {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "route_id", nullable = false)
	private Route route;

	@Column(nullable = false)
	private Integer revision;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "based_on_revision_id")
	private RouteRevision basedOn;

	@Column(name = "author_id", nullable = false)
	private UUID authorId;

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

	@Column(name = "gesture_asset_id")
	private Long gestureAssetId;

	@Column(nullable = false, precision = 8, scale = 2)
	private BigDecimal fare;

	@Column(name = "duration_min", nullable = false)
	private Integer durationMin;

	@Column(columnDefinition = "geometry(LineString, 4326)")
	private LineString path;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "start_point", columnDefinition = "geometry(Point, 4326)", insertable = false, updatable = false)
	private Point startPoint;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "end_point", columnDefinition = "geometry(Point, 4326)", insertable = false, updatable = false)
	private Point endPoint;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "length_m", insertable = false, updatable = false)
	private Integer lengthM;

	@Column(name = "segments_matched_at")
	private Instant segmentsMatchedAt;

	@Builder.Default
	@OneToMany(mappedBy = "revision", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("seq ASC")
	private List<RouteRevisionSegment> segments = new ArrayList<>();

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private RevisionStatus status = RevisionStatus.DRAFT;

	@Column(name = "rejection_reason", columnDefinition = "text")
	private String rejectionReason;

	@Column(name = "reviewer_id")
	private UUID reviewerId;

	@Column(name = "submitted_at")
	private Instant submittedAt;

	@Column(name = "reviewed_at")
	private Instant reviewedAt;

	@Generated(event = EventType.INSERT)
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private Instant createdAt;

	@Generated(event = {EventType.INSERT, EventType.UPDATE})
	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private Instant updatedAt;
}