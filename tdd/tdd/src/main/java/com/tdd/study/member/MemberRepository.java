package com.tdd.study.member;

public interface MemberRepository {

    boolean existsByEmail(String email);

    Member save(Member member);
}