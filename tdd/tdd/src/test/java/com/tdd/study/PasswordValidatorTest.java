
package com.tdd.study;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTest {

    private final PasswordValidator validator =
            new PasswordValidator();

    @Test
    @DisplayName("정상적인 비밀번호는 예외가 발생하지 않는다")
    void 정상_비밀번호() {
        assertDoesNotThrow(
                () -> validator.validate("password123")
        );
    }

    @ParameterizedTest
    @CsvSource({
            "'', 비밀번호는 필수입니다.",
            "'       ', 비밀번호는 필수입니다."
    })
    @DisplayName("비밀번호가 null이거나 비어 있으면 실패한다")
    void 필수값_검증(String password, String expectedMessage) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(password)
        );

        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest
    @NullSource
    void 비밀번호_null_검증(String password) {
        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(password)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "7, 비밀번호는 8자 이상이어야 합니다.",
            "21, 비밀번호는 20자 이하여야 합니다."
    })
    @DisplayName("비밀번호 길이가 허용 범위를 벗어나면 실패한다")
    void 길이_검증(int length, String expectedMessage) {
        String password = "a".repeat(length);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(password)
        );

        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "8",
            "9",
            "19",
            "20"
    })
    @DisplayName("비밀번호 길이가 허용 범위 안이면 성공한다")
    void 정상_길이_검증(int length) {
        String password = "a".repeat(length);

        assertDoesNotThrow(
                () -> validator.validate(password)
        );
    }
}
