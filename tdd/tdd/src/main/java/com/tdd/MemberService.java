package com.tdd;

public class MemberService {

    private final MemberRepository memberRepository;
    private final EmailService emailService;

    public MemberService(
            MemberRepository memberRepository,
            EmailService emailService
    ) {
        this.memberRepository = memberRepository;
        this.emailService = emailService;
    }

    public void signUp(String email) {

        if (memberRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "이미 가입된 이메일입니다."
            );
        }

        Member member = new Member(email);

        memberRepository.save(member);

        emailService.sendWelcomeEmail(email);
    }
}