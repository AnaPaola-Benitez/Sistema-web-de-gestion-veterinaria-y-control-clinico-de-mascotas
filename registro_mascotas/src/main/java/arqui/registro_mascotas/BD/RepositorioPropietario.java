package arqui.registro_mascotas.BD;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import arqui.registro_mascotas.Modelo.Propietario;

/**
 * Repositorio JPA para la gestión y consulta de propietarios registrados (RF-07 a RF-10 y RF-22).
 */
public interface RepositorioPropietario extends JpaRepository<Propietario, Integer> {

    /**
     * Busca propietarios cuyo nombre contenga el texto indicado, ignorando mayúsculas y minúsculas.
     *
     * @param nombre fragmento del nombre a buscar
     * @return lista de propietarios coincidentes
     */
    List<Propietario> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Obtiene únicamente los propietarios que permanecen activos en el sistema.
     *
     * @return lista de propietarios con estado activo
     */
    List<Propietario> findByActivoTrue();
}
