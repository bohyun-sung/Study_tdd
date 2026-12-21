package com.example.recon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

class TransactionCsvParserTest {

    private final TransactionCsvParser parser = new TransactionCsvParser();

    private ByteArrayInputStream csv(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void 정상_CSV를_파싱한다() {
        List<Transaction> txs = parser.parse(csv(
                "txId,amount,status,paidAt\nTX-1,10000,APPROVED,2026-12-20T10:00:00\n"), "internal");

        assertThat(txs).singleElement().satisfies(tx -> {
            assertThat(tx.txId()).isEqualTo("TX-1");
            assertThat(tx.amount()).isEqualTo(10_000);
            assertThat(tx.status()).isEqualTo(Transaction.Status.APPROVED);
        });
    }

    @Test
    void 금액이_정수가_아니면_파일명과_줄번호를_담아_실패한다() {
        assertThatThrownBy(() -> parser.parse(csv(
                "txId,amount,status,paidAt\nTX-1,10,000,APPROVED,2026-12-20T10:00:00\n"), "pg"))
                .isInstanceOf(CsvParseException.class)
                .hasMessageContaining("pg");
    }

    @Test
    void 헤더가_다르면_실패한다() {
        assertThatThrownBy(() -> parser.parse(csv("id,amount\nTX-1,10000\n"), "internal"))
                .isInstanceOf(CsvParseException.class)
                .hasMessageContaining("헤더");
    }
}
