package com.AnywhereWithYou.Backend.user.mapper;

import com.AnywhereWithYou.Backend.user.dto.UserDTO;
import com.AnywhereWithYou.Backend.user.entity.User;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    public User toEntity(UserDTO userDTO);
    public UserDTO toResponse(User userUser);
}
