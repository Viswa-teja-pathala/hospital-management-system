package com.sprint_project.HospitalManagementSystem.controller;


import com.sprint_project.HospitalManagementSystem.dto.LoginRequestDto;
import com.sprint_project.HospitalManagementSystem.dto.LoginResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.SignupRequestDto;
import com.sprint_project.HospitalManagementSystem.dto.SignupResponseDto;
import com.sprint_project.HospitalManagementSystem.security.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<SignupResponseDto> signup(@RequestBody SignupRequestDto signupRequestDto) {
        return ResponseEntity.ok(authService.signup(signupRequestDto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }
}
