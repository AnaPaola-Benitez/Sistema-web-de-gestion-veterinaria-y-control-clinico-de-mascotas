package arqui.registro_mascotas.Controlador;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Servicio.ServicioPanel;

/**
 * Controlador web Spring MVC del panel principal del sistema y de las búsquedas
 * y filtrados transversales entre mascotas, propietarios y citas (RF-21 a RF-23).
 */
@Controller
public class ControladorPanel {

    private final ServicioPanel servicio;

    /**
     * Construye el controlador del panel principal con su servicio coordinador.
     *
     * @param servicio servicio del panel principal
     */
    public ControladorPanel(ServicioPanel servicio) {
        this.servicio = servicio;
    }

    /**
     * Carga la vista inicial del panel principal con las próximas citas programadas
     * y los refuerzos de vacunación pendientes a la fecha actual.
     *
     * @param modelo modelo de la vista del panel principal
     * @return ruta de la plantilla {@code panel/index}
     */
    @GetMapping({"/", "/panel"})
    public String mostrarPanel(Model modelo) {
        LocalDate hoy = LocalDate.now();
        modelo.addAttribute("proximasCitas", servicio.proximasCitas(hoy));
        modelo.addAttribute("vacunasPendientes", servicio.vacunasPendientes(hoy));
        modelo.addAttribute("estados", EstadoCita.values());
        return "panel/index";
    }

    /**
     * Ejecuta una búsqueda o filtrado transversal desde el panel principal según el módulo
     * seleccionado ({@code mascotas}, {@code propietarios} o {@code citas}) y conserva los
     * resúmenes operativos de citas próximas y vacunas pendientes.
     *
     * @param texto  criterio de búsqueda por nombre de mascota o propietario
     * @param estado estado opcional de cita aplicable cuando {@code modulo} es {@code "citas"}
     * @param modulo módulo objetivo de la búsqueda; por defecto {@code "mascotas"}
     * @param modelo modelo de la vista con los resultados de búsqueda y los resúmenes del panel
     * @return ruta de la plantilla {@code panel/index}
     */
    @GetMapping("/panel/buscar")
    public String buscar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) EstadoCita estado,
                         @RequestParam(defaultValue = "mascotas") String modulo,
                         Model modelo) {
        LocalDate hoy = LocalDate.now();
        modelo.addAttribute("proximasCitas", servicio.proximasCitas(hoy));
        modelo.addAttribute("vacunasPendientes", servicio.vacunasPendientes(hoy));
        modelo.addAttribute("estados", EstadoCita.values());
        modelo.addAttribute("texto", texto);
        modelo.addAttribute("estadoSeleccionado", estado);
        modelo.addAttribute("modulo", modulo);

        switch (modulo) {
            case "propietarios" -> modelo.addAttribute("resultadosPropietarios", servicio.buscarPropietarios(texto));
            case "citas" -> modelo.addAttribute("resultadosCitas", servicio.filtrarCitas(texto, estado));
            default -> modelo.addAttribute("resultadosMascotas", servicio.buscarMascotas(texto));
        }
        return "panel/index";
    }
}
