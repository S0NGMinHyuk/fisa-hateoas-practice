package dev.hateoas.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.*;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    static {
        SpringDocUtils.getConfig().addAnnotationsToIgnore(
                org.springframework.security.core.annotation.AuthenticationPrincipal.class
        );
    }

    @Bean
    public OpenAPI openAPI() {
        String jwtSchemeName = "jwtAuth";
        SecurityRequirement securityRequirement = new SecurityRequirement().addList(jwtSchemeName);

        // 1. JWT 인증 설정
        Components components = new Components()
                .addSecuritySchemes(jwtSchemeName, new SecurityScheme()
                        .name(jwtSchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"));

        // 2. 로그인 경로 수동 추가 (필터 기반 로그인 대응)
        PathItem loginPath = new PathItem()
                .post(new Operation()
                        .tags(List.of("User")) // Auth 그룹으로 묶음
                        .summary("로그인")
                        .description("ID와 비밀번호를 입력하여 JWT 토큰을 발급받습니다.")
                        .requestBody(new RequestBody()
                                .content(new Content().addMediaType("application/json",
                                        new MediaType().schema(new Schema<>()
                                                .addProperty("username", new StringSchema().example("testuser"))
                                                .addProperty("password", new StringSchema().example("1234"))))))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("로그인 성공 (헤더 혹은 바디로 토큰 반환)"))
                                .addApiResponse("401", new ApiResponse().description("인증 실패"))));

        return new OpenAPI()
                .info(new Info()
                        .title("HATEOAS Product API")
                        .description("상품 등록 및 조회 서비스를 위한 API 명세서")
                        .version("v1.0.0"))
                .addSecurityItem(securityRequirement)
                .components(components)
                // 경로 추가
                .path("/login", loginPath);
    }
}