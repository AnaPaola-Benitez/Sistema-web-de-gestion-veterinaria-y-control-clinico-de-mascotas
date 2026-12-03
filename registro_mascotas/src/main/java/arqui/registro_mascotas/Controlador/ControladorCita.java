package arqui.registro_mascotas.Controlador;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Servicio.ServicioCita;
import arqui.registro_mascotas.Servicio.ServicioMascota;

/**
 * Controlador web para la gestión de citas veterinarias (RF-11 a RF-15).
 */
@Controller
@RequestMapping("/citas")
public class ControladorCita {

    private final ServicioCita servicio;
    private final ServicioMascota servicioMascota;

    public ControladorCita(ServicioCita servicio, ServicioMascota servicioMascota) {
        this.servicio = servicio;
        this.servicioMascota = servicioMascota;
    }

    @GetMapping("/nueva")
    public String formularioNueva(Model modelo) {
        modelo.addAttribute("cita", new Cita());
        modelo.addAttribute("mascotas", servicioMascota.listar());
        return "citas/nueva_cita";
    }

    @PostMapping("/programar")
    public String programar(@ModelAttribute Cita datos, Model modelo) {
        try {
            servicio.programar(datos);
            return "redirect:/citas?exito=Cita+programada+correctamente";
        } catch (IllegalArgumentException | IllegalStateException e) {
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("cita", datos);
            modelo.addAttribute("mascotas", servicioMascota.listar());
            return "citas/nueva_cita";
        }
    }

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("citas", servicio.listar());
        return "citas/index";
    }

    @GetMapping("/editar/{id}")
    public String buscar(@PathVariable int id, Model modelo) {
        modelo.addAttribute("cita", servicio.buscar(id));
        modelo.addAttribute("mascotas", servicioMascota.listar());
        modelo.addAttribute("estados", EstadoCita.values());
        return "citas/editar_cita";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable int id, @ModelAttribute Cita datos, Model modelo) {
        try {
            servicio.modificar(id, datos);
            return "redirect:/citas?exito=Cita+actualizada+correctamente";
        } catch (IllegalArgumentException | IllegalStateException e) {
            datos.setId(id);
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("cita", datos);
            modelo.addAttribute("mascotas", servicioMascota.listar());
            modelo.addAttribute("estados", EstadoCita.values());
            return "citas/editar_cita";
        }
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable int id) {
        servicio.cancelar(id);
        return "redirect:/citas?exito=Cita+cancelada";
    }

    @GetMapping("/proximas")
    public String proximas(Model modelo) {
        modelo.addAttribute("citas", servicio.proximas(LocalDate.now()));
        return "citas/index";
    }
}
