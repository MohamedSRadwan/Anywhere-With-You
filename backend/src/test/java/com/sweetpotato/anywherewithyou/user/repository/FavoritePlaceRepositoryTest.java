package com.sweetpotato.anywherewithyou.user.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.lang.reflect.Method;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.data.repository.query.parser.PartTree;

import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;

class FavoritePlaceRepositoryTest {

    @Test
    void derivedQueryMethodsResolveAgainstFavoritePlaceEntity() {
        Method[] queryMethods = FavoritePlaceRepository.class.getDeclaredMethods();

        assertThat(Arrays.stream(queryMethods).map(Method::getName).toList())
                .containsExactlyInAnyOrder(
                        "findAllByUser_EmailOrderByNameAsc",
                        "findByIdAndUser_Email");
        for (Method method : queryMethods) {
            assertThatCode(() -> new PartTree(method.getName(), FavoritePlace.class))
                    .doesNotThrowAnyException();
        }
    }
}
