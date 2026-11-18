package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.DTO.ProfileDTO;
import com.AnywhereWithYou.Backend.DTO.UpdateProfileDTO;
import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.exceptions.UserNotFoundException;
import com.AnywhereWithYou.Backend.repos.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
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
        if(updateDTO.username() != null) user.setUsername(updateDTO.username().trim());
        if(updateDTO.preferredLanguage()!=null) user.setPreferredLanguage(updateDTO.preferredLanguage());
        return ProfileDTO.from(user) ;
    }

    public ProfileDTO getProfile(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
        return ProfileDTO.from(user);
    }

    @Transactional
    public ProfileDTO updateProfile(String email, UpdateProfileDTO dto) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
        if (dto.username() != null) user.setUsername(dto.username().trim());
        if (dto.preferredLanguage() != null) user.setPreferredLanguage(dto.preferredLanguage());
        return ProfileDTO.from(user);
    }
}
