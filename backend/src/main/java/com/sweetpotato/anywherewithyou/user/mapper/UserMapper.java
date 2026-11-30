package com.sweetpotato.anywherewithyou.user.mapper;

import com.sweetpotato.anywherewithyou.user.dto.UserDTO;
import com.sweetpotato.anywherewithyou.user.entity.User;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    public User toEntity(UserDTO userDTO);
    public UserDTO toResponse(User userUser);
}
