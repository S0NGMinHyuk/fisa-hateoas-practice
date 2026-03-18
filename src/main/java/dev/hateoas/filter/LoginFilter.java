package dev.hateoas.filter;

import dev.hateoas.utils.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
public class LoginFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;

    // JSON 파싱을 위한 ObjectMapper 추가
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 로그인 요청 시 사용자 인증 처리
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest req, HttpServletResponse res) throws AuthenticationException {
        String username = null;
        String password = null;

        try {
            // 1. request의 InputStream을 통해 JSON 데이터를 Map으로 변환
            Map<String, String> loginData = objectMapper.readValue(req.getInputStream(), Map.class);

            username = loginData.get("username");
            password = loginData.get("password");

            log.info("JSON 로그인 시도 - Username: {}", username);

        } catch (IOException e) {
            log.error("로그인 JSON 파싱 에러", e);
            throw new RuntimeException("로그인 데이터 파싱 실패");
        }

        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(username, password);

        log.info("입력된 비밀번호: {}", password);
        // AuthenticationManager를 통해 인증 수행
        return authenticationManager.authenticate(authRequest);
    }

    /**
     * 로그인 성공 시 JWT 토큰 발급
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest req, HttpServletResponse res, FilterChain chain, Authentication auth) {
        CustomUserDetails customUserDetails = (CustomUserDetails) auth.getPrincipal();
        String username = customUserDetails.getUsername();
        Long userId = customUserDetails.getId();

        // 사용자 역할(Role) 조회
        String token = jwtUtil.createJwt(username, userId, 60 * 60 * 1000L); // 1시간 유효 토큰 생성

        log.info("JWT token: {}", token);
        res.addHeader("Authorization", "Bearer " + token); // JWT를 Authorization 헤더에 추가
    }

    /**
     * 로그인 실패 시 401 응답 반환
     */
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest req, HttpServletResponse res, AuthenticationException failed) {
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized 응답
    }
}
