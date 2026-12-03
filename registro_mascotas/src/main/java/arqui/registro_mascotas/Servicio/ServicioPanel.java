package arqui.registro_mascotas.Servicio;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioPropietario;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.Propietario;
import arqui.registro_mascotas.Modelo.RegistroVacunacion;

/**
 * Servicio coordinador del panel principal y las búsquedas/filtrados transversales (RF-21 a RF-23).
 */
@Service
public class ServicioPanel {

    private final ServicioCita servicioCita;
    private final ServicioVacunacion servicioVacunacion;
    private final RepositorioMascotas repositorioMascotas;
    private final RepositorioPropietario repositorioPropietario;

    public ServicioPanel(ServicioCita servicioCita,
                         ServicioVacunacion servicioVacunacion,
                         RepositorioMascotas repositorioMascotas,
                         RepositorioPropietario repositorioPropietario) {
        this.servicioCita = servicioCita;
        this.servicioVacunacion = servicioVacunacion;
        this.repositorioMascotas = repositorioMascotas;
        this.repositorioPropietario = repositorioPropietario;
    }

    @Transactional(readOnly = true)
    public List<Cita> proximasCitas(LocalDate fecha) {
        return servicioCita.proximas(fecha);
    }

    @Transactional(readOnly = true)
    public List<RegistroVacunacion> vacunasPendientes(LocalDate fecha) {
        return servicioVacunacion.pendientes(fecha);
    }

    @Transactional(readOnly = true)
    public List<Mascota> buscarMascotas(String texto) {
        if (texto == null || texto.isBlank()) {
            return repositorioMascotas.findAll();
        }
        return repositorioMascotas.findByNombreContainingIgnoreCase(texto.trim());
    }

    @Transactional(readOnly = true)
    public List<Propietario> buscarPropietarios(String texto) {
        if (texto == null || texto.isBlank()) {
            return repositorioPropietario.findByActivoTrue();
        }
        return repositorioPropietario.findByNombreContainingIgnoreCase(texto.trim());
    }

    @Transactional(readOnly = true)
    public List<Cita> filtrarCitas(String texto, EstadoCita estado) {
        String criterio = (texto != null) ? texto.trim().toLowerCase() : "";
        return servicioCita.listar().stream()
                .filter(c -> estado == null || c.getEstado() == estado)
                .filter(c -> criterio.isEmpty()
                        || c.getMascota().getNombre().toLowerCase().contains(criterio)
                        || (c.getMascota().getPropietario() != null
                        && c.getMascota().getPropietario().getNombre().toLowerCase().contains(criterio)))
                .collect(Collectors.toList());
    }
}
