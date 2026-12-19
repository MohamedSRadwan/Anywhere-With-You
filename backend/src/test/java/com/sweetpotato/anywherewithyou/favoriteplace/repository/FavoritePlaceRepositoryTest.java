package com.sweetpotato.anywherewithyou.favoriteplace.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.query.parser.PartTree;
import com.sweetpotato.anywherewithyou.favoriteplace.model.FavoritePlace;

class FavoritePlaceRepositoryTest {
	@Test
	void derivedQueryMethodsResolveAgainstFavoritePlaceEntity() {
		Method[] queryMethods = FavoritePlaceRepository.class.getDeclaredMethods();

		assertThat(Arrays.stream(queryMethods).map(Method::getName).toList())
				.containsExactlyInAnyOrder("findAllByUser_IdOrderByNameAsc",
						"findByIdAndUser_Id");
		for (Method method : queryMethods) {
			assertThatCode(() -> new PartTree(method.getName(), FavoritePlace.class))
					.doesNotThrowAnyException();
		}
	}
}
