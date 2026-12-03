package arqui.registro_mascotas.Controlador;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import arqui.registro_mascotas.Modelo.RegistroVacunacion;
import arqui.registro_mascotas.Servicio.ServicioMascota;
import arqui.registro_mascotas.Servicio.ServicioVacunacion;

/**
 * Controlador web Spring MVC para el registro de vacunas aplicadas,
 * consulta de cartillas por mascota y seguimiento de refuerzos pendientes (RF-18 a RF-20).
 */
@Controller
@RequestMapping("/vacunacion")
public class ControladorVacunacion {

    private final ServicioVacunacion servicio;
    private final ServicioMascota servicioMascota;

    /**
     * Construye el controlador de vacunación con sus servicios requeridos.
     *
     * @param servicio        servicio de control de vacunación
     * @param servicioMascota servicio de mascotas registradas
     */
    public ControladorVacunacion(ServicioVacunacion servicio, ServicioMascota servicioMascota) {
        this.servicio = servicio;
        this.servicioMascota = servicioMascota;
    }

    /**
     * Muestra el formulario para registrar la aplicación de una vacuna,
     * preseleccionando la mascota cuando se recibe su identificador.
     *
     * @param mascotaId identificador opcional de la mascota a preseleccionar
     * @param modelo    modelo con el registro inicial y la lista de mascotas
     * @return ruta de la plantilla {@code vacunacion/nueva_vacuna}
     */
    @GetMapping("/nueva")
    public String formularioNueva(@RequestParam(required = false) Integer mascotaId, Model modelo) {
        RegistroVacunacion registro = new RegistroVacunacion();
        if (mascotaId != null) {
            registro.setMascota(servicioMascota.buscar(mascotaId));
        }
        modelo.addAttribute("registro", registro);
        modelo.addAttribute("mascotas", servicioMascota.listar());
        return "vacunacion/nueva_vacuna";
    }

    /**
     * Procesa el registro de una vacuna aplicada. Si ocurre un error de validación,
     * regresa al formulario conservando los datos capturados.
     *
     * @param datos  datos de vacunación enviados desde el formulario
     * @param modelo modelo de la vista para mostrar mensajes de error
     * @return redirección a la cartilla de vacunación de la mascota o retorno a {@code vacunacion/nueva_vacuna}
     */
    @PostMapping("/registrar")
    public String registrar(@ModelAttribute RegistroVacunacion datos, Model modelo) {
        try {
            RegistroVacunacion guardado = servicio.registrar(datos);
            return "redirect:/vacunacion/mascota/" + guardado.getMascota().getId() + "?exito=Vacuna+registrada";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("registro", datos);
            modelo.addAttribute("mascotas", servicioMascota.listar());
            return "vacunacion/nueva_vacuna";
        }
    }

    /**
     * Muestra la cartilla de vacunación de una mascota específica.
     *
     * @param mascotaId identificador de la mascota
     * @param modelo    modelo con la mascota, sus vacunas aplicadas y la fecha actual
     * @return ruta de la plantilla {@code vacunacion/index}
     */
    @GetMapping("/mascota/{mascotaId}")
    public String consultar(@PathVariable int mascotaId, Model modelo) {
        modelo.addAttribute("mascota", servicioMascota.buscar(mascotaId));
        modelo.addAttribute("vacunas", servicio.consultar(mascotaId));
        modelo.addAttribute("hoy", LocalDate.now());
        return "vacunacion/index";
    }

    /**
     * Muestra el listado general de vacunas cuyo refuerzo está vencido o programado
     * para la fecha actual o anterior.
     *
     * @param modelo modelo de la vista con los refuerzos pendientes y la fecha de corte
     * @return ruta de la plantilla {@code vacunacion/pendientes}
     */
    @GetMapping("/pendientes")
    public String pendientes(Model modelo) {
        modelo.addAttribute("vacunas", servicio.pendientes(LocalDate.now()));
        modelo.addAttribute("hoy", LocalDate.now());
        return "vacunacion/pendientes";
    }
}
