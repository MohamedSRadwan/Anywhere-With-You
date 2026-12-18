package com.sweetpotato.anywherewithyou.road.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

@Entity
@Table(
        name = "road_nodes",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_road_nodes_osm_node_id",
                columnNames = "osm_node_id"
        )
)
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class RoadNode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "osm_node_id", nullable = false, unique = true)
    private Long osmNodeId;

    @Column(nullable = false, columnDefinition = "geometry(Point, 4326)")
    private Point geom;
}