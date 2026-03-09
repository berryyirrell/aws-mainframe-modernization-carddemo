package com.cardemo.dto;

public class CardUpdateRequest {

    private String cardAcctId;
    private Integer cardCvvCode;
    private String cardEmbossedName;
    private String cardExpirationDate;
    private String cardActiveStatus;

    public CardUpdateRequest() {
    }

    public String getCardAcctId() {
        return cardAcctId;
    }

    public void setCardAcctId(String cardAcctId) {
        this.cardAcctId = cardAcctId;
    }

    public Integer getCardCvvCode() {
        return cardCvvCode;
    }

    public void setCardCvvCode(Integer cardCvvCode) {
        this.cardCvvCode = cardCvvCode;
    }

    public String getCardEmbossedName() {
        return cardEmbossedName;
    }

    public void setCardEmbossedName(String cardEmbossedName) {
        this.cardEmbossedName = cardEmbossedName;
    }

    public String getCardExpirationDate() {
        return cardExpirationDate;
    }

    public void setCardExpirationDate(String cardExpirationDate) {
        this.cardExpirationDate = cardExpirationDate;
    }

    public String getCardActiveStatus() {
        return cardActiveStatus;
    }

    public void setCardActiveStatus(String cardActiveStatus) {
        this.cardActiveStatus = cardActiveStatus;
    }
}
