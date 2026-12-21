package com.tdd.study.member;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
class MemberServiceIntegrationTest {

    @Autowired
    private MemberService memberService;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("Spring Context에서 MemberService를 주입받는다")
    void memberService_빈_주입() {

        assertNotNull(memberService);
    }

    @Test
    @DisplayName("ApplicationContext에서 MemberService Bean을 조회한다")
    void applicationContext_빈_조회() {
        // when
        MemberService bean = applicationContext.getBean(MemberService.class);

        // then
        assertNotNull(bean);
        assertSame(memberService, bean);
    }
}