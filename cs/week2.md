# HTTP/HTTPS & 네트워크 개념 정리

## 목차
1. [HTTP 기본 개념](#http-기본-개념)
2. [HTTP와 HTTPS](#http와-https)
3. [HTTP 상태 코드](#http-상태-코드)
4. [쿠키/세션 vs 토큰](#쿠키세션-vs-토큰)
5. [CORS](#cors-cross-origin-resource-sharing)
6. [DNS와 CDN](#dns와-cdn)
7. [REST API](#rest-api)
8. [면접 질문 정리](#면접-질문-정리)

---

## HTTP 기본 개념

### HTTP란?
**HTTP(Hyper Text Transfer Protocol)**은 서버/클라이언트 모델을 따라 데이터를 주고 받기 위한 프로토콜입니다.

- 80번 포트 사용
- TCP/IP 위에서 작동
- **Stateless** 프로토콜
- Method, Path, Version, Headers, Body로 구성

### HTTP 구조

#### 요청(Request)
```http
POST /api/login HTTP/1.1              ← Method, Path, Version
Host: example.com                      ← Headers
Content-Type: application/json
Cookie: session_id=abc123

{"username": "user", "password": "pw"} ← Body
```

#### 응답(Response)
```http
HTTP/1.1 200 OK                        ← Version, Status Code, Status Text
Content-Type: application/json         ← Headers
Set-Cookie: token=xyz789

{"message": "로그인 성공"}              ← Body
```

#### Spring Boot 예제
```java
@RestController
@RequestMapping("/api")
public class UserController {

    // GET 요청 - Path Variable 사용
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        User user = new User(id, "홍길동", "hong@example.com");
        return ResponseEntity.ok(user);  // 200 OK + Body
    }

    // POST 요청 - Request Body 사용
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response) {

        String username = request.getUsername();
        String password = request.getPassword();

        // 로그인 처리...
        String token = "generated-token-xyz789";

        // 응답 헤더에 쿠키 설정
        Cookie cookie = new Cookie("token", token);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(3600);
        response.addCookie(cookie);

        return ResponseEntity.ok(
            new LoginResponse("로그인 성공", token)
        );
    }
}
```

---

## HTTP 특징

### 1. Connectionless (비연결지향)

클라이언트가 요청을 한 후 응답을 받으면 그 연결을 끊어버리는 특징

```
[Keep-Alive 없을 때]
요청1: TCP 연결 → HTTP 요청/응답 → TCP 종료
요청2: TCP 연결 → HTTP 요청/응답 → TCP 종료  (3-way handshake 반복!)

[Keep-Alive 있을 때]
요청1: TCP 연결 → HTTP 요청/응답
요청2: ────────→ HTTP 요청/응답  (같은 TCP 연결 재사용!)
요청3: ────────→ HTTP 요청/응답
```

**Keep-Alive**: TCP 소켓 연결 자체를 일정 시간 유지해서 재사용 (HTTP/1.1에서 기본값)

### 2. Stateless (무상태)

서버가 이전 요청을 기억하지 않는다는 의미

**예시:**
- 1번 요청: "안녕" → 서버: "안녕하세요"
- 2번 요청: "내 이름 뭐야?" → 서버: "모릅니다" (1번 요청을 기억 안 함)

**해결책**: 매 요청마다 필요한 모든 정보를 함께 전송 (쿠키/토큰)

```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    // 쿠키로 인증 정보 받기
    @GetMapping
    public ResponseEntity<List<Order>> getOrders(
            @CookieValue(value = "token", required = false) String token) {

        // 매 요청마다 토큰 검증 필요 (Stateless이므로)
        if (token == null || !isValidToken(token)) {
            return ResponseEntity.status(401).build();
        }

        List<Order> orders = orderService.getOrders();
        return ResponseEntity.ok(orders);
    }

    // 헤더로 인증 정보 받기 (더 일반적)
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody OrderRequest request) {

        String token = authHeader.replace("Bearer ", "");

        if (!isValidToken(token)) {
            return ResponseEntity.status(401).build();
        }

        Order order = orderService.create(request);
        return ResponseEntity.status(201).body(order);
    }
}
```

---

## HTTP와 HTTPS

### HTTP vs HTTPS 차이점

| 구분 | HTTP | HTTPS |
|------|------|-------|
| 보안 | 암호화 없음 (평문 전송) | SSL/TLS로 암호화 |
| 포트 | 80 | 443 |
| 속도 | 빠름 | 약간 느림 (암호화 처리) |
| 인증서 | 불필요 | SSL 인증서 필요 |
| URL | http:// | https:// |

### HTTPS가 필요한 이유

1. **데이터 암호화** - 비밀번호, 카드 정보 등 중요 데이터 보호
2. **신뢰성** - 사이트가 진짜인지 인증서로 확인
3. **SEO 우대** - 구글이 HTTPS 사이트를 우선 노출
4. **중간자 공격 방지** - 해커가 데이터를 가로채도 읽을 수 없음

### 대칭키 vs 비대칭키

| 구분 | 대칭키 | 비대칭키 |
|------|--------|----------|
| 키 개수 | 1개 (같은 키) | 2개 (공개키 + 개인키) |
| 속도 | ⚡ 빠름 | 🐢 느림 (약 1000배) |
| 용도 | 대용량 데이터 | 키 교환, 전자서명 |
| 예시 | AES, ChaCha20 | RSA, ECC |
| 키 배포 | 어려움 😰 | 쉬움 😊 |

---

## HTTP 동작 과정

```
[클라이언트]                           [서버]
     |                                    |
     |---(1) TCP 3-way handshake-------->|
     |<-----------------------------------|
     |                                    |
     |---(2) HTTP 요청 (평문)------------>|
     |    GET /login?id=admin&pw=1234    |
     |                                    |
     |<---(3) HTTP 응답 (평문)-----------|
     |    200 OK + HTML 데이터            |
```

**문제점**: 중간에 누가 가로채면 id와 pw가 그대로 노출됨!

---

## HTTPS (TLS/SSL) 동작 과정

```
[클라이언트]                           [서버]
     |                                    |
     |---(1) TCP 3-way handshake-------->|
     |<-----------------------------------|
     |                                    |
     |---(2) Client Hello---------------->|
     |    (지원하는 암호화 방식 목록)        |
     |                                    |
     |<---(3) Server Hello---------------|
     |    (선택한 암호화 방식 + 인증서)      |
     |                                    |
     |---(4) 인증서 검증------------------>|
     |    (인증서가 진짜인지 확인)           |
     |                                    |
     |---(5) 대칭키 생성 & 교환---------->|
     |    (공개키로 암호화해서 전송)         |
     |                                    |
     |===(6) 암호화된 HTTP 요청==========>|
     |    암호화된 데이터 전송               |
     |                                    |
     |<==(7) 암호화된 HTTP 응답==========|
     |    암호화된 데이터 수신               |
```

### 데이터 암호화 흐름

```
사용자 입력 (브라우저):
username: john
password: secret123
         ↓ (평문)

JavaScript 처리:
fetch('/login', { body: '{"username":"john","password":"secret123"}' })
         ↓ (평문)

TLS 계층 (브라우저):
[암호화] → E8A3F9B2C4D7...
         ↓ (암호화)

인터넷 전송:
E8A3F9B2C4D7... (해커가 가로채도 읽을 수 없음)
         ↓ (암호화)

TLS 계층 (서버):
[복호화] → {"username":"john","password":"secret123"}
         ↓ (평문)

Spring Controller:
String password = request.getPassword(); // "secret123" (평문)
```

### TLS/SSL 핵심 개념

**SSL/TLS**: 데이터를 암호화하는 보안 프로토콜

- 데이터 암호화 (도청 방지)
- 서버 인증 (피싱 방지)
- 데이터 무결성 (변조 방지)
- **공개키 암호화**: 초기 대칭키 교환 시 사용 (느림)
- **대칭키 암호화**: 실제 데이터 전송 시 사용 (빠름)

**SSL vs TLS**

- **SSL** (Secure Sockets Layer): 구버전 (SSL 2.0, 3.0 - 취약점 있어 사용 중단)
- **TLS** (Transport Layer Security): SSL의 후속 (TLS 1.2, 1.3이 현재 표준)
- **용어**: "SSL 인증서"라고 부르지만 실제로는 TLS를 사용

---

## HTTP 상태 코드

### 주요 상태 코드 정리

| 카테고리 | 범위 | 의미 | 책임 |
|----------|------|------|------|
| **1xx** | 100-199 | Informational (정보) | - |
| **2xx** | 200-299 | Success (성공) | 서버 |
| **3xx** | 300-399 | Redirection (리다이렉션) | 클라이언트 |
| **4xx** | 400-499 | Client Error (클라이언트 오류) | 클라이언트 |
| **5xx** | 500-599 | Server Error (서버 오류) | 서버 |

### 2xx - Success (성공)

| 코드 | 이름 | 의미 | 사용 케이스 | HTTP 메서드 |
|------|------|------|-------------|-------------|
| **200** | **OK** | 요청 성공 | 조회, 수정 성공 | GET, PUT, PATCH |
| **201** | **Created** | 리소스 생성 성공 | 회원가입, 게시글 작성 | POST |
| **202** | Accepted | 요청 접수 (처리 중) | 비동기 작업 시작 | POST |
| **204** | **No Content** | 성공, 응답 본문 없음 | 삭제 성공, 업데이트 성공 | DELETE, PUT |

### 3xx - Redirection (리다이렉션)

| 코드 | 이름 | 의미 | 사용 케이스 | SEO 영향 |
|------|------|------|-------------|----------|
| **301** | **Moved Permanently** | 영구 이동 | URL 구조 변경, 도메인 이전 | O (SEO 점수 이전) |
| **302** | Found | 임시 이동 | 임시 점검 페이지 | X |
| 303 | See Other | POST 후 GET 리다이렉트 | PRG 패턴 | X |
| **304** | Not Modified | 캐시 사용 가능 | 브라우저 캐싱 | - |
| 307 | Temporary Redirect | 임시 이동 (메서드 유지) | POST 요청 유지하며 리다이렉트 | X |
| 308 | Permanent Redirect | 영구 이동 (메서드 유지) | POST 요청 유지하며 영구 이동 | O |

### 4xx - Client Error (클라이언트 오류)

| 코드 | 이름 | 의미 | 사용 케이스 | 해결 주체 |
|------|------|------|-------------|-----------|
| **400** | **Bad Request** | 잘못된 요청 | Validation 실패, 잘못된 JSON | 클라이언트 |
| **401** | **Unauthorized** | 인증 필요 | 로그인 안됨, 토큰 없음 | 클라이언트 |
| **403** | **Forbidden** | 권한 없음 | 관리자 페이지 접근 시도 | 클라이언트 |
| **404** | **Not Found** | 리소스 없음 | 존재하지 않는 URL, 삭제된 데이터 | 클라이언트 |
| 405 | Method Not Allowed | 지원하지 않는 메서드 | GET만 허용하는데 POST 요청 | 클라이언트 |
| **409** | Conflict | 리소스 충돌 | 중복된 이메일, 동시 수정 충돌 | 클라이언트 |
| **429** | Too Many Requests | 너무 많은 요청 | Rate Limiting 초과 | 클라이언트 |

### 5xx - Server Error (서버 오류)

| 코드 | 이름 | 의미 | 사용 케이스 | 해결 주체 |
|------|------|------|-------------|-----------|
| **500** | **Internal Server Error** | 서버 내부 오류 | 예상치 못한 예외, 버그 | 서버 |
| **502** | **Bad Gateway** | 게이트웨이 오류 | Proxy/Gateway에서 업스트림 서버 응답 실패 | 서버 |
| **503** | **Service Unavailable** | 서비스 이용 불가 | 서버 과부하, 점검 중 | 서버 |
| **504** | Gateway Timeout | 게이트웨이 타임아웃 | 업스트림 서버 응답 시간 초과 | 서버 |

### HTTP 메서드별 적절한 상태 코드

| 메서드 | 성공 시 | 실패 시 |
|--------|---------|---------|
| **GET** | 200 OK | 404 Not Found, 401, 403 |
| **POST** | 201 Created | 400 Bad Request, 409 Conflict |
| **PUT** | 200 OK, 204 No Content | 400, 404, 409 |
| **PATCH** | 200 OK, 204 No Content | 400, 404 |
| **DELETE** | 204 No Content, 200 OK | 404, 409 |

---

## 쿠키/세션 vs 토큰

### 비교표

| 항목 | 쿠키/세션 | 토큰(JWT) |
|------|-----------|-----------|
| **저장 위치** | 서버(세션), 클라이언트(쿠키) | 클라이언트(로컬스토리지/쿠키) |
| **확장성** | 어려움 (세션 공유 필요) | 쉬움 (Stateless) |
| **보안** | 상대적으로 안전 | XSS/탈취 위험 (httpOnly 쿠키 권장) |
| **서버 부하** | 높음 (세션 저장) | 낮음 (검증만) |
| **모바일 지원** | 제한적 | 좋음 |
| **만료 처리** | 서버에서 쉽게 제어 | Refresh Token 필요 |

### 사용 시나리오

- **세션**: 전통적인 웹 애플리케이션, 보안 중요, 서버 적음
- **JWT**: MSA, 모바일 앱, API 서버, Scale-out 필요

**하이브리드 방식**: JWT를 httpOnly 쿠키에 담아서 XSS 방어 + Stateless 장점 모두 활용

---

## CORS (Cross-Origin Resource Sharing)

### 개념

**브라우저가 다른 출처(Origin)의 리소스 요청을 차단하는 보안 정책**

**Origin = Protocol + Domain + Port**

```
https://example.com:3000
  ↓       ↓           ↓
프로토콜  도메인      포트
```

### CORS 에러 발생 예시

```javascript
// 프론트엔드: http://localhost:3000
fetch('http://localhost:8080/api/users')  // ❌ CORS 에러!
```

- 프론트: `http://localhost:3000` (Origin A)
- 백엔드: `http://localhost:8080` (Origin B)
- **포트가 달라서 Cross-Origin!**

### CORS 동작 원리

#### 1) Simple Request (단순 요청)

- GET, POST, HEAD 메서드
- Content-Type: `application/x-www-form-urlencoded`, `multipart/form-data`, `text/plain`

```
[브라우저] → GET /api/users
            Origin: http://localhost:3000

[서버] → 200 OK
         Access-Control-Allow-Origin: http://localhost:3000
```

#### 2) Preflight Request (사전 요청)

- PUT, DELETE 등 다른 메서드
- `application/json` Content-Type
- 커스텀 헤더 사용 시

```
[브라우저] → OPTIONS /api/users (사전 확인)
            Origin: http://localhost:3000
            Access-Control-Request-Method: DELETE

[서버] → 200 OK
         Access-Control-Allow-Origin: http://localhost:3000
         Access-Control-Allow-Methods: GET, POST, DELETE

[브라우저] → DELETE /api/users (실제 요청)
```

### Spring Boot 해결 방법

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                    "http://localhost:3000",
                    "https://myapp.com"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
```

---

## DNS와 CDN

### DNS (Domain Name System)

**사람이 읽기 쉬운 도메인 이름을 IP 주소로 변환하는 시스템** - 인터넷의 전화번호부

```
example.com → DNS → 93.184.216.34
```

#### DNS 동작 과정

```
1. 브라우저 캐시 확인
   ↓ (없으면)
2. OS 캐시 확인 (hosts 파일)
   ↓ (없으면)
3. 로컬 DNS 서버 (ISP)
   ↓ (없으면)
4. Root DNS 서버 (.com, .kr 등 관리)
   ↓
5. TLD DNS 서버 (.com 도메인 관리)
   ↓
6. Authoritative DNS 서버 (example.com의 실제 IP 보유)
   ↓
7. IP 주소 반환
```

### CDN (Content Delivery Network)

**전 세계에 분산된 서버 네트워크로 콘텐츠를 빠르게 제공하는 시스템**

#### CDN 동작 원리

```
[Origin 서버 - 서울]
        ↓ 콘텐츠 복제
[CDN Edge 서버들]
 - 서울
 - 도쿄
 - 싱가포르
 - 미국 서부
        ↓
[사용자 - 부산] → 가장 가까운 서울 서버에서 응답
[사용자 - 도쿄] → 도쿄 서버에서 응답
```

#### CDN 장점

1. **속도 향상**: 물리적으로 가까운 서버 사용
2. **서버 부하 감소**: Origin 서버 부담 줄임
3. **DDoS 방어**: 트래픽 분산
4. **가용성 향상**: 한 서버 다운되어도 다른 서버 사용

#### 주요 CDN 서비스

- AWS CloudFront
- Cloudflare
- Akamai
- Fastly
- Azure CDN

---

## REST API

### REST (Representational State Transfer)

**HTTP 프로토콜을 활용한 웹 아키텍처 스타일** (Roy Fielding, 2000년)

### REST 6가지 원칙

#### 1) Client-Server (클라이언트-서버 분리)
- 프론트엔드와 백엔드 독립적 개발

#### 2) Stateless (무상태)
- 각 요청은 독립적, 서버는 상태 저장 안 함

```java
// ❌ Stateful (세션 의존)
@GetMapping("/cart")
public Cart getCart(HttpSession session) {
    return (Cart) session.getAttribute("cart");
}

// ✅ Stateless (토큰으로 인증)
@GetMapping("/cart")
public Cart getCart(@RequestHeader("Authorization") String token) {
    Long userId = jwtProvider.getUserId(token);
    return cartService.getCart(userId);
}
```

#### 3) Cacheable (캐시 가능)
- HTTP 캐시 헤더 활용

```java
@GetMapping("/products/{id}")
public ResponseEntity<Product> getProduct(@PathVariable Long id) {
    Product product = productService.findById(id);

    return ResponseEntity.ok()
            .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
            .eTag(String.valueOf(product.hashCode()))
            .body(product);
}
```

#### 4) Uniform Interface (일관된 인터페이스)
- URI로 리소스 식별
- HTTP 메서드로 행위 표현
- 자기 서술적 메시지

#### 5) Layered System (계층 구조)
- 중간에 프록시, 게이트웨이 추가 가능

#### 6) Code on Demand (선택사항)
- 서버가 클라이언트에 실행 가능한 코드 전달 (JavaScript)

### RESTful API 설계

#### 리소스 중심 URI 설계

```java
@RestController
@RequestMapping("/api/v1")
public class ProductController {

    // ✅ 좋은 예: 리소스 명사 사용
    @GetMapping("/products")              // 전체 조회
    @GetMapping("/products/{id}")         // 단건 조회
    @PostMapping("/products")             // 생성
    @PutMapping("/products/{id}")         // 전체 수정
    @PatchMapping("/products/{id}")       // 부분 수정
    @DeleteMapping("/products/{id}")      // 삭제

    // ✅ 리소스 간 관계 표현
    @GetMapping("/products/{id}/reviews")          // 상품의 리뷰 목록
    @PostMapping("/products/{id}/reviews")         // 상품에 리뷰 작성
    @GetMapping("/users/{userId}/orders")          // 사용자의 주문 목록

    // ❌ 나쁜 예: 동사 사용
    @GetMapping("/getProducts")           // ❌
    @PostMapping("/createProduct")        // ❌
    @GetMapping("/products/delete/{id}")  // ❌
}
```

### RESTful이란?

**REST 원칙을 잘 지킨 API**를 RESTful하다고 표현

#### RESTful 체크리스트

- ✅ 리소스 기반 URI (명사 사용)
- ✅ HTTP 메서드 의미에 맞게 사용
- ✅ 적절한 HTTP 상태 코드 반환
- ✅ Stateless 설계
- ✅ 계층 구조 표현 (중첩 리소스)
- ✅ HATEOAS (링크 포함) - 선택사항

#### HATEOAS 예시

```json
{
  "id": 1,
  "name": "노트북",
  "price": 1000000,
  "_links": {
    "self": { "href": "/api/products/1" },
    "reviews": { "href": "/api/products/1/reviews" },
    "category": { "href": "/api/categories/10" }
  }
}
```

#### 실무 팁

- 완벽한 REST는 어려움 (HATEOAS 등)
- 실용적으로 REST 원칙 지키면서 개발
- API 문서화 필수 (Swagger/OpenAPI)
- 버전 관리 (`/api/v1`, `/api/v2`)

---

## 면접 질문 정리

### Q. HTTP가 뭔지 설명해 주세요.

HTTP는 HyperText Transfer Protocol의 약자로 서버-클라이언트 모델을 따르면서 request/response 구조로 웹 상에서 정보를 주고받을 수 있는 프로토콜입니다. TCP/IP 기반으로 작동하며, HTTP의 가장 큰 특징은 **Connectionless**와 **Stateless**입니다.

### Q. HTTP와 HTTPS의 차이점과 HTTPS가 필요한 이유는?

**차이점:**
- HTTP는 평문으로 데이터를 전송하지만, HTTPS는 SSL/TLS를 통해 암호화된 통신을 합니다.
- HTTP는 80번 포트, HTTPS는 443번 포트를 사용합니다.

**HTTPS가 필요한 이유:**
1. 데이터 암호화로 중요 정보 보호 (비밀번호, 카드 정보 등)
2. 서버 인증을 통한 피싱 방지
3. 데이터 무결성 보장
4. SEO 우대 및 사용자 신뢰도 향상

### Q. HTTP TLS/SSL에 대해서 설명해주세요

TLS/SSL은 전송 계층 보안 프로토콜로, HTTPS의 암호화를 담당합니다.
- **SSL**은 구버전으로 보안 취약점이 있어 사용 중단되었고
- **TLS**가 현재 표준입니다 (TLS 1.2, 1.3)

동작 방식:
1. 핸드셰이크 과정에서 **비대칭키 암호화**로 대칭키를 안전하게 교환
2. 실제 데이터 전송 시 **대칭키 암호화**로 빠르게 통신
3. 인증서를 통한 서버 신원 확인

### Q. HTTP 상태 코드 (200, 301, 400, 403, 500 등)에 대해서 설명해 주세요

- **200 OK**: 요청 성공
- **201 Created**: 리소스 생성 성공
- **301 Moved Permanently**: 영구 이동 (SEO 점수 이전)
- **400 Bad Request**: 잘못된 요청 (Validation 실패)
- **401 Unauthorized**: 인증 필요 (로그인 안 됨)
- **403 Forbidden**: 권한 없음
- **404 Not Found**: 리소스 없음
- **500 Internal Server Error**: 서버 내부 오류
- **502 Bad Gateway**: 게이트웨이/프록시 오류
- **503 Service Unavailable**: 서비스 이용 불가 (과부하, 점검)

### Q. HTTP request method 중 GET vs POST를 비교 설명해 주세요

| 구분 | GET | POST |
|------|-----|------|
| 목적 | 리소스 조회 | 리소스 생성 |
| 데이터 위치 | URL (쿼리 스트링) | Body |
| 캐싱 | 가능 | 불가능 |
| 브라우저 히스토리 | 남음 | 안 남음 |
| 길이 제한 | 있음 (URL 길이) | 없음 |
| 보안 | 낮음 (URL 노출) | 상대적으로 높음 |
| 멱등성 | O | X |

### Q. HTTP request method 중 PUT vs PATCH를 비교 설명해주세요

| 구분 | PUT | PATCH |
|------|-----|-------|
| 목적 | 전체 리소스 수정 | 부분 리소스 수정 |
| 멱등성 | O | △ (구현에 따라) |
| 데이터 | 전체 데이터 필요 | 변경할 필드만 |

**예시:**
```java
// PUT - 전체 수정
PUT /users/1
{ "name": "홍길동", "email": "hong@example.com", "age": 30 }

// PATCH - 부분 수정
PATCH /users/1
{ "age": 31 }
```

### Q. 쿠키(Cookie) & 세션(Session) vs 토큰(Token) 기반 인증

**쿠키/세션:**
- 서버에 세션 데이터 저장, 클라이언트는 세션 ID만 쿠키로 보유
- Stateful (서버가 상태 유지)
- 확장성 낮음 (세션 공유 필요)
- 보안 우수 (서버에서 관리)

**토큰(JWT):**
- 클라이언트가 토큰 자체를 보유
- Stateless (서버는 검증만)
- 확장성 높음 (Scale-out 용이)
- XSS/탈취 위험 (httpOnly 쿠키 권장)

**선택 기준:**
- 세션: 전통 웹, 보안 중요
- JWT: MSA, 모바일 앱, API 서버

### Q. CORS(Cross-Origin Resource Sharing) 개념 및 해결 방법

**개념:**
브라우저의 Same-Origin Policy로 인해 다른 출처의 리소스 접근이 차단되는 것을 허용하는 메커니즘

**Origin = 프로토콜 + 도메인 + 포트**

**해결 방법 (Spring Boot):**
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowCredentials(true);
    }
}
```

### Q. DNS(Domain Name System)와 CDN(Content Delivery Network)

**DNS:**
- 도메인 이름을 IP 주소로 변환하는 시스템
- 인터넷의 전화번호부 역할
- 계층적 구조: Root → TLD → Authoritative DNS

**CDN:**
- 전 세계에 분산된 서버로 콘텐츠를 빠르게 제공
- 사용자와 가까운 Edge 서버에서 응답
- 장점: 속도 향상, 서버 부하 감소, DDoS 방어

### Q. www.google.com을 주소창에 쳤을 때 화면이 나오기까지의 과정을 네트워크 관점으로 설명해 주세요

1. **DNS 조회**: 브라우저 → OS → ISP DNS → Root DNS → TLD DNS → Authoritative DNS → IP 주소 반환
2. **TCP 연결**: 3-way handshake (SYN → SYN+ACK → ACK)
3. **TLS 핸드셰이크** (HTTPS): Client Hello → Server Hello + 인증서 → 대칭키 교환
4. **HTTP 요청**: GET / HTTP/1.1 (암호화되어 전송)
5. **서버 처리**: 요청 처리 후 HTML 응답
6. **HTTP 응답**: 200 OK + HTML (암호화되어 전송)
7. **렌더링**: HTML 파싱 → CSS/JS 다운로드 → DOM 생성 → 렌더링 → 화면 표시

---
