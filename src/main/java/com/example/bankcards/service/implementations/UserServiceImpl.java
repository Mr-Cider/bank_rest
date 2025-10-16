package com.example.bankcards.service.implementations;

import com.example.bankcards.dto.users.NewUserDto;
import com.example.bankcards.dto.users.UpdateUserDto;
import com.example.bankcards.dto.users.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    @Override
    public Page<UserDto> getAllUsers(String search, Pageable pageable) {
        Page<User> users = userRepository.searchUsers(search, pageable);
        return users.map(userMapper::toUserDto);
    }

    @Override
    public UserDto getUserById(Long id) {
        return userMapper.toUserDto(getUserByIdOrThrow(id));
    }

    @Transactional
    @Override
    public UserDto createUser(NewUserDto newUserDto) {
        User user = userMapper.toNewUser(newUserDto);
        return userMapper.toUserDto(userRepository.save(user));
    }

    @Transactional
    @Override
    public UserDto updateUser(Long userId, UpdateUserDto updateUserDto) {
        User user = getUserByIdOrThrow(userId);
        userMapper.toUpdateUser(updateUserDto, user);
        return userMapper.toUserDto(user);
    }

    @Transactional
    @Override
    public UserDto updateUserToAdmin(Long userId) {
        User user = getUserByIdOrThrow(userId);
        user.setRole(User.Role.ADMIN);
        return userMapper.toUserDto(user);
    }

    @Override
    public UserDto getUserByLogin(String login) {
        return userMapper.toUserDto(userRepository.findByLogin(login)
                .orElseThrow(() -> new NotFoundException("Пользователь с логином + " + login + " не найден")));
    }

    private User getUserByIdOrThrow(Long userid) {
        return userRepository.findById(userid).orElseThrow(()
                -> new NotFoundException("Пользователь с id + " + userid + " не найден"));
    }
}
