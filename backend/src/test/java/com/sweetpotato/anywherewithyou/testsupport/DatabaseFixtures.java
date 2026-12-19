package com.sweetpotato.anywherewithyou.testsupport;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.EntityManager;

public abstract class DatabaseFixtures {
	private static int sequence;

	@Autowired
	protected EntityManager entityManager;

	protected UUID newUser(String email) {
		Object id = query("INSERT INTO users (email, name, password_hash, status) "
				+ "VALUES (?, 'Test', 'x', 'ACTIVATED') RETURNING id", email);
		return UUID.fromString(id.toString());
	}

	protected long newAsset(UUID uploader, String status, String access,
			int updatedHoursAgo) {
		return number(query(
				"INSERT INTO assets (uploader_id, storage_key, "
						+ "content_type, size_bytes, status, access, updated_at) "
						+ "VALUES (?, ?, 'image/png', 100, ?, ?, "
						+ "now() - make_interval(hours => ?)) RETURNING id",
				uploader, "assets/test-" + (++sequence) + ".png", status, access,
				updatedHoursAgo));
	}

	protected long newGesture(long assetId, int createdHoursAgo) {
		return number(query(
				"INSERT INTO gestures (asset_id, created_at) VALUES "
						+ "(?, now() - make_interval(hours => ?)) RETURNING id",
				assetId, createdHoursAgo));
	}

	protected long newRemovedGesture(long assetId, int createdHoursAgo) {
		return number(query("INSERT INTO gestures (asset_id, created_at, "
				+ "removed_at) VALUES (?, now() - make_interval(hours => ?), now()) "
				+ "RETURNING id", assetId, createdHoursAgo));
	}

	protected long newRoute(UUID contributor) {
		return number(query(
				"INSERT INTO routes (contributor_id) VALUES (?) " + "RETURNING id",
				contributor));
	}

	protected long newRevision(long routeId, UUID author, long gestureId,
			int revision) {
		return number(query("INSERT INTO route_revisions (route_id, revision, "
				+ "author_id, title_en, vehicle_type, gesture_id, fare, duration_min) "
				+ "VALUES (?, ?, ?, 'Route', 'BUS', ?, 5, 30) RETURNING id", routeId,
				revision, author, gestureId));
	}

	protected Object query(String sql, Object... parameters) {
		return entityManager.unwrap(Session.class).doReturningWork(connection -> {
			try (PreparedStatement statement = connection.prepareStatement(sql)) {
				for (int i = 0; i < parameters.length; i++) {
					statement.setObject(i + 1, parameters[i]);
				}
				try (ResultSet result = statement.executeQuery()) {
					return result.next() ? result.getObject(1) : null;
				}
			}
		});
	}

	protected static long number(Object value) {
		return ((Number) value).longValue();
	}
}
