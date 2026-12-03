package arqui.registro_mascotas.BD;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import arqui.registro_mascotas.Modelo.RegistroVacunacion;

/**
 * Repositorio JPA para el control de registros de vacunación y consulta
 * de refuerzos pendientes (RF-18 a RF-20).
 */
public interface RepositorioVacunacion extends JpaRepository<RegistroVacunacion, Integer> {

    /**
     * Consulta los registros de vacunación de una mascota ordenados por fecha de aplicación descendente.
     *
     * @param id identificador de la mascota
     * @return lista de vacunas aplicadas a la mascota
     */
    List<RegistroVacunacion> findByMascotaIdOrderByFechaAplicacionDesc(Integer id);

    /**
     * Obtiene los registros de vacunación cuya fecha de refuerzo es anterior o igual a la fecha indicada.
     *
     * @param fecha fecha límite de corte para detectar refuerzos vencidos o próximos
     * @return lista de registros con refuerzo pendiente
     */
    List<RegistroVacunacion> findByFechaRefuerzoLessThanEqual(LocalDate fecha);

    /**
     * Verifica si una mascota tiene registros de vacunación asociados.
     *
     * @param id identificador de la mascota
     * @return {@code true} si existe al menos un registro de vacunación para la mascota
     */
    boolean existsByMascotaId(Integer id);
}
