package com.example.bankcards.controller;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.dto.cards.NewCardDto;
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
import java.util.Calendar;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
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
class AdminCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CardService cardService;

    @Test
    @DisplayName("GET /api/admin/cards - Should return all cards for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void getAllCards_ShouldReturnCards() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setMaskedNumber("****3456");
        cardDto.setUserId(1L);
        cardDto.setStatus("ACTIVE");

        when(cardService.getAllCards(any())).thenReturn(List.of(cardDto));

        mockMvc.perform(get("/api/admin/cards")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].maskedNumber").value("****3456"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    @DisplayName("GET /api/admin/cards/{cardId} - Should return card by ID for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void getCardById_ShouldReturnCard() throws Exception {
        CardDto cardDto = new CardDto();
        cardDto.setId(1L);
        cardDto.setMaskedNumber("****3456");

        when(cardService.getCardById(1L)).thenReturn(cardDto);

        mockMvc.perform(get("/api/admin/cards/{cardId}", 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.maskedNumber").value("****3456"));
    }

    @Test
    @DisplayName("POST /api/admin/cards - Should create new card for ADMIN")
    @WithMockUser(roles = "ADMIN")
    void createCard_ShouldCreateCard() throws Exception {
        NewCardDto newCardDto = new NewCardDto();
        newCardDto.setUserId(1L);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 1);
        newCardDto.setValidityPeriod(calendar.getTime());

        newCardDto.setBalance(new BigDecimal("100.00"));

        CardDto createdCard = new CardDto();
        createdCard.setId(1L);
        createdCard.setMaskedNumber("****3456");

        when(cardService.createCard(any(NewCardDto.class))).thenReturn(createdCard);

        mockMvc.perform(post("/api/admin/cards")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCardDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.maskedNumber").value("****3456"));
    }

    @Test
    @DisplayName("GET /api/admin/cards - Should return forbidden for non-ADMIN user")
    @WithMockUser(roles = "USER")
    void getAllCards_WhenNotAdmin_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/cards"))
                .andExpect(status().isForbidden());
    }
}