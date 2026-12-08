package com.pikko.backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pikko.backend.dto.UsuarioDTO;
import com.pikko.backend.service.UsuarioService;

@RestController 
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService){
        this.usuarioService = usuarioService;
    }

    @GetMapping("/yo")
    public UsuarioDTO autenticarUsuario(Authentication authentication){
        return usuarioService.obtenerPorNombreUsuario(authentication.getName());
    }
}
