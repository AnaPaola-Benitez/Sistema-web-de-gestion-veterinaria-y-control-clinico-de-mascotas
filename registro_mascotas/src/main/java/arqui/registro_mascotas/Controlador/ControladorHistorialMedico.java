package arqui.registro_mascotas.Controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import arqui.registro_mascotas.Modelo.AtencionClinica;
import arqui.registro_mascotas.Servicio.ServicioHistorialMedico;
import arqui.registro_mascotas.Servicio.ServicioMascota;

/**
 * Controlador web Spring MVC para el registro y consulta del historial médico
 * de las mascotas (RF-16 y RF-17).
 */
@Controller
@RequestMapping("/historial")
public class ControladorHistorialMedico {

    private final ServicioHistorialMedico servicio;
    private final ServicioMascota servicioMascota;

    /**
     * Construye el controlador de historial médico con sus dependencias de servicio.
     *
     * @param servicio        servicio de gestión de atenciones clínicas
     * @param servicioMascota servicio de consulta de mascotas
     */
    public ControladorHistorialMedico(ServicioHistorialMedico servicio, ServicioMascota servicioMascota) {
        this.servicio = servicio;
        this.servicioMascota = servicioMascota;
    }

    /**
     * Muestra el formulario para registrar una nueva atención clínica, preseleccionando
     * la mascota si se recibe su identificador por parámetro.
     *
     * @param mascotaId identificador opcional de la mascota a preseleccionar
     * @param modelo    modelo de la vista con la atención inicial y el catálogo de mascotas
     * @return ruta de la plantilla {@code historial/nueva_atencion}
     */
    @GetMapping("/nuevo")
    public String formularioNuevo(@RequestParam(required = false) Integer mascotaId, Model modelo) {
        AtencionClinica atencion = new AtencionClinica();
        if (mascotaId != null) {
            atencion.setMascota(servicioMascota.buscar(mascotaId));
        }
        modelo.addAttribute("atencion", atencion);
        modelo.addAttribute("mascotas", servicioMascota.listar());
        return "historial/nueva_atencion";
    }

    /**
     * Procesa el guardado de una atención clínica en el historial médico de la mascota.
     *
     * @param datos  datos de la atención clínica enviados desde el formulario
     * @param modelo modelo de la vista para mostrar errores de validación
     * @return redirección al historial de la mascota o retorno a {@code historial/nueva_atencion}
     */
    @PostMapping("/registrar")
    public String registrar(@ModelAttribute AtencionClinica datos, Model modelo) {
        try {
            AtencionClinica guardada = servicio.registrar(datos);
            return "redirect:/historial/mascota/" + guardada.getMascota().getId() + "?exito=Atencion+clinica+registrada";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("atencion", datos);
            modelo.addAttribute("mascotas", servicioMascota.listar());
            return "historial/nueva_atencion";
        }
    }

    /**
     * Muestra el expediente clínico completo de una mascota en orden cronológico descendente.
     *
     * @param mascotaId identificador de la mascota
     * @param modelo    modelo con los datos de la mascota y su lista de atenciones clínicas
     * @return ruta de la plantilla {@code historial/index}
     */
    @GetMapping("/mascota/{mascotaId}")
    public String consultar(@PathVariable int mascotaId, Model modelo) {
        modelo.addAttribute("mascota", servicioMascota.buscar(mascotaId));
        modelo.addAttribute("historial", servicio.consultar(mascotaId));
        return "historial/index";
    }
}
