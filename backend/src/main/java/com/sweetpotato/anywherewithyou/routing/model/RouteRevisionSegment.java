package com.sweetpotato.anywherewithyou.routing.model;

import com.sweetpotato.anywherewithyou.road.model.RoadSegment;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "route_revision_segments")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class RouteRevisionSegment {
    @EmbeddedId
    private RouteRevisionSegmentId id;

    @MapsId("revisionId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "revision_id", nullable = false)
    private RouteRevision revision;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "segment_id", nullable = false)
    private RoadSegment segment;

    @Builder.Default
    @Column(nullable = false)
    private boolean reversed = false;

    @Builder.Default
    @Column(name = "from_fraction", nullable = false)
    private double fromFraction = 0.0;

    @Builder.Default
    @Column(name = "to_fraction", nullable = false)
    private double toFraction = 1.0;

    public static RouteRevisionSegment of(
            RouteRevision revision,
            int seq,
            RoadSegment segment,
            boolean reversed,
            double fromFraction,
            double toFraction
    ) {
        return RouteRevisionSegment.builder()
                .id(new RouteRevisionSegmentId(revision.getId(), seq))
                .revision(revision)
                .segment(segment)
                .reversed(reversed)
                .fromFraction(fromFraction)
                .toFraction(toFraction)
                .build();
    }
}