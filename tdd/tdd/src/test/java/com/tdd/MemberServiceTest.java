
package com.tdd;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private MemberService memberService;

    @Captor
    private ArgumentCaptor<Member> memberCaptor;

    @Test
    @DisplayName("회원가입 성공")
    void 회원가입_성공() {

        // Given
        String email = "test@example.com";

        given(memberRepository.existsByEmail(email))
                .willReturn(false);

        // When
        memberService.signUp(email);

        // Then
        then(memberRepository)
                .should()
                .save(any(Member.class));

        then(emailService)
                .should()
                .sendWelcomeEmail(email);
    }

    @DisplayName("DB 저장 실패 시 이메일을 발송하지 않는다")
    void 회원저장_실패() {

        // Given
        String email = "test@example.com";

        given(memberRepository.existsByEmail(email))
                .willReturn(false);

        willThrow(new RuntimeException("DB 저장 실패"))
                .given(memberRepository)
                .save(any(Member.class));

        // When & Then
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> memberService.signUp(email)
        );

        assertEquals("DB 저장 실패", exception.getMessage());

        then(emailService)
                .should(never())
                .sendWelcomeEmail(email);
    }
}
