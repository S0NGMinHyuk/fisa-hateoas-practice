package dev.hateoas.service;

import dev.hateoas.entity.User;
import dev.hateoas.filter.CustomUserDetails;
import dev.hateoas.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * username을 이용해 사용자 정보를 조회
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Loading user by username {}", username);
        Optional<User> userOptional = userRepository.findByUsername(username);

        // 사용자가 존재하지 않을 경우 예외 throw
        User user = userOptional.orElseThrow(() -> {
            log.error("User not found with username {}", username);
            return new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username);
        });

        log.info("DB에서 찾은 유저: {}, 암호화된 비번: {}", user.getUsername(), user.getPassword());
        return new CustomUserDetails(user);
    }
}
