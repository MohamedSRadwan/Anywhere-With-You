package com.sweetpotato.anywherewithyou.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;
import com.sweetpotato.anywherewithyou.user.mapper.FavoritePlaceMapper;
import com.sweetpotato.anywherewithyou.user.mapper.PointMapper;
import com.sweetpotato.anywherewithyou.user.repository.FavoritePlaceRepository;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FavoritePlaceServiceTest {
    private static final UUID USER_ID =
            UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
    private static final String EMAIL = "user@example.com";
    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Mock
    private FavoritePlaceRepository favoritePlaceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FavoritePlaceMapper favoritePlaceMapper;

    @Spy
    private PointMapper pointMapper = Mappers.getMapper(PointMapper.class);

    @InjectMocks
    private FavoritePlaceService service;

    @Test
    void addsFavoritePlaceForTheAuthenticatedUserAndPersistsSpatialPoint() {
        User user = User.builder().id(USER_ID).email(EMAIL).build();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        CreateFavoritePlaceDTO dto = new CreateFavoritePlaceDTO(
                "Home", new Coordinate(12.5, 41.9), FavoritePlaceType.HOME);
        FavoritePlace mappedFavoritePlace = FavoritePlace.builder()
                .user(user)
                .name(dto.name())
                .location(pointMapper.toPoint(dto.location()))
                .type(dto.type())
                .build();
        when(favoritePlaceMapper.toEntity(dto, pointMapper, user)).thenReturn(mappedFavoritePlace);

        service.addFavoritePlace(USER_ID, dto);

        ArgumentCaptor<FavoritePlace> captor = ArgumentCaptor.forClass(FavoritePlace.class);
        verify(favoritePlaceRepository).save(captor.capture());
        FavoritePlace saved = captor.getValue();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getName()).isEqualTo("Home");
        assertThat(saved.getType()).isEqualTo(FavoritePlaceType.HOME);
        assertThat(saved.getLocation().getCoordinate().x).isEqualTo(12.5);
        assertThat(saved.getLocation().getCoordinate().y).isEqualTo(41.9);
        assertThat(saved.getLocation().getSRID()).isEqualTo(4326);
    }

    @Test
    void throwsWhenAddingForUnknownUser() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.addFavoritePlace(USER_ID,
                        new CreateFavoritePlaceDTO(
                                "Home", new Coordinate(1, 2), FavoritePlaceType.HOME)));

        verifyNoInteractions(favoritePlaceRepository);
    }

    @Test
    void deletesOnlyTheFavoritePlaceOwnedByTheUser() {
        UUID id = UUID.randomUUID();
        FavoritePlace favoritePlace = FavoritePlace.builder().id(id).build();
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.of(favoritePlace));

        service.deleteFavoritePlace(USER_ID, id);

        verify(favoritePlaceRepository).delete(favoritePlace);
    }

    @Test
    void reportsMissingPlacesForTheAuthenticatedUser() {
        UUID id = UUID.randomUUID();
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.deleteFavoritePlace(USER_ID, id));
        verify(favoritePlaceRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void pagesFavoritePlacesAsDtosWithCoordinates() {
        UUID id = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(12.5, 41.9));
        FavoritePlace favoritePlace = FavoritePlace.builder()
                .id(id)
                .name("Home")
                .location(location)
                .type(FavoritePlaceType.HOME)
                .build();
        FavoritePlaceDTO response = new FavoritePlaceDTO(
                id.toString(), "Home", new Coordinate(12.5, 41.9), FavoritePlaceType.HOME);
        when(favoritePlaceRepository.findAllByUser_IdOrderByNameAsc(USER_ID, pageable))
                .thenReturn(new PageImpl<>(List.of(favoritePlace), pageable, 1));
        when(favoritePlaceMapper.toResponse(favoritePlace)).thenReturn(response);

        Page<FavoritePlaceDTO> result = service.getFavoritePlaces(USER_ID, pageable);

        assertThat(result.getContent()).containsExactly(response);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void updatesOnlyProvidedFieldsForTheOwningUser() {
        UUID id = UUID.randomUUID();
        FavoritePlace favoritePlace = org.mockito.Mockito.mock(FavoritePlace.class);
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.of(favoritePlace));
        UpdateFavoritePlaceDTO dto = new UpdateFavoritePlaceDTO(
                id, "Work", new Coordinate(10, 20), FavoritePlaceType.WORK);

        service.updateFavoritePlace(USER_ID, dto);

        verify(favoritePlace).setName("Work");
        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(favoritePlace).setLocation(pointCaptor.capture());
        assertThat(pointCaptor.getValue().getSRID()).isEqualTo(4326);
        verify(favoritePlace).setType(FavoritePlaceType.WORK);
    }

    @Test
    void skipsUnspecifiedFieldsDuringPatch() {
        UUID id = UUID.randomUUID();
        FavoritePlace favoritePlace = org.mockito.Mockito.mock(FavoritePlace.class);
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.of(favoritePlace));

        service.updateFavoritePlace(
                USER_ID, new UpdateFavoritePlaceDTO(id, null, null, null));

        verify(favoritePlace, never()).setName(org.mockito.ArgumentMatchers.any());
        verify(favoritePlace, never()).setLocation(org.mockito.ArgumentMatchers.any());
        verify(favoritePlace, never()).setType(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void reportsMissingPlaceForPatch() {
        UUID id = UUID.randomUUID();
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateFavoritePlace(
                        USER_ID, new UpdateFavoritePlaceDTO(id, "Home", null, null)));
    }
}
