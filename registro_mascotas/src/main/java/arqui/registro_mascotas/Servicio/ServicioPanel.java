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
 * Servicio coordinador del panel principal y de las consultas de búsqueda
 * y filtrado transversal entre módulos (RF-21 a RF-23).
 */
@Service
public class ServicioPanel {

    private final ServicioCita servicioCita;
    private final ServicioVacunacion servicioVacunacion;
    private final RepositorioMascotas repositorioMascotas;
    private final RepositorioPropietario repositorioPropietario;

    /**
     * Construye el servicio del panel principal con sus servicios y repositorios asociados.
     *
     * @param servicioCita           servicio de gestión de citas
     * @param servicioVacunacion     servicio de control de vacunación
     * @param repositorioMascotas    repositorio de mascotas
     * @param repositorioPropietario repositorio de propietarios
     */
    public ServicioPanel(ServicioCita servicioCita,
                         ServicioVacunacion servicioVacunacion,
                         RepositorioMascotas repositorioMascotas,
                         RepositorioPropietario repositorioPropietario) {
        this.servicioCita = servicioCita;
        this.servicioVacunacion = servicioVacunacion;
        this.repositorioMascotas = repositorioMascotas;
        this.repositorioPropietario = repositorioPropietario;
    }

    /**
     * Obtiene las próximas citas programadas a partir de la fecha indicada.
     *
     * @param fecha fecha de referencia para la consulta
     * @return lista ordenada de próximas citas programadas
     */
    @Transactional(readOnly = true)
    public List<Cita> proximasCitas(LocalDate fecha) {
        return servicioCita.proximas(fecha);
    }

    /**
     * Obtiene los refuerzos de vacunación pendientes hasta la fecha indicada.
     *
     * @param fecha fecha de corte para evaluar refuerzos pendientes
     * @return lista de registros de vacunación con refuerzo pendiente
     */
    @Transactional(readOnly = true)
    public List<RegistroVacunacion> vacunasPendientes(LocalDate fecha) {
        return servicioVacunacion.pendientes(fecha);
    }

    /**
     * Busca mascotas cuyo nombre coincida parcialmente con el criterio proporcionado.
     * Si el texto es nulo o está en blanco, devuelve el listado completo de mascotas.
     *
     * @param texto criterio de búsqueda por nombre de mascota
     * @return lista de mascotas coincidentes
     */
    @Transactional(readOnly = true)
    public List<Mascota> buscarMascotas(String texto) {
        if (texto == null || texto.isBlank()) {
            return repositorioMascotas.findAll();
        }
        return repositorioMascotas.findByNombreContainingIgnoreCase(texto.trim());
    }

    /**
     * Busca propietarios cuyo nombre coincida parcialmente con el criterio proporcionado.
     * Si el texto es nulo o está en blanco, devuelve únicamente los propietarios activos.
     *
     * @param texto criterio de búsqueda por nombre de propietario
     * @return lista de propietarios coincidentes
     */
    @Transactional(readOnly = true)
    public List<Propietario> buscarPropietarios(String texto) {
        if (texto == null || texto.isBlank()) {
            return repositorioPropietario.findByActivoTrue();
        }
        return repositorioPropietario.findByNombreContainingIgnoreCase(texto.trim());
    }

    /**
     * Filtra las citas registradas combinando coincidencia parcial por nombre de mascota
     * o propietario y, opcionalmente, el estado de la cita.
     *
     * @param texto  criterio de búsqueda por nombre de mascota o propietario
     * @param estado estado de cita a filtrar, o {@code null} para incluir todos los estados
     * @return lista de citas que cumplen con ambos filtros
     */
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
