package com.example.bankcards.controller;

import com.example.bankcards.dto.users.NewUserDto;
import com.example.bankcards.dto.users.UpdateUserDto;
import com.example.bankcards.dto.users.UserDto;
import com.example.bankcards.service.interfaces.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration"
})
class AdminUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    @DisplayName("GET /api/admin/users - Should return paginated users list for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_ShouldReturnUsersPage() throws Exception {
        UserDto userDto = new UserDto(1L, "admin", "John", "Doe", "ADMIN");
        Page<UserDto> page = new PageImpl<>(List.of(userDto));

        when(userService.getAllUsers(isNull(), any(Pageable.class))).thenReturn(page);

        MvcResult result = mockMvc.perform(get("/api/admin/users")
                        .param("page", "0")
                        .param("size", "20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        verify(userService).getAllUsers(isNull(), any(Pageable.class));
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("GET /api/admin/users?search=john - Should return filtered users by search criteria")
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_WithSearch_ShouldReturnFilteredUsers() throws Exception {
        UserDto userDto = new UserDto(1L, "testuser", "John", "Doe", "USER");
        Page<UserDto> page = new PageImpl<>(
                List.of(userDto),
                PageRequest.of(0, 10),
                1
        );

        when(userService.getAllUsers(eq("john"), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/admin/users")
                        .param("search", "john")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].login").value("testuser"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/admin/users/{userId} - Should return user by ID for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void getUserById_ShouldReturnUser() throws Exception {
        UserDto userDto = new UserDto(1L, "testuser", "John", "Doe", "USER");

        when(userService.getUserById(1L)).thenReturn(userDto);

        mockMvc.perform(get("/api/admin/users/{userId}", 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.login").value("testuser"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @DisplayName("POST /api/admin/users - Should create new user for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void createUser_ShouldCreateUser() throws Exception {
        NewUserDto newUserDto = new NewUserDto();
        newUserDto.setLogin("newuser");
        newUserDto.setPassword("password");
        newUserDto.setFirstName("Jane");
        newUserDto.setLastName("Smith");
        newUserDto.setRole("USER");

        UserDto createdUser = new UserDto(2L, "newuser", "Jane", "Smith", "USER");

        when(userService.createUser(any(NewUserDto.class))).thenReturn(createdUser);

        mockMvc.perform(post("/api/admin/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUserDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.login").value("newuser"))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @DisplayName("PATCH /api/admin/users/update/{userId} - Should update user information for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void updateUser_ShouldUpdateUser() throws Exception {
        UpdateUserDto updateUserDto = new UpdateUserDto("updateduser", "newpass", "Jane", "Smith");
        UserDto updatedUser = new UserDto(1L, "updateduser", "Jane", "Smith", "USER");

        when(userService.updateUser(eq(1L), any(UpdateUserDto.class))).thenReturn(updatedUser);

        mockMvc.perform(patch("/api/admin/users/update/{userId}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateUserDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("updateduser"))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"));
    }

    @Test
    @DisplayName("PATCH /api/admin/users/{userId} - Should update user role to ADMIN")
    @WithMockUser(roles = "ADMIN")
    void updateUserToAdmin_ShouldUpdateRole() throws Exception {
        UserDto updatedUser = new UserDto(1L, "testuser", "John", "Doe", "ADMIN");

        when(userService.updateUserToAdmin(1L)).thenReturn(updatedUser);

        mockMvc.perform(patch("/api/admin/users/{userId}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    @DisplayName("GET /api/admin/users - Should return forbidden for non-ADMIN user")
    @WithMockUser(roles = "USER")
    void getAllUsers_WhenNotAdmin_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/admin/users - Should return forbidden for unauthorized user")
    void getAllUsers_WhenUnauthorized_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }
}