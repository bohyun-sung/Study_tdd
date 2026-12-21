
package com.tdd.study;

public class MemberValidator {

    public boolean validate(String email, String password) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "이메일은 필수입니다."
            );
        }

        if (!email.contains("@")) {
            throw new IllegalArgumentException(
                    "이메일 형식이 올바르지 않습니다."
            );
        }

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

        return true;
    }
}
