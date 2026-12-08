package com.pikko.backend.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.pikko.backend.dto.ParticipacionDTO;
import com.pikko.backend.model.Participacion;
import com.pikko.backend.model.Reto;
import com.pikko.backend.model.Usuario;
import com.pikko.backend.model.enums.EstadoModeracion;
import com.pikko.backend.model.enums.EstadoParticipacion;
import com.pikko.backend.model.enums.TipoPrueba;
import com.pikko.backend.repository.ParticipacionRepository;
import com.pikko.backend.repository.RetoRepository;
import com.pikko.backend.repository.UsuarioRepository;

@Service
@Transactional
public class ParticipacionService {
    private static final int PUNTOS_AUTODECLARADO = 2;
    private final ParticipacionRepository participacionRepository;
    private final RetoRepository retoRepository;
    private final UsuarioRepository usuarioRepository;
    
    public ParticipacionService(ParticipacionRepository participacionRepository, RetoRepository retoRepository, UsuarioRepository usuarioRepository) {
        this.participacionRepository = participacionRepository;
        this.retoRepository = retoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ParticipacionDTO completarReto(Long retoId, String nombreUsuario) {
        Reto reto = retoRepository.findByIdAndEstadoModeracion(retoId, EstadoModeracion.APROBADO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reto no encontrado"));

        if (reto.getTipoPrueba() != TipoPrueba.AUTODECLARADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este reto se completa con una foto");
        }
        LocalDate hoy = LocalDate.now();
        if (hoy.isBefore(reto.getFechaInicio()) || hoy.isAfter(reto.getFechaFin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este reto no está activo");
        }
        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (participacionRepository.existsByUsuarioAndReto(usuario, reto)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya has completado este reto");
        }
        Participacion participacion = new Participacion(usuario, reto);
        LocalDateTime ahora = LocalDateTime.now();

        participacion.setEstado(EstadoParticipacion.COMPLETADO);
        participacion.setMetodoPrueba(TipoPrueba.AUTODECLARADO);
        participacion.setPuntosObtenidos(PUNTOS_AUTODECLARADO);
        participacion.setFechaEnvio(ahora);
        participacion.setFechaCompletado(ahora);

        participacionRepository.save(participacion);
        return ParticipacionDTO.desde(participacion);
    }

    @Transactional(readOnly = true)
    public List<ParticipacionDTO> misRetosCompletados(String nombreUsuario) {
        return participacionRepository
                .findByUsuarioNombreUsuarioAndEstadoOrderByFechaCompletadoDesc(nombreUsuario, EstadoParticipacion.COMPLETADO)
                .stream().map(ParticipacionDTO::desde).toList();
    }
}