package com.cardemo.model;

import java.io.Serializable;
import java.util.Objects;

public class TransactionCategoryBalanceId implements Serializable {

    private String acctId;
    private String tranTypeCd;
    private Integer tranCatCd;

    public TransactionCategoryBalanceId() {
    }

    public TransactionCategoryBalanceId(String acctId, String tranTypeCd, Integer tranCatCd) {
        this.acctId = acctId;
        this.tranTypeCd = tranTypeCd;
        this.tranCatCd = tranCatCd;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransactionCategoryBalanceId that = (TransactionCategoryBalanceId) o;
        return Objects.equals(acctId, that.acctId) &&
               Objects.equals(tranTypeCd, that.tranTypeCd) &&
               Objects.equals(tranCatCd, that.tranCatCd);
    }

    @Override
    public int hashCode() {
        return Objects.hash(acctId, tranTypeCd, tranCatCd);
    }
}
