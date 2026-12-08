package com.pikko.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pikko.backend.dto.ParticipacionDTO;
import com.pikko.backend.service.ParticipacionService;

@RestController 
public class ParticipacionController {
    private final ParticipacionService participacionService;

    public ParticipacionController(ParticipacionService participacionService){
        this.participacionService = participacionService;
    }

    @PostMapping("/api/retos/{id}/completar")
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipacionDTO completar(@PathVariable Long id, Authentication authentication) {
        return participacionService.completarReto(id, authentication.getName());
    }

    @GetMapping("/api/participaciones/mias")
    public List<ParticipacionDTO> misRetos(Authentication authentication) {
        return participacionService.misRetosCompletados(authentication.getName());
    }
}
