package com.cardemo.controller;

import com.cardemo.dto.CardUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.model.Card;
import com.cardemo.model.CardXref;
import com.cardemo.service.CardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Card controller - REST endpoints replacing CICS COCRDLIC screen.
 */
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    /**
     * GET /api/cards - List all cards with pagination.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<Card>> listAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(cardService.listAllCards(page, size));
    }

    /**
     * GET /api/cards/by-account/{acctId} - List cards by account.
     * Replaces COCRDLIC CICS transaction.
     * Uses cross-reference index (CXACAIX) to find cards for account.
     */
    @GetMapping("/by-account/{acctId}")
    public ResponseEntity<PagedResponse<Card>> listCardsByAccount(
            @PathVariable String acctId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(cardService.listCardsByAccount(acctId, page, size));
    }

    /**
     * GET /api/cards/{cardNum} - Get card details.
     */
    @GetMapping("/{cardNum}")
    public ResponseEntity<Card> getCard(@PathVariable String cardNum) {
        return ResponseEntity.ok(cardService.getCard(cardNum));
    }

    /**
     * PUT /api/cards/{cardNum} - Update card details.
     */
    @PutMapping("/{cardNum}")
    public ResponseEntity<Card> updateCard(
            @PathVariable String cardNum,
            @RequestBody CardUpdateRequest request) {
        return ResponseEntity.ok(cardService.updateCard(cardNum, request));
    }

    /**
     * GET /api/cards/{cardNum}/xref - Get card cross-reference.
     */
    @GetMapping("/{cardNum}/xref")
    public ResponseEntity<CardXref> getCardXref(@PathVariable String cardNum) {
        return ResponseEntity.ok(cardService.getCardXref(cardNum));
    }
}
