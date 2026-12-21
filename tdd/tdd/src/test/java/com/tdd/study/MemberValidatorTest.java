
package com.tdd.study;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.*;

class MemberValidatorTest {

    private MemberValidator validator;

    @BeforeEach
    void setUp() {
        validator = new MemberValidator();
    }

    @Test
    @DisplayName("정상적인 회원가입 정보는 예외가 발생하지 않는다")
    void 회원가입_성공() {
        assertDoesNotThrow(
                () -> validator.validate(
                        "test@example.com",
                        "password123"
                )
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("이메일이 null이면 예외가 발생한다")
    void 이메일_null_예외(String email) {
        String password = "password123";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(email, password)
        );

        assertEquals("이메일은 필수입니다.", exception.getMessage());
    }

    @Test
    @DisplayName("@가 없는 이메일은 예외가 발생한다")
    void 이메일_형식_예외() {
        String email = "test";
        String password = "password123";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(email, password)
        );

        assertEquals(
                "이메일 형식이 올바르지 않습니다.",
                exception.getMessage()
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("비밀번호가 null이면 예외가 발생한다")
    void 비밀번호_null_예외(String password) {
        String email = "test@example.com";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(email, password)
        );

        assertEquals("비밀번호는 필수입니다.", exception.getMessage());
    }

    @Test
    @DisplayName("비밀번호가 7자이면 예외가 발생한다")
    void 비밀번호_7자_예외() {
        String email = "test@example.com";
        String password = "pass123";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(email, password)
        );

        assertEquals(
                "비밀번호는 8자 이상이어야 합니다.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("비밀번호가 정확히 8자이면 성공한다")
    void 비밀번호_8자_성공() {
        String email = "test@example.com";
        String password = "pass1234";

        assertDoesNotThrow(
                () -> validator.validate(email, password)
        );
    }
}
