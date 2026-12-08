package com.tdd;

public class MemberValidator {
    /**
     * 이메일이 null인지	null 체크
     * 이메일 형식이 올바른지	문자열 검증
     * 비밀번호가 8자 이상인지	문자열 길이 검증
     */
    public boolean validate(String email, String password) {
        if (email == null || email.isBlank()) {
            System.out.println("이메일이 null이 아님");
            throw new IllegalArgumentException();
        } else if (!email.contains("@")) {
            System.out.println("이메일이 형식이 아님");
            throw new IllegalArgumentException();
        } else if (password == null || password.length() < 8) {
            System.out.println("비밀번호가 8자 이상이 아님");
            throw new IllegalArgumentException();
        }
        return true;
    }

}
