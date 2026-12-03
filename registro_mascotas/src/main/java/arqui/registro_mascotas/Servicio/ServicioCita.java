package arqui.registro_mascotas.Servicio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;

/**
 * Servicio para la programación, modificación, cancelación y control de disponibilidad de citas (RF-11 a RF-15).
 */
@Service
public class ServicioCita {

    private final RepositorioCita repositorio;
    private final RepositorioMascotas repositorioMascotas;

    public ServicioCita(RepositorioCita repositorio,
                        RepositorioMascotas repositorioMascotas) {
        this.repositorio = repositorio;
        this.repositorioMascotas = repositorioMascotas;
    }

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
        return repositorio.save(c);
    }

    @Transactional(readOnly = true)
    public List<Cita> listar() {
        return repositorio.findAllByOrderByFechaAscHoraAsc();
    }

    @Transactional(readOnly = true)
    public Cita buscar(int id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Id de cita inexistente"));
    }

    @Transactional
    public Cita modificar(int id, Cita c) {
        Cita existente = buscar(id);
        if (existente.getEstado() != EstadoCita.PROGRAMADA) {
            throw new IllegalStateException("Solo se pueden modificar citas programadas.");
        }
        validar(c);
        Mascota mascota = repositorioMascotas.findById(c.getMascota().getId())
                .orElseThrow(() -> new IllegalArgumentException("La mascota seleccionada no existe."));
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
        return repositorio.save(existente);
    }

    @Transactional
    public void cancelar(int id) {
        Cita existente = buscar(id);
        existente.cancelar();
        repositorio.save(existente);
    }

    @Transactional(readOnly = true)
    public boolean disponible(LocalDate f, LocalTime h, Integer excluirId) {
        if (excluirId == null) {
            return !repositorio.existsByFechaAndHoraAndEstadoNot(f, h, EstadoCita.CANCELADA);
        }
        return !repositorio.existsByFechaAndHoraAndEstadoNotAndIdNot(f, h, EstadoCita.CANCELADA, excluirId);
    }

    @Transactional(readOnly = true)
    public List<Cita> proximas(LocalDate f) {
        LocalDate fechaConsulta = (f != null) ? f : LocalDate.now();
        return repositorio.findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                fechaConsulta, EstadoCita.PROGRAMADA);
    }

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
