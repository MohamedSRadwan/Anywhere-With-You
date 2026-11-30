package com.sweetpotato.anywherewithyou.user.service;

import java.util.List;
import java.util.ArrayList;
import org.springframework.stereotype.Service;

import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;

@Service
public class FavoritePlacesService {

    public void addFavoritePlace(FavoritePlaceDTO favoritePlaceDTO) {
        // Implement the logic to add a favorite place
    }

    public void deleteFavoritePlace(String favoritePlaceId) {
        // Implement the logic to delete a favorite place
    }

    public List<FavoritePlaceDTO> getFavoritePlaces() {
        // Implement the logic to retrieve favorite places
        List<FavoritePlaceDTO> fp = new ArrayList<>();
        fp.add(new FavoritePlaceDTO("1", "Central Park", "New York, NY", FavoritePlaceType.HOME));
        fp.add(new FavoritePlaceDTO("2", "Eiffel Tower", "Paris, France", FavoritePlaceType.WORK));
        fp.add(new FavoritePlaceDTO("3", "Great Wall of China", "China", FavoritePlaceType.OTHER));
        return fp;
    }

    public void updateFavoritePlace(FavoritePlaceDTO favoritePlaceDTO) {
        // Implement the logic to update a favorite place
    }

}