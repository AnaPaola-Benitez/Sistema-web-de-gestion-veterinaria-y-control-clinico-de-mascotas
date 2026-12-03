package arqui.registro_mascotas.BD;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import arqui.registro_mascotas.Modelo.Mascota;

/**
 * Repositorio JPA para la persistencia y consulta de mascotas registradas (RF-01 a RF-06 y RF-22).
 */
public interface RepositorioMascotas extends JpaRepository<Mascota, Integer> {

    /**
     * Busca mascotas cuyo nombre contenga el texto indicado, sin distinguir mayúsculas o minúsculas.
     *
     * @param nombre fragmento del nombre a buscar
     * @return lista de mascotas coincidentes
     */
    List<Mascota> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Recupera todas las mascotas pertenecientes a un propietario específico.
     *
     * @param id identificador del propietario
     * @return lista de mascotas asociadas al propietario
     */
    List<Mascota> findByPropietarioId(int id);
}
