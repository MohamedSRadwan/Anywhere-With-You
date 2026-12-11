package com.sweetpotato.anywherewithyou.confirmation.model;

import java.time.Instant;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.generator.EventType;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.user.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "confirmations",
		uniqueConstraints = @UniqueConstraint(
				name = "uq_confirmations_user_revision",
				columnNames = {"user_id", "revision_id"}))
public class Confirmation {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "revision_id", nullable = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private RouteRevision revision;

	@Generated(event = EventType.INSERT)
	@Column(name = "created_at", nullable = false, insertable = false,
			updatable = false)
	private Instant createdAt;
}
