package com.example.recon;

/**
 * 거래 한 건.
 *
 * <p>금액은 원(KRW) 단위 {@code long}으로 다룬다. 원화 결제는 소수점이 없고,
 * 부동소수점 오차를 피하면서 합산·비교를 단순하게 유지하기 위해서다.
 * 다통화·소수 단위가 필요해지면 BigDecimal + 통화 코드로 확장한다.
 */
public record Transaction(String txId, long amount, Status status, String paidAt) {

    public enum Status {
        APPROVED,
        CANCELED
    }
}
