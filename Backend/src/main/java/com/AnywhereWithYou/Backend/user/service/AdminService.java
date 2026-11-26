package com.AnywhereWithYou.Backend.user.service;

import com.AnywhereWithYou.Backend.user.dto.UserDTO;
import com.AnywhereWithYou.Backend.user.entity.User;
import com.AnywhereWithYou.Backend.user.enums.Role;
import com.AnywhereWithYou.Backend.exceptions.ResourceNotFoundException;
import com.AnywhereWithYou.Backend.user.mapper.UserMapper;
import com.AnywhereWithYou.Backend.user.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public Page<UserDTO> findAll(Pageable pageable) {
        return userRepository.findAllBy(pageable);
    }

    @Transactional(readOnly = true)
    public UserDTO findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found: "+ email));

        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<UserDTO> findByName(String name, Pageable page){
        return userRepository.findByNameContainingIgnoreCase(name, page);
    }

    @Transactional
    public boolean changeRole(UUID id, Role role){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found: "+ id));
        if(user.getRole().equals(role)){
            return false;
        }
        user.setRole(role);
        return true;
    }

}
