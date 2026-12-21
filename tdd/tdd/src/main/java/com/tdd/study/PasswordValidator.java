
package com.tdd.study;

public class PasswordValidator {

    public void validate(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "비밀번호는 필수입니다."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "비밀번호는 8자 이상이어야 합니다."
            );
        }

        if (password.length() > 20) {
            throw new IllegalArgumentException(
                    "비밀번호는 20자 이하여야 합니다."
            );
        }
    }
}
