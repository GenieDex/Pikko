package com.pikko.backend.repository;

import com.pikko.backend.model.Participacion;
import com.pikko.backend.model.Reto;
import com.pikko.backend.model.Usuario;
import com.pikko.backend.model.enums.EstadoParticipacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipacionRepository extends JpaRepository<Participacion, Long> {
    boolean existsByUsuarioAndReto(Usuario usuario, Reto reto);

    List<Participacion> findByUsuarioNombreUsuarioAndEstadoOrderByFechaCompletadoDesc(String nombreUsuario,
            EstadoParticipacion estado);
}