package com.example.recon;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.recon.ReconciliationResult.Category;
import com.example.recon.Transaction.Status;

class ReconciliationServiceTest {

    private final ReconciliationService service = new ReconciliationService();

    private Transaction tx(String id, long amount, Status status) {
        return new Transaction(id, amount, status, "2026-12-20T10:00:00");
    }

    @Test
    void 샘플과_같은_구성에서_분류별_건수와_불일치_총액이_맞는다() {
        List<Transaction> internal = List.of(
                tx("TX-001", 10_000, Status.APPROVED),
                tx("TX-002", 20_000, Status.APPROVED),
                tx("TX-003", 30_000, Status.APPROVED),
                tx("TX-004", 40_000, Status.APPROVED),
                tx("TX-006", 60_000, Status.APPROVED),
                tx("TX-006", 60_000, Status.APPROVED),
                tx("TX-007", 70_000, Status.CANCELED));
        List<Transaction> pg = List.of(
                tx("TX-001", 10_000, Status.APPROVED),
                tx("TX-002", 19_000, Status.APPROVED),
                tx("TX-003", 30_000, Status.CANCELED),
                tx("TX-005", 50_000, Status.APPROVED),
                tx("TX-007", 70_000, Status.CANCELED));

        ReconciliationResult result = service.reconcile(internal, pg);

        assertThat(result.summary().internalCount()).isEqualTo(7);
        assertThat(result.summary().pgCount()).isEqualTo(5);
        assertThat(result.summary().internalTotalAmount()).isEqualTo(290_000);
        assertThat(result.summary().pgTotalAmount()).isEqualTo(179_000);
        assertThat(result.summary().categoryCounts())
                .containsEntry(Category.MATCHED, 2L)
                .containsEntry(Category.AMOUNT_MISMATCH, 1L)
                .containsEntry(Category.STATUS_MISMATCH, 1L)
                .containsEntry(Category.MISSING_IN_PG, 1L)
                .containsEntry(Category.MISSING_IN_INTERNAL, 1L)
                .containsEntry(Category.DUPLICATE, 1L);
        // 차액 1,000 + 내부에만 40,000 + PG에만 50,000 + 중복 120,000
        assertThat(result.summary().mismatchTotalAmount()).isEqualTo(211_000);
        assertThat(service.find(result.id())).isSameAs(result);
    }

    @Test
    void 금액과_상태가_모두_다르면_금액_불일치가_우선한다() {
        ReconciliationResult result = service.reconcile(
                List.of(tx("TX-1", 10_000, Status.APPROVED)),
                List.of(tx("TX-1", 9_000, Status.CANCELED)));

        assertThat(result.details()).singleElement()
                .extracting(d -> d.category())
                .isEqualTo(Category.AMOUNT_MISMATCH);
    }

    @Test
    void 빈_파일끼리_대사하면_전부_0이다() {
        ReconciliationResult result = service.reconcile(List.of(), List.of());

        assertThat(result.summary().internalCount()).isZero();
        assertThat(result.summary().mismatchTotalAmount()).isZero();
        assertThat(result.details()).isEmpty();
    }
}
