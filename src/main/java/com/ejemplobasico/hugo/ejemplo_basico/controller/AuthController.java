package com.ejemplobasico.hugo.ejemplo_basico.controller;

import com.ejemplobasico.hugo.ejemplo_basico.dto.LoginRequest;
import com.ejemplobasico.hugo.ejemplo_basico.dto.RegisterRequest;
import com.ejemplobasico.hugo.ejemplo_basico.dto.JwtResponse;
import com.ejemplobasico.hugo.ejemplo_basico.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<JwtResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/register/analyst")
    public ResponseEntity<JwtResponse> registerAnalyst(@RequestBody RegisterRequest request) {
        request.setRol("ANALYST");
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest request) {
        System.out.println("se inicio sesion");
        return ResponseEntity.ok(authService.login(request));
    }

}
