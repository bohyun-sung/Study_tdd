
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

        // 중복 회원이 아니므로 회원가입 진행
        when(memberRepository.existsByEmail(email))
                .thenReturn(false);

        // TODO 1
        // save()에서 RuntimeException 발생하도록 설정
        doThrow(new RuntimeException("DB 저장 실패"))
                .when(memberRepository)
                .save(any(Member.class));


        // When & Then
        // TODO 2
        // assertThrows로 예외 검증
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> memberService.signUp(email));

        assertEquals("DB 저장 실패", exception.getMessage());

        // 이메일 발송이 호출되지 않았는지 검증
        verify(emailService, never())
                .sendWelcomeEmail(email);
    }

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
