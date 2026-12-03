package arqui.registro_mascotas.BD;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;

/**
 * Repositorio JPA para el acceso a datos y consultas de disponibilidad
 * de citas veterinarias (RF-11 a RF-15).
 */
public interface RepositorioCita extends JpaRepository<Cita, Integer> {

    /**
     * Verifica si existe una cita activa en una fecha y hora determinadas,
     * excluyendo aquellas que tengan un estado específico (por ejemplo, {@code CANCELADA}).
     *
     * @param fecha  fecha de la cita a comprobar
     * @param hora   hora de la cita a comprobar
     * @param estado estado que se excluye de la verificación de empalme
     * @return {@code true} si ya existe una cita ocupando ese horario; {@code false} en caso contrario
     */
    boolean existsByFechaAndHoraAndEstadoNot(LocalDate fecha, LocalTime hora, EstadoCita estado);

    /**
     * Verifica si existe una cita activa en una fecha y hora determinadas,
     * excluyendo un estado y el identificador de la propia cita en edición.
     *
     * @param fecha  fecha de la cita a comprobar
     * @param hora   hora de la cita a comprobar
     * @param estado estado que se excluye de la verificación de empalme
     * @param id     identificador de la cita que se omite en la búsqueda
     * @return {@code true} si existe otra cita ocupando ese horario; {@code false} en caso contrario
     */
    boolean existsByFechaAndHoraAndEstadoNotAndIdNot(LocalDate fecha, LocalTime hora, EstadoCita estado, Integer id);

    /**
     * Obtiene las citas con fecha igual o posterior a la indicada y con un estado dado,
     * ordenadas ascendentemente por fecha y hora.
     *
     * @param fecha  fecha mínima de consulta
     * @param estado estado de las citas a recuperar
     * @return lista ordenada de citas que cumplen con el criterio
     */
    List<Cita> findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(LocalDate fecha, EstadoCita estado);

    /**
     * Obtiene todas las citas que tienen un estado específico, ordenadas por fecha y hora.
     *
     * @param estado estado por el cual filtrar las citas
     * @return lista ordenada de citas con el estado indicado
     */
    List<Cita> findByEstadoOrderByFechaAscHoraAsc(EstadoCita estado);

    /**
     * Recupera todas las citas registradas ordenadas cronológicamente por fecha y hora.
     *
     * @return lista completa de citas ordenadas ascendentemente
     */
    List<Cita> findAllByOrderByFechaAscHoraAsc();

    /**
     * Comprueba si existen citas asociadas a una mascota específica.
     *
     * @param id identificador de la mascota
     * @return {@code true} si la mascota tiene al menos una cita registrada
     */
    boolean existsByMascotaId(Integer id);
}
