package com.example.bankcards.controller;

import com.example.bankcards.dto.transfers.TransferRequestDto;
import com.example.bankcards.dto.transfers.TransferResponseDto;
import com.example.bankcards.service.interfaces.TransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration"
})
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransferService transferService;

    @Test
    @DisplayName("POST /api/transfers - Should execute transfer between user's cards")
    @WithMockUser(username = "testuser")
    void transferBetweenMyCards_ShouldExecuteTransfer() throws Exception {
        TransferRequestDto request = new TransferRequestDto();
        request.setFromCardNumber("1234567890123456");
        request.setToCardNumber("6543210987654321");
        request.setAmount(new BigDecimal("100.00"));

        TransferResponseDto response = new TransferResponseDto(
                1L, "****3456", "****4321", new BigDecimal("100.00"),
                "SUCCESS", LocalDateTime.now()
        );

        when(transferService.transferBetweenUserCards(any(TransferRequestDto.class), eq("testuser")))
                .thenReturn(response);

        mockMvc.perform(post("/api/transfers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.fromCardMasked").value("****3456"))
                .andExpect(jsonPath("$.toCardMasked").value("****4321"))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    @DisplayName("GET /api/transfers/my - Should return user's transfer history")
    @WithMockUser(username = "testuser")
    void getMyTransferHistory_ShouldReturnTransferHistory() throws Exception {
        TransferResponseDto transfer = new TransferResponseDto(
                1L, "****3456", "****4321", new BigDecimal("100.00"),
                "SUCCESS", LocalDateTime.now()
        );
        Page<TransferResponseDto> page = new PageImpl<>(List.of(transfer));

        when(transferService.getUserTransferHistoryByUsername(eq("testuser"), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/api/transfers/my")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].status").value("SUCCESS"));
    }

    @Test
    @DisplayName("POST /api/transfers - Should return unauthorized for unauthenticated user")
    void transferBetweenMyCards_WhenUnauthorized_ShouldReturnUnauthorized() throws Exception {
        TransferRequestDto request = new TransferRequestDto();
        request.setFromCardNumber("1234567890123456");
        request.setToCardNumber("6543210987654321");
        request.setAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}