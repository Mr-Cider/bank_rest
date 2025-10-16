package com.example.bankcards.service.interfaces;

import com.example.bankcards.dto.users.NewUserDto;
import com.example.bankcards.dto.users.UpdateUserDto;
import com.example.bankcards.dto.users.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    Page<UserDto> getAllUsers(String search, Pageable pageable);

    UserDto getUserById(Long id);

    UserDto createUser(NewUserDto newUserDto);

    UserDto updateUser(Long id, UpdateUserDto updateUserDto);

    UserDto updateUserToAdmin(Long userId);

    UserDto getUserByLogin(String username);
}
