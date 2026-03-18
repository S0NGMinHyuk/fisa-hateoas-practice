# 📦 HATEOAS & RESTful API Product Service

본 프로젝트는 **Spring Boot**를 기반으로 한 상품 관리 시스템입니다. 단순한 CRUD를 넘어 **HATEOAS**를 적용하여 자기 제어 가능한(Self-descriptive) RESTful API를 지향하며, **Spring Security**와 **JWT**를 이용한 보안 설정을 포함하고 있습니다.

---

## 🛠 Tech Stack
- **Language**: Java 17 (Record Type 활용)
- **Framework**: Spring Boot 3.x
- **Security**: Spring Security, JWT (Custom Filter 기반)
- **Persistence**: Spring Data JPA, H2 Database
- **Documentation**: Springdoc-openapi (Swagger)
- **Validation**: Jakarta Bean Validation

---

## 🚀 Key Features

### 1. Java Record & Validation
- **Record** 타입을 사용하여 불변 DTO를 간결하게 정의했습니다.
- `@NotBlank`, `@PositiveOrZero` 등 **Bean Validation**을 통해 데이터 무결성을 보장합니다.

### 2. HATEOAS (Hypermedia As The Engine Of Application State)
- 응답 객체에 `_links` 필드를 포함하여 클라이언트가 다음 동작(상세 조회, 수정, 삭제, 목록 이동)을 API 응답만으로 파악할 수 있게 설계했습니다.
- URI 템플릿(`{?category,page,size}`)을 활용한 동적 링크 생성을 지원합니다.

### 3. Spring Security & API Security
- **JWT(JSON Web Token)**를 이용한 무상태(Stateless) 인증을 구현했습니다.
- `@AuthenticationPrincipal`을 활용해 컨트롤러에서 인증된 사용자 정보에 안전하게 접근합니다.
- `@RestControllerAdvice`를 활용한 전역 예외 처리로 보안 및 로직 에러(403 Forbidden 등)를 일관되게 응답합니다.

---

## 📖 API Documentation & Test

프로젝트 실행 후 아래 브라우저 주소를 통해 전체 API 명세 확인 및 테스트가 가능합니다.

* **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
    * **인증 방법**:
        1. `/login` API로 ID/PW 전송 후 JWT 토큰 발급.
        2. Swagger 상단의 **'Authorize'** 버튼 클릭 후 토큰 입력.
        3. 이후 인증이 필요한 상품 등록/수정/삭제 API 테스트 가능.

---

## 🔗 HATEOAS Response Example

상품 등록 시 반환되는 RESTful한 응답 예시입니다.

```json
{
  "id": 14,
  "name": "맥북 pro",
  "description": "M3 칩 탑재",
  "price": 3500000,
  "stock": 5,
  "category": "ELECTRONICS",
  "userId": 1,
  "_links": {
    "self": { "href": "http://localhost:8080/api/products/14" },
    "profile": { "href": "http://localhost:8080/swagger-ui/index.html" },
    "update-product": { "href": "http://localhost:8080/api/products/14", "type": "PUT" },
    "delete-product": { "href": "http://localhost:8080/api/products/14", "type": "DELETE" },
    "list-products": { "href": "http://localhost:8080/api/products{?category,page,size}", "type": "GET" }
  }
}
```
---
## 📂 Project Structure
```angular2html
dev.hateoas
├── config         # Swagger, Security 설정 클래스
├── controller     # REST API 컨트롤러 (HATEOAS 링크 구현)
├── dto            # Request(Record), Response(RepresentationModel)
├── entity         # JPA Entities (Product, User 연관관계 매핑)
├── filter         # Security JWT Authentication Filter
├── repository     # Spring Data JPA 인터페이스
└── service        # Business Logic & Exception Handling
```