package com.AnywhereWithYou.Backend.Service;

import com.AnywhereWithYou.Backend.DTO.UserDTO;
import com.AnywhereWithYou.Backend.Entity.User;
import com.AnywhereWithYou.Backend.enums.Role;
import com.AnywhereWithYou.Backend.exception.ResourceNotFoundException;
import com.AnywhereWithYou.Backend.mapper.UserMapper;
import com.AnywhereWithYou.Backend.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Transactional(readOnly = true)
@RequiredArgsConstructor
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public Page<UserDTO> findAll(Pageable pageable) {
        return userRepository.findAllBy(pageable);
    }

    public UserDTO findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found: "+ email));

        return userMapper.toResponse(user);
    }

    public Page<UserDTO> findByName(String name, Pageable page){
        return userRepository.findByNameContainingIgnoreCase(name, page);
    }

    public boolean changeRole(UUID id, Role role){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found: "+ id));
        if(user.getRole().equals(role)){
            throw new ResourceNotFoundException("Role already exists: "+ role);
        }
        user.setRole(role);
        return true;
    }

}
