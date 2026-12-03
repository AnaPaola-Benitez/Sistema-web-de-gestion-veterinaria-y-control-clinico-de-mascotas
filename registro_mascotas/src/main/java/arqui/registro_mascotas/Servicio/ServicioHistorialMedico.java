package arqui.registro_mascotas.Servicio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arqui.registro_mascotas.BD.RepositorioHistorialMedico;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.AtencionClinica;
import arqui.registro_mascotas.Modelo.Mascota;

/**
 * Servicio de negocio para el registro y consulta cronológica del historial médico
 * de las mascotas (RF-16 y RF-17).
 */
@Service
public class ServicioHistorialMedico {

    private final RepositorioHistorialMedico repositorio;
    private final RepositorioMascotas repositorioMascotas;

    /**
     * Construye el servicio de historial médico con sus repositorios asociados.
     *
     * @param repositorio         repositorio de atenciones clínicas
     * @param repositorioMascotas repositorio de mascotas registradas
     */
    public ServicioHistorialMedico(RepositorioHistorialMedico repositorio,
                                   RepositorioMascotas repositorioMascotas) {
        this.repositorio = repositorio;
        this.repositorioMascotas = repositorioMascotas;
    }

    /**
     * Registra una nueva atención clínica asociada a una mascota existente.
     * Si no se especifica fecha, asigna automáticamente la fecha actual del sistema.
     *
     * @param a datos de la atención clínica a guardar
     * @return atención clínica registrada en base de datos
     * @throws IllegalArgumentException si los datos son inválidos o la mascota no existe
     */
    @Transactional
    public AtencionClinica registrar(AtencionClinica a) {
        validar(a);
        Mascota mascota = repositorioMascotas.findById(a.getMascota().getId())
                .orElseThrow(() -> new IllegalArgumentException("La mascota asociada no existe."));
        a.setMascota(mascota);
        if (a.getFecha() == null) {
            a.setFecha(LocalDate.now());
        }
        return repositorio.save(a);
    }

    /**
     * Consulta el historial de atenciones clínicas de una mascota ordenado
     * de la consulta más reciente a la más antigua.
     *
     * @param mascotaId identificador de la mascota
     * @return lista cronológica descendente de atenciones clínicas
     * @throws IllegalArgumentException si el identificador de la mascota no existe
     */
    @Transactional(readOnly = true)
    public List<AtencionClinica> consultar(int mascotaId) {
        if (!repositorioMascotas.existsById(mascotaId)) {
            throw new IllegalArgumentException("Id de mascota inexistente");
        }
        return repositorio.findByMascotaIdOrderByFechaDesc(mascotaId);
    }

    /**
     * Valida los campos obligatorios de una atención clínica (mascota, diagnóstico y tratamiento).
     *
     * @param a atención clínica a validar
     * @throws IllegalArgumentException si falta algún campo obligatorio o es inválido
     */
    public void validar(AtencionClinica a) {
        if (a == null) {
            throw new IllegalArgumentException("Los datos de la atención clínica son obligatorios.");
        }
        if (a.getMascota() == null || a.getMascota().getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una mascota válida.");
        }
        if (a.getDiagnostico() == null || a.getDiagnostico().isBlank()) {
            throw new IllegalArgumentException("El diagnóstico es obligatorio.");
        }
        if (a.getTratamiento() == null || a.getTratamiento().isBlank()) {
            throw new IllegalArgumentException("El tratamiento es obligatorio.");
        }
    }
}
