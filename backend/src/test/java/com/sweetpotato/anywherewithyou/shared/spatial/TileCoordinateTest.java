package com.sweetpotato.anywherewithyou.shared.spatial;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import com.sweetpotato.anywherewithyou.shared.exception.InvalidTileCoordinateException;

class TileCoordinateTest {
	@Test
	@DisplayName("stores z, x and y for a valid coordinate")
	void storesValues() {
		var tile = new TileCoordinate(5, 10, 20);

		assertThat(tile.getZ()).isEqualTo(5);
		assertThat(tile.getX()).isEqualTo(10);
		assertThat(tile.getY()).isEqualTo(20);
	}

	@ParameterizedTest(name = "z={0}: first and last tile ({1}) are valid")
	@CsvSource({"0,0", "1,1", "2,3", "10,1023", "22,4194303"})
	void acceptsFirstAndLastTile(int z, int last) {
		assertThatCode(() -> new TileCoordinate(z, 0, 0))
				.doesNotThrowAnyException();
		assertThatCode(() -> new TileCoordinate(z, last, last))
				.doesNotThrowAnyException();
	}

	@ParameterizedTest(name = "zoom {0} is rejected")
	@ValueSource(ints = {-1, 23, Integer.MAX_VALUE, Integer.MIN_VALUE})
	void rejectsInvalidZoom(int z) {
		assertThatExceptionOfType(InvalidTileCoordinateException.class)
				.isThrownBy(() -> new TileCoordinate(z, 0, 0))
				.withMessage("Zoom must be between 0 and 22 but was " + z);
	}

	@ParameterizedTest(name = "z={0}, x={1} is rejected")
	@CsvSource({"0,-1", "0,1", "3,8", "3,-5", "22,4194304"})
	void rejectsInvalidX(int z, int x) {
		assertThatExceptionOfType(InvalidTileCoordinateException.class)
				.isThrownBy(() -> new TileCoordinate(z, x, 0))
				.withMessage("x must be between 0 and %d at zoom %d but was %d",
						(1 << z) - 1, z, x);
	}

	@ParameterizedTest(name = "z={0}, y={1} is rejected")
	@CsvSource({"0,-1", "0,1", "3,8", "3,-5", "22,4194304"})
	void rejectsInvalidY(int z, int y) {
		assertThatExceptionOfType(InvalidTileCoordinateException.class)
				.isThrownBy(() -> new TileCoordinate(z, 0, y))
				.withMessage("y must be between 0 and %d at zoom %d but was %d",
						(1 << z) - 1, z, y);
	}

	@Test
	@DisplayName("validation order is zoom, then x, then y")
	void validationOrder() {
		assertThatExceptionOfType(InvalidTileCoordinateException.class)
				.isThrownBy(() -> new TileCoordinate(99, 99, 99))
				.withMessageStartingWith("Zoom");
		assertThatExceptionOfType(InvalidTileCoordinateException.class)
				.isThrownBy(() -> new TileCoordinate(2, 99, 99))
				.withMessageStartingWith("x ");
	}

	@Test
	@DisplayName("coordinates with the same z/x/y are equal")
	void valueSemantics() {
		var tile = new TileCoordinate(3, 2, 1);

		assertThat(tile).isEqualTo(new TileCoordinate(3, 2, 1))
				.hasSameHashCodeAs(new TileCoordinate(3, 2, 1))
				.isNotEqualTo(new TileCoordinate(3, 1, 2));
	}
}
