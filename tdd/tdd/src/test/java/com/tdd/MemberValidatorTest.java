package com.tdd;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.*;

class MemberValidatorTest {

    private MemberValidator validator;

    @BeforeEach
    void setUp() {
        validator = new MemberValidator();
    }

    @Test
    @DisplayName("정상적인 회원가입 정보는 성공한다")
    void 회원가입_성공() {
        // Given
        String email = "test@example.com";
        String password = "password123";

        // When
        boolean result = validator.validate(email, password);

        assertTrue(result);
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("이메일이 null 이면 실패하는가")
    void 회원가입_실패_이메일_null(String email) {
        // Given
        String password = "password123";

        // When
        boolean result = validator.validate(email, password);

        assertFalse(result);
    }

    @Test
    @DisplayName("@만 들어가면 성공하는가")
    void 회원가입_성공_이메일_이상() {
        String email = "test@";
        String password = "password123";

        boolean result = validator.validate(email, password);

        assertTrue(result);
    }



    @Test
    @DisplayName("비밀번호 8자 미만이면 회원가입에 실패")
    void 회원가입_실패_비밀번호_8자이상() {
        // Given
        String email = "test@example.com";
        String password = "pass";

        // When
        boolean result = validator.validate(email, password);

        assertFalse(result);
    }
    @ParameterizedTest
    @CsvSource({
            "test@example.com, true",
            "hello@gmail.com, true",
            "testexample.com, false",
            "test@, true",
            "'', false"
    })
    void 이메일_검증(String email, boolean expected) {

        // Given
        String password = "password123";

        // When
        boolean result = validator.validate(email, password);

        // Then
        assertEquals(expected, result);
    }
    @ParameterizedTest
    @CsvSource({
            "1234567, false",
            "12345678, true",
            "123456789, true"
    })
    void 비밀번호_길이_검증(String password, boolean expected) {
        boolean result = validator.validate("test@example.com", password);

        assertEquals(expected, result);
    }
}