package com.tdd.study.member;

import org.springframework.stereotype.Repository;


public interface MemberRepository {

    boolean existsByEmail(String email);

    Member save(Member member);
}