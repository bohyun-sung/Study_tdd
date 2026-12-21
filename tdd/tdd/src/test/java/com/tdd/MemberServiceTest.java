
package com.tdd;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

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
    @DisplayName("회원가입 성공 시 회원 저장과 이메일 발송을 수행한다")
    void 회원가입_성공() {

        // Given
        String email = "test@example.com";

        // TODO 1
        // existsByEmail()이 false를 반환하도록 설정
        when(memberRepository.existsByEmail(email))
                .thenReturn(false);
        // When
        memberService.signUp(email);

        // Then
        // TODO 2
        // save()가 1회 호출되었는지 검증
//        verify(memberRepository, times(1))
//                .save(any(Member.class));

        verify(memberRepository)
                .save(memberCaptor.capture());

        Member savedMember = memberCaptor.getValue();

        assertEquals(
                "test@example.com",
                savedMember.email()
        );
        // TODO 3
        // sendWelcomeEmail()이 1회 호출되었는지 검증
//        verify(emailService, times(1))
//                .sendWelcomeEmail(email);
    }

    // TODO 4
    @Test
    @DisplayName("중복 이메일 예외 테스트 작성")
    void 중복_이메일() {
        String email = "test@example.com";
        when(memberRepository.existsByEmail(email))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class, () -> memberService.signUp(email)
        );

        assertEquals("이미 가입된 이메일입니다.", exception.getMessage());

    }
    // TODO 5
    @Test
    @DisplayName("중복 이메일일 때 save()가 호출되지 않는지 검증")
    void 중복_이메일일_때_save_호출() {
        String email = "test@example.com";
        when(memberRepository.existsByEmail(email))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> memberService.signUp(email)
        );

        verify(memberRepository, never())
                .save(any(Member.class));

        verify(emailService, never())
                .sendWelcomeEmail(anyString());

    }
}
