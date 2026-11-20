package com.AnywhereWithYou.Backend.mapper;

import com.AnywhereWithYou.Backend.DTO.UserDTO;
import com.AnywhereWithYou.Backend.Entity.User;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    public User toEntity(UserDTO userDTO);
    public UserDTO toResponse(User userUser);
}
