package com.cardemo.dto;

public class BillPaymentRequest {

    private String acctId;
    private boolean confirmed;

    public BillPaymentRequest() {
    }

    public BillPaymentRequest(String acctId, boolean confirmed) {
        this.acctId = acctId;
        this.confirmed = confirmed;
    }

    public String getAcctId() {
        return acctId;
    }

    public void setAcctId(String acctId) {
        this.acctId = acctId;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }
}
