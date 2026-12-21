package com.example.recon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.example.recon.ReconciliationResult.Category;
import com.example.recon.ReconciliationResult.Detail;
import com.example.recon.ReconciliationResult.Summary;

/**
 * 대사 핵심 로직.
 *
 * <p>규칙:
 * <ul>
 *   <li>txId 기준으로 양쪽을 맞춘다.</li>
 *   <li>한쪽 파일 안에서 txId가 중복되면 그 txId는 대사 대상에서 빼고
 *       DUPLICATE로 따로 보고한다. 어느 행이 진짜인지 코드가 임의로 고르면
 *       안 되기 때문이다(멱등성·원본 신뢰 문제).</li>
 *   <li>금액과 상태가 모두 다르면 AMOUNT_MISMATCH로 분류한다(금액이 정산의 본체).</li>
 *   <li>결과는 인메모리에 보관해 id로 다시 조회할 수 있다. 재시작하면 사라진다.</li>
 * </ul>
 */
@Service
public class ReconciliationService {

    private final Map<String, ReconciliationResult> store = new ConcurrentHashMap<>();

    public ReconciliationResult reconcile(List<Transaction> internal, List<Transaction> pg) {
        List<Detail> details = new ArrayList<>();
        long mismatchTotal = 0;

        Map<String, Transaction> internalById = indexUnique(internal, "internal", details);
        Map<String, Transaction> pgById = indexUnique(pg, "pg", details);
        for (Detail d : details) {
            // 중복 건 금액은 불일치 총액에 포함한다.
            mismatchTotal += d.internalAmount() != null ? d.internalAmount() : d.pgAmount();
        }

        for (Map.Entry<String, Transaction> e : internalById.entrySet()) {
            String txId = e.getKey();
            Transaction in = e.getValue();
            Transaction out = pgById.remove(txId);
            if (out == null) {
                details.add(new Detail(txId, Category.MISSING_IN_PG,
                        in.amount(), null, in.status().name(), null, null));
                mismatchTotal += in.amount();
            } else if (in.amount() != out.amount()) {
                details.add(new Detail(txId, Category.AMOUNT_MISMATCH,
                        in.amount(), out.amount(), in.status().name(), out.status().name(), null));
                mismatchTotal += Math.abs(in.amount() - out.amount());
            } else if (in.status() != out.status()) {
                details.add(new Detail(txId, Category.STATUS_MISMATCH,
                        in.amount(), out.amount(), in.status().name(), out.status().name(), null));
            } else {
                details.add(new Detail(txId, Category.MATCHED,
                        in.amount(), out.amount(), in.status().name(), out.status().name(), null));
            }
        }
        for (Transaction out : pgById.values()) {
            details.add(new Detail(out.txId(), Category.MISSING_IN_INTERNAL,
                    null, out.amount(), null, out.status().name(), null));
            mismatchTotal += out.amount();
        }

        Map<Category, Long> counts = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            counts.put(c, 0L);
        }
        for (Detail d : details) {
            counts.merge(d.category(), 1L, Long::sum);
        }

        Summary summary = new Summary(
                internal.size(),
                pg.size(),
                internal.stream().mapToLong(Transaction::amount).sum(),
                pg.stream().mapToLong(Transaction::amount).sum(),
                counts,
                mismatchTotal);

        ReconciliationResult result = new ReconciliationResult(UUID.randomUUID().toString(), summary, details);
        store.put(result.id(), result);
        return result;
    }

    public ReconciliationResult find(String id) {
        return store.get(id);
    }

    /** 중복 txId를 DUPLICATE 상세로 빼고, 유일한 거래만 txId 맵으로 돌려준다. */
    private Map<String, Transaction> indexUnique(List<Transaction> txs, String source, List<Detail> details) {
        Map<String, List<Transaction>> grouped = new LinkedHashMap<>();
        for (Transaction tx : txs) {
            grouped.computeIfAbsent(tx.txId(), k -> new ArrayList<>()).add(tx);
        }
        Map<String, Transaction> unique = new LinkedHashMap<>();
        for (Map.Entry<String, List<Transaction>> e : grouped.entrySet()) {
            List<Transaction> rows = e.getValue();
            if (rows.size() == 1) {
                unique.put(e.getKey(), rows.get(0));
            } else {
                long total = rows.stream().mapToLong(Transaction::amount).sum();
                boolean internalSide = source.equals("internal");
                details.add(new Detail(e.getKey(), Category.DUPLICATE,
                        internalSide ? total : null,
                        internalSide ? null : total,
                        internalSide ? rows.get(0).status().name() : null,
                        internalSide ? null : rows.get(0).status().name(),
                        source));
            }
        }
        return unique;
    }
}
