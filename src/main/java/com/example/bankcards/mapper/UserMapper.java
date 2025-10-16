package com.example.bankcards.mapper;

import com.example.bankcards.dto.users.NewUserDto;
import com.example.bankcards.dto.users.UpdateUserDto;
import com.example.bankcards.dto.users.UserDto;
import com.example.bankcards.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "role", source = "role", qualifiedByName = "roleToString")
    UserDto toUserDto(User user);

    @Mapping(target = "role", source = "role", qualifiedByName = "stringToRole")
    User toNewUser(NewUserDto newUserDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toUpdateUser(UpdateUserDto updateUserDto, @MappingTarget User user);

    @Named("roleToString")
    default String roleToString(User.Role role) {
        return role != null ? role.name() : null;
    }

    @Named("stringToRole")
    default User.Role stringToRole(String role) {
        if (role == null) {
            return User.Role.USER;
        }
        try {
            return User.Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return User.Role.USER;
        }
    }
}