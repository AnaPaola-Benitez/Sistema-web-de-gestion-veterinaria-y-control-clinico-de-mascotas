package arqui.registro_mascotas.Controlador;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Servicio.ServicioPanel;

/**
 * Controlador del panel principal y búsquedas transversales (RF-21 a RF-23).
 */
@Controller
public class ControladorPanel {

    private final ServicioPanel servicio;

    public ControladorPanel(ServicioPanel servicio) {
        this.servicio = servicio;
    }

    @GetMapping({"/", "/panel"})
    public String mostrarPanel(Model modelo) {
        LocalDate hoy = LocalDate.now();
        modelo.addAttribute("proximasCitas", servicio.proximasCitas(hoy));
        modelo.addAttribute("vacunasPendientes", servicio.vacunasPendientes(hoy));
        modelo.addAttribute("estados", EstadoCita.values());
        return "panel/index";
    }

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
