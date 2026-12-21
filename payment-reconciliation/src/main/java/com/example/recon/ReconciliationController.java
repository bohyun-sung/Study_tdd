package com.example.recon;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/reconciliations")
public class ReconciliationController {

    private final ReconciliationService service;
    private final TransactionCsvParser parser = new TransactionCsvParser();

    public ReconciliationController(ReconciliationService service) {
        this.service = service;
    }

    /** 내부 거래 CSV(internal)와 PG 정산 CSV(pg)를 받아 대사 결과를 돌려준다. */
    @PostMapping
    public ReconciliationResult create(@RequestParam("internal") MultipartFile internal,
                                       @RequestParam("pg") MultipartFile pg) throws IOException {
        List<Transaction> internalTxs = parser.parse(internal.getInputStream(), "internal");
        List<Transaction> pgTxs = parser.parse(pg.getInputStream(), "pg");
        return service.reconcile(internalTxs, pgTxs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable String id) {
        ReconciliationResult result = service.find(id);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "해당 id의 대사 결과가 없습니다: " + id));
        }
        return ResponseEntity.ok(result);
    }

    @ExceptionHandler(CsvParseException.class)
    public ResponseEntity<Map<String, String>> handleParseError(CsvParseException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
