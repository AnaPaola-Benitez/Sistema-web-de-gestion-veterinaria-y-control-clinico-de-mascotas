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
 * Controlador web Spring MVC para la programación, consulta, modificación
 * y cancelación de citas veterinarias (RF-11 a RF-15).
 */
@Controller
@RequestMapping("/citas")
public class ControladorCita {

    private final ServicioCita servicio;
    private final ServicioMascota servicioMascota;

    /**
     * Construye el controlador de citas con sus servicios requeridos.
     *
     * @param servicio        servicio de lógica de negocio para citas
     * @param servicioMascota servicio de mascotas para poblar los selectores de vista
     */
    public ControladorCita(ServicioCita servicio, ServicioMascota servicioMascota) {
        this.servicio = servicio;
        this.servicioMascota = servicioMascota;
    }

    /**
     * Muestra el formulario para programar una nueva cita veterinaria.
     *
     * @param modelo modelo de la vista donde se cargan la cita vacía y el catálogo de mascotas
     * @return ruta de la plantilla {@code citas/nueva_cita}
     */
    @GetMapping("/nueva")
    public String formularioNueva(Model modelo) {
        modelo.addAttribute("cita", new Cita());
        modelo.addAttribute("mascotas", servicioMascota.listar());
        return "citas/nueva_cita";
    }

    /**
     * Procesa el registro de una nueva cita veterinaria. Si ocurre un error de validación
     * o empalme de horario, retorna al formulario conservando los datos capturados.
     *
     * @param datos  datos de la cita enviados desde el formulario
     * @param modelo modelo de la vista para mostrar errores en caso de fallo
     * @return redirección al listado de citas o retorno a {@code citas/nueva_cita}
     */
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

    /**
     * Muestra la agenda completa de citas veterinarias registradas.
     *
     * @param modelo modelo de la vista con la lista cronológica de citas
     * @return ruta de la plantilla {@code citas/index}
     */
    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("citas", servicio.listar());
        return "citas/index";
    }

    /**
     * Carga una cita existente en el formulario de edición.
     *
     * @param id     identificador de la cita a editar
     * @param modelo modelo con la cita, el listado de mascotas y los estados posibles
     * @return ruta de la plantilla {@code citas/editar_cita}
     */
    @GetMapping("/editar/{id}")
    public String buscar(@PathVariable int id, Model modelo) {
        modelo.addAttribute("cita", servicio.buscar(id));
        modelo.addAttribute("mascotas", servicioMascota.listar());
        modelo.addAttribute("estados", EstadoCita.values());
        return "citas/editar_cita";
    }

    /**
     * Procesa la actualización de una cita veterinaria existente.
     *
     * @param id     identificador de la cita a modificar
     * @param datos  nuevos valores de la cita
     * @param modelo modelo de la vista para reportar errores de validación o disponibilidad
     * @return redirección al listado de citas o retorno a {@code citas/editar_cita}
     */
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

    /**
     * Cancela una cita programada y redirige a la agenda general.
     *
     * @param id identificador de la cita a cancelar
     * @return redirección al listado de citas con mensaje de confirmación
     */
    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable int id) {
        servicio.cancelar(id);
        return "redirect:/citas?exito=Cita+cancelada";
    }

    /**
     * Muestra únicamente las citas programadas a partir de la fecha actual.
     *
     * @param modelo modelo de la vista con las próximas citas programadas
     * @return ruta de la plantilla {@code citas/index}
     */
    @GetMapping("/proximas")
    public String proximas(Model modelo) {
        modelo.addAttribute("citas", servicio.proximas(LocalDate.now()));
        return "citas/index";
    }
}
