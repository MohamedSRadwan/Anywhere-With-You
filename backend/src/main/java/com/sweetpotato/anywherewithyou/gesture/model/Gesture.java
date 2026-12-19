package com.sweetpotato.anywherewithyou.gesture.model;

import java.time.Instant;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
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
@Table(name = "gestures")
public class Gesture {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "asset_id", nullable = false, unique = true)
	private Asset asset;

	@Column(name = "removed_at")
	private Instant removedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "remover_id")
	private User remover;

	@Generated(event = EventType.INSERT)
	@Column(name = "created_at", nullable = false, insertable = false,
			updatable = false)
	private Instant createdAt;

	public boolean isRemoved() {
		return removedAt != null;
	}
}
