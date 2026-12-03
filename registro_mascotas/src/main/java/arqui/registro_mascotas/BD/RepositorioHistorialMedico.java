package arqui.registro_mascotas.BD;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import arqui.registro_mascotas.Modelo.AtencionClinica;

/**
 * Repositorio JPA para el acceso a las atenciones clínicas que conforman
 * el historial médico de las mascotas (RF-16 y RF-17).
 */
public interface RepositorioHistorialMedico extends JpaRepository<AtencionClinica, Integer> {

    /**
     * Consulta las atenciones clínicas de una mascota ordenadas de la más reciente a la más antigua.
     *
     * @param id identificador de la mascota
     * @return lista cronológica descendente de atenciones clínicas
     */
    List<AtencionClinica> findByMascotaIdOrderByFechaDesc(Integer id);

    /**
     * Verifica si una mascota cuenta con registros en su historial médico.
     *
     * @param id identificador de la mascota
     * @return {@code true} si existe al menos una atención clínica vinculada
     */
    boolean existsByMascotaId(Integer id);
}
