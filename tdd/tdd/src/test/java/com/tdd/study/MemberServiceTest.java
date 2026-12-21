//
//package com.tdd;
//
//import com.tdd.member.Member;
//import com.tdd.member.MemberRepository;
//import com.tdd.member.MemberService;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Captor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.BDDMockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class MemberServiceTest {
//
//    @Mock
//    private MemberRepository memberRepository;
//
//    @Mock
//    private EmailService emailService;
//
//    @InjectMocks
//    private MemberService memberService;
//
//    @Captor
//    private ArgumentCaptor<Member> memberCaptor;
//
//    /**
//     *  existsByEmail()이 false를 반환하도록 설정
//     *  memberService.signUp(email) 실행
//     *  save() 1회 호출 검증
//     *  sendWelcomeEmail() 1회 호출 검증
//     */
//    @Test
//    @DisplayName("회원가입 성공")
//    void 회원가입_성공() {
//
//        // Given
//        String email = "test@example.com";
//
//        given(memberRepository.existsByEmail(email))
//                .willReturn(false);
//
//        // When
//        memberService.signUp(email);
//
//        // Then
//        then(memberRepository)
//                .should()
//                .save(any(Member.class));
//
//        then(emailService)
//                .should()
//                .sendWelcomeEmail(email);
//    }
//
//    /**
//     *  existsByEmail()이 true를 반환하도록 설정
//     *  IllegalArgumentException 검증
//     *  save() 호출되지 않았는지 검증
//     *  이메일 발송되지 않았는지 검증
//     */
//    @Test
//    @DisplayName("중복_이메일")
//    void 중복_이메일() {
//
//        // given
//        String email = "test@example.com";
//
//        given(memberRepository.existsByEmail(email))
//                .willReturn(true);
//
//        IllegalArgumentException exception = assertThrows(
//                IllegalArgumentException.class,
//                () -> memberService.signUp(email));
//
//        assertEquals("이미 가입된 이메일입니다.", exception.getMessage());
//
//        then(memberRepository)
//                .should(never())
//                .save(any(Member.class));
//
//        then(emailService)
//                .should(never())
//                .sendWelcomeEmail(email);
//    }
//
//    /**
//     * existsByEmail()이 false를 반환하도록 설정
//     * save()에서 RuntimeException 발생
//     * 예외 메시지 검증
//     * 이메일 발송되지 않았는지 검증
//     */
//    @Test
//    @DisplayName("DB_저장_실패")
//    void DB_저장_실패() {
//
//        // given
//        String email = "test@example.com";
//
//        given(memberRepository.existsByEmail(email))
//                .willReturn(false);
//
//        willThrow(new RuntimeException("DB 저장 실패"))
//                .given(memberRepository)
//                .save(any(Member.class));
//
//        // when & then
//        RuntimeException exception = assertThrows(
//                RuntimeException.class,
//                () -> memberService.signUp(email));
//
//        assertEquals("DB 저장 실패", exception.getMessage());
//
//        then(emailService)
//                .should(never())
//                .sendWelcomeEmail(email);
//    }
//
//}
