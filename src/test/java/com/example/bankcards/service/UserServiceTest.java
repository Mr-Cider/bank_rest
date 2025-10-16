package com.example.bankcards.service;

import com.example.bankcards.dto.users.NewUserDto;
import com.example.bankcards.dto.users.UpdateUserDto;
import com.example.bankcards.dto.users.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.implementations.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserDto userDto;
    private NewUserDto newUserDto;
    private UpdateUserDto updateUserDto;
    private Long userId;
    private String username;

    @BeforeEach
    void setUp() {
        userId = 1L;
        username = "testuser";

        user = new User();
        user.setId(userId);
        user.setLogin(username);
        user.setRole(User.Role.USER);

        userDto = new UserDto(userId, username, "John", "Doe", "USER");

        newUserDto = new NewUserDto();
        newUserDto.setLogin(username);
        newUserDto.setPassword("password");
        newUserDto.setFirstName("John");
        newUserDto.setLastName("Doe");
        newUserDto.setRole("USER");

        updateUserDto = new UpdateUserDto("updateduser", "newpassword", "Jane", "Smith");
    }

    @Test
    @DisplayName("getAllUsers - Should return paginated list of users with search filter")
    void getAllUsers_ShouldReturnPageOfUserDto() {
        String search = "test";
        Pageable pageable = Pageable.unpaged();
        Page<User> userPage = new PageImpl<>(List.of(user));

        when(userRepository.searchUsers(search, pageable)).thenReturn(userPage);
        when(userMapper.toUserDto(user)).thenReturn(userDto);

        Page<UserDto> result = userService.getAllUsers(search, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(userRepository).searchUsers(search, pageable);
        verify(userMapper).toUserDto(user);
    }

    @Test
    @DisplayName("getUserById - Should return user DTO when user exists")
    void getUserById_WhenUserExists_ShouldReturnUserDto() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(userDto);

        UserDto result = userService.getUserById(userId);

        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(username, result.getLogin());
        verify(userRepository).findById(userId);
        verify(userMapper).toUserDto(user);
    }

    @Test
    @DisplayName("getUserById - Should throw NotFoundException when user not found")
    void getUserById_WhenUserNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.getUserById(userId));
        verify(userRepository).findById(userId);
        verify(userMapper, never()).toUserDto(any());
    }

    @Test
    @DisplayName("createUser - Should create and return new user DTO")
    void createUser_ShouldSaveAndReturnUserDto() {
        User savedUser = new User();
        savedUser.setId(userId);

        when(userMapper.toNewUser(newUserDto)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(savedUser);
        when(userMapper.toUserDto(savedUser)).thenReturn(userDto);

        UserDto result = userService.createUser(newUserDto);

        assertNotNull(result);
        verify(userMapper).toNewUser(newUserDto);
        verify(userRepository).save(user);
        verify(userMapper).toUserDto(savedUser);
    }

    @Test
    @DisplayName("updateUser - Should update and return updated user DTO")
    void updateUser_ShouldUpdateAndReturnUserDto() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userMapper).toUpdateUser(updateUserDto, user);
        when(userMapper.toUserDto(user)).thenReturn(userDto);

        UserDto result = userService.updateUser(userId, updateUserDto);

        assertNotNull(result);
        verify(userRepository).findById(userId);
        verify(userMapper).toUpdateUser(updateUserDto, user);
        verify(userMapper).toUserDto(user);
    }

    @Test
    @DisplayName("updateUserToAdmin - Should update user role to ADMIN and return DTO")
    void updateUserToAdmin_ShouldUpdateRoleAndReturnUserDto() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(userDto);

        UserDto result = userService.updateUserToAdmin(userId);

        assertNotNull(result);
        assertEquals(User.Role.ADMIN, user.getRole());
        verify(userRepository).findById(userId);
        verify(userMapper).toUserDto(user);
    }

    @Test
    @DisplayName("getUserByLogin - Should return user DTO when user exists by login")
    void getUserByLogin_WhenUserExists_ShouldReturnUserDto() {
        when(userRepository.findByLogin(username)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(userDto);

        UserDto result = userService.getUserByLogin(username);

        assertNotNull(result);
        assertEquals(userId, result.getId());
        verify(userRepository).findByLogin(username);
        verify(userMapper).toUserDto(user);
    }

    @Test
    @DisplayName("getUserByLogin - Should throw NotFoundException when user not found by login")
    void getUserByLogin_WhenUserNotFound_ShouldThrowNotFoundException() {
        when(userRepository.findByLogin(username)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.getUserByLogin(username));
        verify(userRepository).findByLogin(username);
        verify(userMapper, never()).toUserDto(any());
    }
}