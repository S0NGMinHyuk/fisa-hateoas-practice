package dev.hateoas.service;

import dev.hateoas.dto.SignUpDto;
import dev.hateoas.entity.User;
import dev.hateoas.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * 회원가입 기능
     * - 중복된 username 체크
     * - 비밀번호 암호화 후 저장
     */
    @Transactional
    public void signUp(SignUpDto signUpDto) {
        validateDuplicateUsername(signUpDto.username());
        User user = createUserEntity(signUpDto);
        userRepository.save(user);
    }

    /**
     * 중복된 username 체크
     */
    private void validateDuplicateUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 사용중인 아이디입니다.");
        }
    }

    /**
     * User 엔티티 생성 (비밀번호 암호화 적용)
     */
    private User createUserEntity(SignUpDto signUpDto) {
        return User.builder()
                .username(signUpDto.username())
                .password(bCryptPasswordEncoder.encode(signUpDto.password())) // 비밀번호 암호화
                .build();
    }
}
