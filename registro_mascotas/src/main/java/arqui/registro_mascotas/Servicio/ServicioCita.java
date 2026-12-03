package arqui.registro_mascotas.Servicio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;

/**
 * Servicio de negocio para la programación, modificación, cancelación
 * y control de disponibilidad horaria de citas veterinarias (RF-11 a RF-15).
 */
@Service
public class ServicioCita {

    private final RepositorioCita repositorio;
    private final RepositorioMascotas repositorioMascotas;

    /**
     * Construye el servicio de citas con sus dependencias de persistencia.
     *
     * @param repositorio         repositorio de citas veterinarias
     * @param repositorioMascotas repositorio de mascotas registradas
     */
    public ServicioCita(RepositorioCita repositorio,
                        RepositorioMascotas repositorioMascotas) {
        this.repositorio = repositorio;
        this.repositorioMascotas = repositorioMascotas;
    }

    /**
     * Programa una nueva cita veterinaria tras validar los datos obligatorios,
     * la existencia de la mascota y la disponibilidad del horario solicitado.
     *
     * @param c datos de la cita a programar
     * @return cita persistida con estado inicial {@link EstadoCita#PROGRAMADA}
     * @throws IllegalArgumentException si los datos son inválidos o la mascota no existe
     * @throws IllegalStateException    si ya existe otra cita activa en la misma fecha y hora
     */
    @Transactional
    public Cita programar(Cita c) {
        validar(c);
        Mascota mascota = repositorioMascotas.findById(c.getMascota().getId())
                .orElseThrow(() -> new IllegalArgumentException("La mascota seleccionada no existe."));
        if (!disponible(c.getFecha(), c.getHora(), null)) {
            throw new IllegalStateException("Ya existe una cita programada en esa fecha y hora.");
        }
        c.setMascota(mascota);
        c.setEstado(EstadoCita.PROGRAMADA);
        return guardarConHorarioUnico(c, "Ya existe una cita programada en esa fecha y hora.");
    }

    /**
     * Lista todas las citas registradas ordenadas cronológicamente por fecha y hora.
     *
     * @return lista completa de citas
     */
    @Transactional(readOnly = true)
    public List<Cita> listar() {
        return repositorio.findAllByOrderByFechaAscHoraAsc();
    }

    /**
     * Busca una cita existente por su identificador único.
     *
     * @param id identificador de la cita
     * @return cita encontrada
     * @throws IllegalArgumentException si el identificador no corresponde a ninguna cita
     */
    @Transactional(readOnly = true)
    public Cita buscar(int id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Id de cita inexistente"));
    }

    /**
     * Modifica los datos de una cita que aún se encuentre en estado {@link EstadoCita#PROGRAMADA},
     * comprobando que el nuevo horario no entre en conflicto con otras citas activas.
     *
     * @param id identificador de la cita a modificar
     * @param c  nuevos datos de mascota, fecha, hora, motivo y estado
     * @return cita actualizada en base de datos
     * @throws IllegalArgumentException si los datos son inválidos o la cita/mascota no existe
     * @throws IllegalStateException    si la cita no está programada o el nuevo horario está ocupado
     */
    @Transactional
    public Cita modificar(int id, Cita c) {
        Cita existente = buscar(id);
        if (existente.getEstado() != EstadoCita.PROGRAMADA) {
            throw new IllegalStateException("Solo se pueden modificar citas programadas.");
        }
        validar(c);
        Mascota mascota = repositorioMascotas.findById(c.getMascota().getId())
                .orElseThrow(() -> new IllegalArgumentException("La mascota seleccionada no existe."));
        // Se excluye el ID de la propia cita para permitir conservar su horario actual al editar otros campos.
        if (!disponible(c.getFecha(), c.getHora(), id)) {
            throw new IllegalStateException("El nuevo horario solicitado ya está ocupado.");
        }
        existente.setMascota(mascota);
        existente.setFecha(c.getFecha());
        existente.setHora(c.getHora());
        existente.setMotivo(c.getMotivo().trim());
        if (c.getEstado() != null) {
            existente.setEstado(c.getEstado());
        }
        return guardarConHorarioUnico(existente, "El nuevo horario solicitado ya está ocupado.");
    }

    private Cita guardarConHorarioUnico(Cita cita, String mensajeConflicto) {
        try {
            // Fuerza la comprobación del índice dentro de este método transaccional,
            // para devolver el mismo error de negocio también en solicitudes simultáneas.
            return repositorio.saveAndFlush(cita);
        } catch (DataIntegrityViolationException error) {
            for (Throwable causa = error; causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacion
                        && violacion.getConstraintName() != null
                        && violacion.getConstraintName().toLowerCase(Locale.ROOT)
                                .contains(Cita.RESTRICCION_HORARIO)) {
                    throw new IllegalStateException(mensajeConflicto, error);
                }
            }
            throw error;
        }
    }

    /**
     * Cancela una cita existente cambiando su estado a {@link EstadoCita#CANCELADA},
     * lo que libera su franja horaria para futuras reservas.
     *
     * @param id identificador de la cita a cancelar
     * @throws IllegalArgumentException si la cita no existe
     */
    @Transactional
    public void cancelar(int id) {
        Cita existente = buscar(id);
        existente.cancelar();
        repositorio.save(existente);
    }

    /**
     * Comprueba si una fecha y hora están disponibles para agendar una cita,
     * ignorando citas canceladas y opcionalmente el registro indicado en {@code excluirId}.
     *
     * @param f         fecha a verificar
     * @param h         hora a verificar
     * @param excluirId identificador de cita a excluir en caso de edición, o {@code null} en alta nueva
     * @return {@code true} si el horario está libre; {@code false} si ya está ocupado
     */
    @Transactional(readOnly = true)
    public boolean disponible(LocalDate f, LocalTime h, Integer excluirId) {
        if (excluirId == null) {
            return !repositorio.existsByFechaAndHoraAndEstadoNot(f, h, EstadoCita.CANCELADA);
        }
        return !repositorio.existsByFechaAndHoraAndEstadoNotAndIdNot(f, h, EstadoCita.CANCELADA, excluirId);
    }

    /**
     * Obtiene las citas programadas a partir de la fecha indicada (o la fecha actual si es {@code null}).
     *
     * @param f fecha inicial de consulta; si es {@code null} se usa {@link LocalDate#now()}
     * @return lista ordenada de próximas citas programadas
     */
    @Transactional(readOnly = true)
    public List<Cita> proximas(LocalDate f) {
        LocalDate fechaConsulta = (f != null) ? f : LocalDate.now();
        return repositorio.findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                fechaConsulta, EstadoCita.PROGRAMADA);
    }

    /**
     * Valida que la cita contenga mascota válida, fecha, hora y motivo no vacío.
     *
     * @param c entidad cita a validar
     * @throws IllegalArgumentException si algún campo obligatorio es nulo o inválido
     */
    public void validar(Cita c) {
        if (c == null) {
            throw new IllegalArgumentException("Los datos de la cita son obligatorios.");
        }
        if (c.getMascota() == null || c.getMascota().getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una mascota válida.");
        }
        if (c.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de la cita es obligatoria.");
        }
        if (c.getHora() == null) {
            throw new IllegalArgumentException("La hora de la cita es obligatoria.");
        }
        if (c.getMotivo() == null || c.getMotivo().isBlank()) {
            throw new IllegalArgumentException("El motivo de atención es obligatorio.");
        }
    }
}
