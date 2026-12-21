package com.example.recon;

import java.util.List;
import java.util.Map;

/** 대사 결과 전체. 요약(summary)과 건별 상세(details)로 구성된다. */
public record ReconciliationResult(String id, Summary summary, List<Detail> details) {

    public enum Category {
        /** 양쪽 모두 있고 금액·상태가 같음 */
        MATCHED,
        /** 양쪽 모두 있으나 금액이 다름 */
        AMOUNT_MISMATCH,
        /** 양쪽 모두 있으나 상태가 다름 (금액도 다르면 금액 불일치가 우선) */
        STATUS_MISMATCH,
        /** 내부에만 있고 PG 정산 파일에 없음 */
        MISSING_IN_PG,
        /** PG에만 있고 내부에 없음 */
        MISSING_IN_INTERNAL,
        /** 한쪽 파일 안에서 같은 txId가 두 번 이상 등장 */
        DUPLICATE
    }

    /**
     * @param internalCount       내부 파일 거래 건수(중복 포함 원본 행 수)
     * @param pgCount             PG 파일 거래 건수(중복 포함 원본 행 수)
     * @param internalTotalAmount 내부 금액 합계(원, 중복 포함)
     * @param pgTotalAmount       PG 금액 합계(원, 중복 포함)
     * @param categoryCounts      분류별 건수
     * @param mismatchTotalAmount 불일치 총액(원): 금액 불일치의 차액 절대값 합
     *                            + 한쪽에만 있는 거래 금액 합 + 중복 거래 금액 합
     */
    public record Summary(
            int internalCount,
            int pgCount,
            long internalTotalAmount,
            long pgTotalAmount,
            Map<Category, Long> categoryCounts,
            long mismatchTotalAmount) {
    }

    /**
     * 건별 상세. 한쪽에만 있는 거래는 없는 쪽 필드가 null이다.
     *
     * @param source DUPLICATE일 때 어느 파일에서 중복됐는지("internal"/"pg"), 그 외 null
     */
    public record Detail(
            String txId,
            Category category,
            Long internalAmount,
            Long pgAmount,
            String internalStatus,
            String pgStatus,
            String source) {
    }
}
