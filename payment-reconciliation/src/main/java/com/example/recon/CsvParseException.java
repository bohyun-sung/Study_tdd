package com.example.recon;

/** CSV 파싱 실패. 어느 파일의 몇 번째 줄이 왜 틀렸는지 담는다. */
public class CsvParseException extends RuntimeException {

    public CsvParseException(String message) {
        super(message);
    }
}
