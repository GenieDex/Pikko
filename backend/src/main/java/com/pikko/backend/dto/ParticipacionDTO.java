package com.pikko.backend.dto;

import java.time.LocalDateTime;
import com.pikko.backend.model.Participacion;
import com.pikko.backend.model.enums.Categoria;
import com.pikko.backend.model.enums.EstadoParticipacion;

public record ParticipacionDTO(
        Long id,
        Long retoId,
        String tituloReto,
        Categoria categoria,
        EstadoParticipacion estado,
        int puntosObtenidos,
        LocalDateTime fechaCompletado) {

    public static ParticipacionDTO desde(Participacion p) {
        return new ParticipacionDTO(
                p.getId(),
                p.getReto().getId(),
                p.getReto().getTitulo(),
                p.getReto().getCategoria(),
                p.getEstado(),
                p.getPuntosObtenidos(),
                p.getFechaCompletado());
    }

}
