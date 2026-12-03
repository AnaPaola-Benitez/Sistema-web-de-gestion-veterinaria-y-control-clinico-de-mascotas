package arqui.registro_mascotas.Servicio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioVacunacion;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.RegistroVacunacion;

/**
 * Servicio de negocio para el control de vacunación y detección de refuerzos
 * pendientes de las mascotas (RF-18 a RF-20).
 */
@Service
public class ServicioVacunacion {

    private final RepositorioVacunacion repositorio;
    private final RepositorioMascotas repositorioMascotas;

    /**
     * Construye el servicio de vacunación con sus repositorios asociados.
     *
     * @param repositorio         repositorio de registros de vacunación
     * @param repositorioMascotas repositorio de mascotas registradas
     */
    public ServicioVacunacion(RepositorioVacunacion repositorio,
                              RepositorioMascotas repositorioMascotas) {
        this.repositorio = repositorio;
        this.repositorioMascotas = repositorioMascotas;
    }

    /**
     * Registra la aplicación de una vacuna a una mascota existente tras validar
     * dosis y coherencia cronológica entre fechas.
     *
     * @param r registro de vacunación a persistir
     * @return registro de vacunación almacenado
     * @throws IllegalArgumentException si los datos son inválidos o la mascota no existe
     */
    @Transactional
    public RegistroVacunacion registrar(RegistroVacunacion r) {
        validar(r);
        Mascota mascota = repositorioMascotas.findById(r.getMascota().getId())
                .orElseThrow(() -> new IllegalArgumentException("La mascota asociada no existe."));
        r.setMascota(mascota);
        return repositorio.save(r);
    }

    /**
     * Consulta la cartilla de vacunación de una mascota ordenada por fecha de aplicación descendente.
     *
     * @param mascotaId identificador de la mascota
     * @return lista de vacunas aplicadas a la mascota
     * @throws IllegalArgumentException si el identificador de la mascota no existe
     */
    @Transactional(readOnly = true)
    public List<RegistroVacunacion> consultar(int mascotaId) {
        if (!repositorioMascotas.existsById(mascotaId)) {
            throw new IllegalArgumentException("Id de mascota inexistente");
        }
        return repositorio.findByMascotaIdOrderByFechaAplicacionDesc(mascotaId);
    }

    /**
     * Obtiene los registros de vacunación con fecha de refuerzo vencida o exigible
     * hasta la fecha de referencia indicada.
     *
     * @param f fecha de corte; si es {@code null} se utiliza {@link LocalDate#now()}
     * @return lista de registros con refuerzo pendiente
     */
    @Transactional(readOnly = true)
    public List<RegistroVacunacion> pendientes(LocalDate f) {
        LocalDate fechaConsulta = (f != null) ? f : LocalDate.now();
        return repositorio.findByFechaRefuerzoLessThanEqual(fechaConsulta);
    }

    /**
     * Valida los datos obligatorios de un registro de vacunación y verifica que la fecha
     * de refuerzo no sea anterior a la fecha de aplicación.
     *
     * @param r registro de vacunación a validar
     * @throws IllegalArgumentException si algún campo es inválido o incoherente
     */
    public void validar(RegistroVacunacion r) {
        if (r == null) {
            throw new IllegalArgumentException("Los datos de vacunación son obligatorios.");
        }
        if (r.getMascota() == null || r.getMascota().getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una mascota válida.");
        }
        if (r.getVacuna() == null || r.getVacuna().isBlank()) {
            throw new IllegalArgumentException("El nombre de la vacuna es obligatorio.");
        }
        if (r.getNumeroDosis() <= 0) {
            throw new IllegalArgumentException("El número de dosis debe ser mayor a cero.");
        }
        if (r.getFechaAplicacion() == null) {
            throw new IllegalArgumentException("La fecha de aplicación es obligatoria.");
        }
        if (r.getFechaRefuerzo() != null && r.getFechaRefuerzo().isBefore(r.getFechaAplicacion())) {
            throw new IllegalArgumentException("La fecha de refuerzo no puede ser anterior a la fecha de aplicación.");
        }
    }
}
