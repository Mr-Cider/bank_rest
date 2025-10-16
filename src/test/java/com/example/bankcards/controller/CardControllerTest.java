package com.example.bankcards.controller;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.service.interfaces.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;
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
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CardService cardService;

    @Test
    @DisplayName("GET /api/cards/my - Should return user's cards for authenticated user")
    @WithMockUser(username = "testuser")
    void getMyCards_ShouldReturnUserCards() throws Exception {
        // Given
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setMaskedNumber("****3456");
        cardDto.setUserId(1L);
        cardDto.setUserFirstName("John");
        cardDto.setUserLastName("Doe");
        cardDto.setValidityPeriod(new Date());
        cardDto.setStatus("ACTIVE");
        cardDto.setBalance(new BigDecimal("100.00"));

        when(cardService.getMyCards("testuser")).thenReturn(List.of(cardDto));

        mockMvc.perform(get("/api/cards/my")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].maskedNumber").value("****3456"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    @DisplayName("POST /api/cards/{cardId}/block - Should block card for card owner")
    @WithMockUser(username = "testuser")
    void requestBlock_ShouldBlockCard() throws Exception {
        Long cardId = 1L;
        doNothing().when(cardService).requestBlock(cardId);

        mockMvc.perform(post("/api/cards/{cardId}/block", cardId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(cardService).requestBlock(cardId);
    }

    @Test
    @DisplayName("GET /api/cards/my - Should return forbidden for unauthorized user")
    void getMyCards_WhenUnauthorized_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/cards/my"))
                .andExpect(status().isForbidden());
    }
}