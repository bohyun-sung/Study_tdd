package com.example.recon;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 거래 CSV 파서.
 *
 * <p>형식: 헤더 {@code txId,amount,status,paidAt} 뒤에 거래 행이 이어진다.
 * 따옴표 안의 쉼표 같은 복잡한 CSV 규칙은 다루지 않는다(샘플·미니 프로젝트 범위).
 * 잘못된 행이 있으면 조용히 건너뛰지 않고 파일명과 줄 번호를 담아 실패시킨다.
 * 대사에서는 "빠진 행"이 곧 불일치이므로, 파싱 실패를 숨기면 안 되기 때문이다.
 */
public class TransactionCsvParser {

    public List<Transaction> parse(InputStream in, String sourceName) {
        List<Transaction> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                throw new CsvParseException(sourceName + ": 빈 파일입니다.");
            }
            if (!header.trim().equals("txId,amount,status,paidAt")) {
                throw new CsvParseException(sourceName + ": 헤더가 예상과 다릅니다: " + header.trim());
            }
            String line;
            int lineNo = 1;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                result.add(parseLine(line, sourceName, lineNo));
            }
        } catch (IOException e) {
            throw new CsvParseException(sourceName + ": 파일을 읽지 못했습니다: " + e.getMessage());
        }
        return result;
    }

    private Transaction parseLine(String line, String sourceName, int lineNo) {
        String[] cols = line.split(",", -1);
        if (cols.length != 4) {
            throw new CsvParseException(sourceName + " " + lineNo + "행: 컬럼이 4개가 아닙니다: " + line);
        }
        String txId = cols[0].trim();
        if (txId.isEmpty()) {
            throw new CsvParseException(sourceName + " " + lineNo + "행: txId가 비어 있습니다.");
        }
        long amount;
        try {
            amount = Long.parseLong(cols[1].trim());
        } catch (NumberFormatException e) {
            throw new CsvParseException(sourceName + " " + lineNo + "행: amount가 정수가 아닙니다: " + cols[1].trim());
        }
        Transaction.Status status;
        try {
            status = Transaction.Status.valueOf(cols[2].trim());
        } catch (IllegalArgumentException e) {
            throw new CsvParseException(sourceName + " " + lineNo + "행: status는 APPROVED/CANCELED 중 하나여야 합니다: " + cols[2].trim());
        }
        String paidAt = cols[3].trim();
        return new Transaction(txId, amount, status, paidAt);
    }
}
