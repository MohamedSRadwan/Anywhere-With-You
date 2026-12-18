package com.sweetpotato.anywherewithyou.routing.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class RouteRevisionSegmentId implements Serializable {
    @Column(name = "revision_id")
    private Long revisionId;

    @Column(name = "seq")
    private Integer seq;
}