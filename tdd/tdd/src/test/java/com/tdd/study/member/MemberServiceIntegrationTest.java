package com.tdd.study.member;

import com.tdd.study.member.MemberService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MemberServiceIntegrationTest {

    @Autowired
    private MemberService memberService;

    @Test
    @DisplayName("Spring Context에서 MemberService를 주입받는다")
    void memberService_빈_주입() {

        assertNotNull(memberService);
    }
}