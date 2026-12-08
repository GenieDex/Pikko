package com.pikko.backend.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pikko.backend.dto.AuthResponse;
import com.pikko.backend.dto.LoginRequest;
import com.pikko.backend.dto.RegistroRequest;
import com.pikko.backend.dto.UsuarioDTO;
import com.pikko.backend.model.Usuario;
import com.pikko.backend.repository.UsuarioRepository;

@Service
@Transactional
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UsuarioDTO registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese email está en uso");
        } else if (usuarioRepository.existsByNombreUsuario(request.nombreUsuario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre de usuario está en uso");
        } else {
            Usuario usuario = new Usuario(request.nombreUsuario(), request.email(),
                    passwordEncoder.encode(request.password()));
            usuario.setNombre(request.nombre());
            usuario.setApellidos(request.apellidos());
            usuarioRepository.save(usuario);
            return UsuarioDTO.desde(usuario);
        }
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(request.nombreUsuario())
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña erróneos"));
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña erróneos");
        }
        return new AuthResponse(jwtService.generarToken(usuario));
    }
}
