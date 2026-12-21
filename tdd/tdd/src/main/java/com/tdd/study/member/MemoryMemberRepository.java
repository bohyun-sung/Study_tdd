package com.tdd.study.member;

import org.springframework.stereotype.Repository;

@Repository
public class MemoryMemberRepository implements MemberRepository{

    @Override
    public boolean existsByEmail(String email) {
        return false;
    }

    @Override
    public Member save(Member member) {
        return null;
    }
}
