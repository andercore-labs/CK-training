package com.example.usermanagement.inbound;

import com.example.usermanagement.domain.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "id.value", target = "id")
    UserResponseDto toDto(UserEntity entity);
}
