package com.ejemplobasico.hugo.ejemplo_basico.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ejemplobasico.hugo.ejemplo_basico.dto.JwtResponse;
import com.ejemplobasico.hugo.ejemplo_basico.dto.LoginRequest;
import com.ejemplobasico.hugo.ejemplo_basico.dto.RegisterRequest;
import com.ejemplobasico.hugo.ejemplo_basico.model.Usuario;
import com.ejemplobasico.hugo.ejemplo_basico.repository.UsuarioRepository;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public JwtResponse register(RegisterRequest request) {
        Usuario user = new Usuario();
        user.setNombre(request.nombre);
        user.setEmail(request.email);
        user.setPassword(passwordEncoder.encode(request.password));
        String rolAsignado = request.getRol() != null ? request.getRol() : "USER";
        user.setRol(rolAsignado);  // Asignar rol por defecto
        usuarioRepository.save(user);

        String jwt = jwtService.generateToken(user);
        return new JwtResponse(jwt, user.getNombre(), "usuario");
    }

    public JwtResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email, request.password)
        );

        Usuario user = usuarioRepository.findByEmail(request.email).orElseThrow();
        String jwt = jwtService.generateToken(user);
        return new JwtResponse(jwt, user.getNombre(), user.getRol());
    }
}
