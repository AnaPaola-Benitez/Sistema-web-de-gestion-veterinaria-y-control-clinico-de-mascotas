package arqui.registro_mascotas.BD;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;

/** Acceso y consultas de disponibilidad para citas veterinarias. */
public interface RepositorioCita extends JpaRepository<Cita, Integer> {
    boolean existsByFechaAndHoraAndEstadoNot(LocalDate fecha, LocalTime hora, EstadoCita estado);
    boolean existsByFechaAndHoraAndEstadoNotAndIdNot(LocalDate fecha, LocalTime hora, EstadoCita estado, Integer id);
    List<Cita> findByFechaGreaterThanEqualAndEstadoNotOrderByFechaAscHoraAsc(LocalDate fecha, EstadoCita estado);
    List<Cita> findByEstadoOrderByFechaAscHoraAsc(EstadoCita estado);
    List<Cita> findAllByOrderByFechaAscHoraAsc();
    boolean existsByMascotaId(Integer id);
}
