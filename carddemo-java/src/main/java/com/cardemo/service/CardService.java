package com.cardemo.service;

import com.cardemo.dto.CardUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.repository.CardRepository;
import com.cardemo.repository.CardXrefRepository;
import com.cardemo.validation.CardDemoValidator;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Card service - maps to COCRDLIC (Card List).
 * Preserves COBOL business logic for card listing and cross-reference lookups.
 * COBOL uses STARTBR CCXREF / READNEXT CCXREF pattern to browse cards by account.
 */
@Service
public class CardService {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final CardRepository cardRepository;
    private final CardXrefRepository cardXrefRepository;

    public CardService(CardRepository cardRepository, CardXrefRepository cardXrefRepository) {
        this.cardRepository = cardRepository;
        this.cardXrefRepository = cardXrefRepository;
    }

    /**
     * List cards by account ID - mirrors COCRDLIC PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. Validate acctId is numeric and non-blank
     * 2. STARTBR CXACAIX using acctId as alternate index key
     * 3. READNEXT CXACAIX to iterate over cross-reference records
     * 4. For each xref, READ CARDFILE using card number
     * 5. Display up to 7 cards per page (WS-MAX-CARDS-PER-PAGE)
     */
    public PagedResponse<Card> listCardsByAccount(String acctId, int page, int size) {
        CardDemoValidator.validateAccountId(acctId);
        if (size <= 0) size = DEFAULT_PAGE_SIZE;

        Page<Card> cardPage = cardRepository.findByCardAcctId(
                acctId, PageRequest.of(page, size, Sort.by("cardNum")));

        return new PagedResponse<>(
                cardPage.getContent(),
                cardPage.getNumber(),
                cardPage.getSize(),
                cardPage.getTotalElements(),
                cardPage.getTotalPages(),
                cardPage.hasNext(),
                cardPage.hasPrevious()
        );
    }

    /**
     * List all cards with pagination.
     */
    public PagedResponse<Card> listAllCards(int page, int size) {
        if (size <= 0) size = DEFAULT_PAGE_SIZE;

        Page<Card> cardPage = cardRepository.findAll(
                PageRequest.of(page, size, Sort.by("cardNum")));

        return new PagedResponse<>(
                cardPage.getContent(),
                cardPage.getNumber(),
                cardPage.getSize(),
                cardPage.getTotalElements(),
                cardPage.getTotalPages(),
                cardPage.hasNext(),
                cardPage.hasPrevious()
        );
    }

    /**
     * Get a single card by number.
     */
    public Card getCard(String cardNum) {
        CardDemoValidator.validateCardNumber(cardNum);
        return cardRepository.findById(cardNum)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "cardNum", cardNum));
    }

    /**
     * Update card details.
     * Mirrors COBOL REWRITE CARD-REC pattern.
     */
    @Transactional
    public Card updateCard(String cardNum, CardUpdateRequest request) {
        CardDemoValidator.validateCardNumber(cardNum);

        Card card = cardRepository.findById(cardNum)
                .orElseThrow(() -> new ResourceNotFoundException("Card", "cardNum", cardNum));

        if (request.getCardAcctId() != null) {
            card.setCardAcctId(request.getCardAcctId());
        }
        if (request.getCardCvvCode() != null) {
            card.setCardCvvCode(request.getCardCvvCode());
        }
        if (request.getCardEmbossedName() != null) {
            card.setCardEmbossedName(request.getCardEmbossedName());
        }
        if (request.getCardExpirationDate() != null) {
            CardDemoValidator.validateDate(request.getCardExpirationDate(), "Card Expiration Date");
            card.setCardExpirationDate(request.getCardExpirationDate());
        }
        if (request.getCardActiveStatus() != null) {
            CardDemoValidator.validateAccountStatus(request.getCardActiveStatus());
            card.setCardActiveStatus(request.getCardActiveStatus());
        }

        return cardRepository.save(card);
    }

    /**
     * Get cross-reference for a card number.
     */
    public CardXref getCardXref(String cardNum) {
        return cardXrefRepository.findById(cardNum)
                .orElseThrow(() -> new ResourceNotFoundException("CardXref", "cardNum", cardNum));
    }
}
