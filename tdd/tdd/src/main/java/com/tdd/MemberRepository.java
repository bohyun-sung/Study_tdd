package com.tdd;

public interface MemberRepository {

    boolean existsByEmail(String email);

    Member save(Member member);
}