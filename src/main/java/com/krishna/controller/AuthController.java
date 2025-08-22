package com.krishna.controller;

import com.krishna.config.jwt.JwtService;
import com.krishna.dto.SignupRequest;
import com.krishna.entity.User;
import com.krishna.repository.UserRepository;
import com.krishna.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;



    // ✅ Signup endpoint
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already exists!");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }


    @PostMapping("/refresh")
    public Map<String, String> refresh(@CookieValue(value = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null) {
            throw new RuntimeException("No refresh token provided");
        }

        String username = jwtService.extractUsername(refreshToken);

        // Validate refresh token type
        if (!"REFRESH".equals(jwtService.extractTokenType(refreshToken))) {
            throw new RuntimeException("Invalid token type!");
        }

        // Load user details from DB
        UserDetails user = userDetailsService.loadUserByUsername(username);

        // Validate refresh token
        if (!jwtService.isTokenValid(refreshToken, user, "REFRESH")) {
            throw new RuntimeException("Invalid refresh token");
        }

        // Generate new access token
        String newAccessToken = jwtService.generateAccessToken(user);

        return Map.of("accessToken", newAccessToken);
    }




//    @PostMapping("/refresh")
//    public Map<String, String> refresh(@RequestBody Map<String, String> request) {
//        String refreshToken = request.get("refreshToken");
//        String username = jwtService.extractUsername(refreshToken);
//
//        // Validate refresh token type
//        if (!"REFRESH".equals(jwtService.extractTokenType(refreshToken))) {
//            throw new RuntimeException("Invalid token type!");
//        }
//
//        // Load user details from DB
//        UserDetails user = userDetailsService.loadUserByUsername(username);
//
//        // Validate refresh token
//        if (!jwtService.isTokenValid(refreshToken, user, "REFRESH")) {
//            throw new RuntimeException("Invalid refresh token");
//        }
//
//        // Generate new access token
//        String newAccessToken = jwtService.generateAccessToken(user);
//
//        return Map.of("accessToken", newAccessToken);
//    }




//    @PostMapping("/refresh")
//    public Map<String, String> refresh(@RequestBody Map<String, String> request) {
//        String refreshToken = request.get("refreshToken");
//        String username = jwtService.extractUsername(refreshToken);
//
//        // Validate refresh token ONLY
//        if (!jwtService.extractTokenType(refreshToken).equals("REFRESH")) {
//            throw new RuntimeException("Invalid token type!");
//        }
//
//        UserDetails user = (UserDetails) authenticationManager
//                .authenticate(new UsernamePasswordAuthenticationToken(username, null))
//                .getPrincipal();
//
//        if (!jwtService.isTokenValid(refreshToken, user, "REFRESH")) {
//            throw new RuntimeException("Invalid refresh token");
//        }
//
//        String newAccessToken = jwtService.generateAccessToken(user);
//
//        return Map.of("accessToken", newAccessToken);
//    }


//    @PostMapping("/login")
//    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.get("email"),
//                        request.get("password")
//                )
//        );
//
//        UserDetails user = (UserDetails) authentication.getPrincipal();
//
//        String accessToken = jwtService.generateAccessToken(user);
//        String refreshToken = jwtService.generateRefreshToken(user);
//
//        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
//                .httpOnly(true)
//                .secure(false) // false for local testing
//                .path("/")     // root path for testing
//                .maxAge(7 * 24 * 60 * 60)
//                .sameSite("Strict")
//                .build();
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.add(HttpHeaders.SET_COOKIE, refreshCookie.toString());
//
//        return ResponseEntity.ok()
//                .headers(headers)
//                .body(Map.of("accessToken", accessToken));
//    }



    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.get("email"),
                        request.get("password")
                )
        );

        UserDetails user = (UserDetails) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        // put refresh token in HttpOnly cookie
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(false) // only on HTTPS in prod
                .path("/api/auth/refresh")
                .maxAge(7 * 24 * 60 * 60) // 7 days
                .sameSite("Strict")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(Map.of("accessToken", accessToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie deleteCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .path("/api/auth/refresh")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .build();
    }







//    @PostMapping("/login")
//    public Map<String, String> login(@RequestBody Map<String, String> request) {
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                        request.get("email"),
//                        request.get("password")
//                )
//        );
//
//        UserDetails user = (UserDetails) authentication.getPrincipal();
//
//        String accessToken = jwtService.generateAccessToken(user);
//        String refreshToken = jwtService.generateRefreshToken(user);
//
//        return Map.of(
//                "accessToken", accessToken,
//                "refreshToken", refreshToken
//        );
//    }
//
//
//







}








//package com.krishna.controller;
//
//import com.krishna.config.jwt.JwtService;
//
//import com.krishna.dto.*;
//import com.krishna.entity.User;
//import com.krishna.repository.UserRepository;
//import com.krishna.service.CustomUserDetailsService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.*;
//import org.springframework.security.authentication.*;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/auth")
//@RequiredArgsConstructor
//public class AuthController {
//
//    private final AuthenticationManager authenticationManager;
//    private final CustomUserDetailsService userDetailsService;
//    private final JwtService jwtService;
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    // ✅ Signup endpoint
//    @PostMapping("/signup")
//    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
//        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email already exists!");
//        }
//
//        User user = User.builder()
//                .name(request.getName())
//                .email(request.getEmail())
//                .password(passwordEncoder.encode(request.getPassword()))
//                .build();
//
//        userRepository.save(user);
//
//        return ResponseEntity.ok("User registered successfully!");
//    }
//
//    // ✅ Login endpoint
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//        );
//
//        UserDetails user = userDetailsService.loadUserByUsername(request.getEmail());
//
//        String accessToken = jwtService.generateAccessToken(user);
//        String refreshToken = jwtService.generateRefreshToken(user);
//
//        return ResponseEntity.ok(new TokenResponse(accessToken, refreshToken));
//    }
//
//    // ✅ Refresh token endpoint
//    @PostMapping("/refresh")
//    public ResponseEntity<?> refresh(@RequestBody RefreshRequest refreshRequest) {
//        String refreshToken = refreshRequest.getRefreshToken();
//
//        try {
//            String username = jwtService.extractUsername(refreshToken);
//            UserDetails user = userDetailsService.loadUserByUsername(username);
//
//            if (jwtService.isTokenValid(refreshToken, user)) {
//                String newAccessToken = jwtService.generateAccessToken(user);
//                return ResponseEntity.ok(new TokenResponse(newAccessToken, refreshToken));
//            }
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
//        }
//
//        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
//    }
//}
//
