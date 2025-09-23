package com.example.auth_service.rest;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.auth_service.dto.response.auth.AuthDto;
import com.example.auth_service.entity.AuthEntity;
import com.example.auth_service.security.CustomUserDetails;
import com.example.auth_service.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    @Value("${keycloak.url}")
    private String keycloakUrl;
    @Value("${keycloak.realm}")
    private String realm;
    @Value("${keycloak.client-id}")
    private String clientId;
    @Value("${keycloak.client-secret}")
    private String clientSecret;
    private final AuthService authService;
    private final RestTemplate restTemplate;
    private final RedisTemplate<String, String> redisTemplate;

//    @PostMapping("/register")
//    public AuthEntity registerUser(@RequestBody SaveAuthRequestDto requestDto) {
//        return authService.saveUser(requestDto);
//    }
//
//    @GetMapping("/login")
//    public String login(@RequestParam String email, @RequestParam String password) {
//        return authService.login(email, password);
//    }

    @GetMapping("/is-authenticated")
    public ResponseEntity<CustomUserDetails> isAuthenticated(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(currentUser);
    }

    @GetMapping("/get-by-id-in")
    public ResponseEntity<List<AuthEntity>> getByIdIn(@RequestParam List<Long> ids) {
        return ResponseEntity.ok(authService.getByIdIn(ids));
    }

    @GetMapping("/find-by-id")
    public ResponseEntity<AuthDto> findById(@RequestParam Long id) {
        return ResponseEntity.ok(authService.findById(id));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body,
                                   HttpServletResponse response) {
        String username = body.get("username");
        String password = body.get("password");

        // Gọi Keycloak lấy token
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("username", username);
        form.add("password", password);

        ResponseEntity<Map> tokenRes = restTemplate.postForEntity(
                keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                new HttpEntity<>(form, headers), Map.class);

        if (!tokenRes.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Login failed");
        }

        Map<String, Object> tokens = tokenRes.getBody();
        String accessToken = (String) tokens.get("access_token");
        String refreshToken = (String) tokens.get("refresh_token");

        String sessionId = UUID.randomUUID().toString();
        redisTemplate.opsForHash().put("session:" + sessionId, "access_token", accessToken);
        redisTemplate.opsForHash().put("session:" + sessionId, "refresh_token", refreshToken);
        Cookie cookie = new Cookie("SESSION_ID", sessionId);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setDomain("localhost");
        cookie.setAttribute("SameSite", "None");
        response.addCookie(cookie);

        return ResponseEntity.ok(Map.of("message", "Login success"));
    }

    /**
     * ME - check user info
     **/
    @GetMapping("/me")
    public ResponseEntity<?> me(@CookieValue(value = "SESSION_ID", required = false) String sessionId) {
        if (sessionId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No session");

        String accessToken = (String) redisTemplate.opsForHash().get("session:" + sessionId, "access_token");
        if (accessToken == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Session expired");

        DecodedJWT jwt = JWT.decode(accessToken);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("username", jwt.getClaim("preferred_username").asString());
        userInfo.put("email", jwt.getClaim("email").asString());

        return ResponseEntity.ok(userInfo);
    }

    /**
     * LOGOUT
     **/
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(value = "SESSION_ID", required = false) String sessionId,
                                    HttpServletResponse response) {
        if (sessionId != null) {
            redisTemplate.delete("session:" + sessionId);
            Cookie cookie = new Cookie("SESSION_ID", null);
            cookie.setMaxAge(0);
            cookie.setPath("/");
            response.addCookie(cookie);
        }
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    /**
     * REFRESH token nếu cần
     **/
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue("SESSION_ID") String sessionId) {
        String refreshToken = (String) redisTemplate.opsForHash().get("session:" + sessionId, "refresh_token");
        if (refreshToken == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("refresh_token", refreshToken);

        ResponseEntity<Map> tokenRes = restTemplate.postForEntity(
                keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                new HttpEntity<>(form, headers), Map.class);

        if (!tokenRes.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> tokens = tokenRes.getBody();
        String newAccessToken = (String) tokens.get("access_token");
        String newRefreshToken = (String) tokens.get("refresh_token");

        redisTemplate.opsForHash().put("session:" + sessionId, "access_token", newAccessToken);
        redisTemplate.opsForHash().put("session:" + sessionId, "refresh_token", newRefreshToken);

        return ResponseEntity.ok(Map.of("message", "refreshed"));
    }

    @PostMapping("/register")
    public void createUser(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");
        String tokenUrl = keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        // Lấy admin token
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("grant_type", "client_credentials");

        ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(tokenUrl, form, Map.class);
        String accessToken = (String) tokenResponse.getBody().get("access_token");

        // Gọi API tạo user
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> user = new HashMap<>();
        user.put("username", username);
        user.put("email", email);
        user.put("enabled", true);
        user.put("credentials", List.of(Map.of(
                "type", "password",
                "value", password,
                "temporary", false
        )));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(user, headers);
        restTemplate.postForEntity(
                keycloakUrl + "/admin/realms/" + realm + "/users",
                entity,
                String.class
        );
    }
}