package com.cardemo.service;

import com.cardemo.dto.CardUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.repository.CardRepository;
import com.cardemo.repository.CardXrefRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardXrefRepository cardXrefRepository;

    @InjectMocks
    private CardService cardService;

    private Card testCard;
    private CardXref testXref;

    @BeforeEach
    void setUp() {
        testCard = new Card();
        testCard.setCardNum("4111111111111111");
        testCard.setCardAcctId("00000000001");
        testCard.setCardCvvCode(123);
        testCard.setCardEmbossedName("JOHN M DOE");
        testCard.setCardExpirationDate("2025-01-15");
        testCard.setCardActiveStatus("Y");

        testXref = new CardXref();
        testXref.setXrefCardNum("4111111111111111");
        testXref.setXrefCustId("000000001");
        testXref.setXrefAcctId("00000000001");
    }

    @Test
    void listCardsByAccount_success() {
        Page<Card> page = new PageImpl<>(List.of(testCard));
        when(cardRepository.findByCardAcctId(eq("00000000001"), any(Pageable.class))).thenReturn(page);

        PagedResponse<Card> result = cardService.listCardsByAccount("00000000001", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testCard.getCardNum(), result.getContent().get(0).getCardNum());
    }

    @Test
    void listCardsByAccount_invalidAcctId() {
        assertThrows(ValidationException.class,
                () -> cardService.listCardsByAccount("ABC", 0, 10));
    }

    @Test
    void listCardsByAccount_defaultSize() {
        Page<Card> page = new PageImpl<>(List.of(testCard));
        when(cardRepository.findByCardAcctId(eq("00000000001"), any(Pageable.class))).thenReturn(page);

        PagedResponse<Card> result = cardService.listCardsByAccount("00000000001", 0, 0);
        assertNotNull(result);
    }

    @Test
    void listAllCards_success() {
        Page<Card> page = new PageImpl<>(List.of(testCard));
        when(cardRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<Card> result = cardService.listAllCards(0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void getCard_success() {
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));

        Card result = cardService.getCard("4111111111111111");

        assertEquals(testCard, result);
    }

    @Test
    void getCard_notFound() {
        when(cardRepository.findById("9999999999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cardService.getCard("9999999999999999"));
    }

    @Test
    void getCard_invalidCardNum() {
        assertThrows(ValidationException.class,
                () -> cardService.getCard("ABC"));
    }

    @Test
    void updateCard_success() {
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        CardUpdateRequest request = new CardUpdateRequest();
        request.setCardEmbossedName("JANE DOE");

        Card result = cardService.updateCard("4111111111111111", request);
        assertNotNull(result);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void updateCard_invalidExpirationDate() {
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));

        CardUpdateRequest request = new CardUpdateRequest();
        request.setCardExpirationDate("2024-13-01");

        assertThrows(ValidationException.class,
                () -> cardService.updateCard("4111111111111111", request));
    }

    @Test
    void updateCard_invalidStatus() {
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));

        CardUpdateRequest request = new CardUpdateRequest();
        request.setCardActiveStatus("X");

        assertThrows(ValidationException.class,
                () -> cardService.updateCard("4111111111111111", request));
    }

    @Test
    void updateCard_allFields() {
        when(cardRepository.findById("4111111111111111")).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        CardUpdateRequest request = new CardUpdateRequest();
        request.setCardAcctId("00000000002");
        request.setCardCvvCode(456);
        request.setCardEmbossedName("NEW NAME");
        request.setCardExpirationDate("2026-12-31");
        request.setCardActiveStatus("N");

        Card result = cardService.updateCard("4111111111111111", request);
        assertNotNull(result);
    }

    @Test
    void updateCard_notFound() {
        when(cardRepository.findById("9999999999999999")).thenReturn(Optional.empty());

        CardUpdateRequest request = new CardUpdateRequest();
        assertThrows(ResourceNotFoundException.class,
                () -> cardService.updateCard("9999999999999999", request));
    }

    @Test
    void getCardXref_success() {
        when(cardXrefRepository.findById("4111111111111111")).thenReturn(Optional.of(testXref));

        CardXref result = cardService.getCardXref("4111111111111111");

        assertEquals(testXref, result);
    }

    @Test
    void getCardXref_notFound() {
        when(cardXrefRepository.findById("9999999999999999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cardService.getCardXref("9999999999999999"));
    }
}
