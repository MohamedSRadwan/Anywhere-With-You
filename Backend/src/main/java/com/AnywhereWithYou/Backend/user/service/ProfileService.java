package com.AnywhereWithYou.Backend.user.service;

import com.AnywhereWithYou.Backend.user.dto.ProfileDTO;
import com.AnywhereWithYou.Backend.user.dto.UpdateProfileDTO;
import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.user.repository.UserRepository;
import com.AnywhereWithYou.Backend.exceptions.UserNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProfileService {
    private UserRepository userRepository ;

    public ProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    //TODO : Settle for an exception
    public ProfileDTO getProfile(UUID userId){
        User user = userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException(userId)) ;
        return ProfileDTO.from(user) ;
    }

    @Transactional
    public ProfileDTO  updateProfile(UUID userId,UpdateProfileDTO updateDTO){
        User user = userRepository.findById(userId).orElseThrow(()-> new UserNotFoundException(userId)) ;
        if(updateDTO.username() != null) user.setName(updateDTO.username().trim());
        return ProfileDTO.from(user) ;
    }

    public ProfileDTO getProfile(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
        return ProfileDTO.from(user);
    }

    @Transactional
    public ProfileDTO updateProfile(String email, UpdateProfileDTO dto) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
        if (dto.username() != null) user.setName(dto.username().trim());
        return ProfileDTO.from(user);
    }
}
