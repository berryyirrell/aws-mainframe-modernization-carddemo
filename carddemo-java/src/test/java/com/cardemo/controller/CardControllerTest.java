package com.cardemo.controller;

import com.cardemo.dto.CardUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.exception.GlobalExceptionHandler;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
@Import(GlobalExceptionHandler.class)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void listAllCards_success() throws Exception {
        Card card = new Card();
        card.setCardNum("4111111111111111");
        card.setCardAcctId("00000000001");

        PagedResponse<Card> response = new PagedResponse<>(
                List.of(card), 0, 10, 1, 1, false, false);
        when(cardService.listAllCards(0, 10)).thenReturn(response);

        mockMvc.perform(get("/api/cards")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cardNum").value("4111111111111111"));
    }

    @Test
    @WithMockUser
    void listCardsByAccount_success() throws Exception {
        Card card = new Card();
        card.setCardNum("4111111111111111");
        card.setCardAcctId("00000000001");

        PagedResponse<Card> response = new PagedResponse<>(
                List.of(card), 0, 10, 1, 1, false, false);
        when(cardService.listCardsByAccount("00000000001", 0, 10)).thenReturn(response);

        mockMvc.perform(get("/api/cards/by-account/00000000001")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cardAcctId").value("00000000001"));
    }

    @Test
    @WithMockUser
    void getCard_success() throws Exception {
        Card card = new Card();
        card.setCardNum("4111111111111111");
        card.setCardActiveStatus("Y");

        when(cardService.getCard("4111111111111111")).thenReturn(card);

        mockMvc.perform(get("/api/cards/4111111111111111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardNum").value("4111111111111111"));
    }

    @Test
    @WithMockUser
    void getCard_notFound() throws Exception {
        when(cardService.getCard("9999999999999999"))
                .thenThrow(new ResourceNotFoundException("Card", "cardNum", "9999999999999999"));

        mockMvc.perform(get("/api/cards/9999999999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void updateCard_success() throws Exception {
        Card updated = new Card();
        updated.setCardNum("4111111111111111");
        updated.setCardEmbossedName("NEW NAME");

        when(cardService.updateCard(eq("4111111111111111"), any(CardUpdateRequest.class))).thenReturn(updated);

        CardUpdateRequest request = new CardUpdateRequest();
        request.setCardEmbossedName("NEW NAME");

        mockMvc.perform(put("/api/cards/4111111111111111")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardEmbossedName").value("NEW NAME"));
    }

    @Test
    @WithMockUser
    void getCardXref_success() throws Exception {
        CardXref xref = new CardXref();
        xref.setXrefCardNum("4111111111111111");
        xref.setXrefCustId("000000001");
        xref.setXrefAcctId("00000000001");

        when(cardService.getCardXref("4111111111111111")).thenReturn(xref);

        mockMvc.perform(get("/api/cards/4111111111111111/xref"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xrefCustId").value("000000001"));
    }
}
