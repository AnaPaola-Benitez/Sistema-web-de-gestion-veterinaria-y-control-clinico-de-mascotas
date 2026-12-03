package arqui.registro_mascotas.Controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import arqui.registro_mascotas.Modelo.Propietario;
import arqui.registro_mascotas.Servicio.ServicioPropietario;

/**
 * Controlador web Spring MVC para el registro, consulta, actualización
 * y baja lógica de propietarios (RF-07 a RF-10).
 */
@Controller
@RequestMapping("/propietarios")
public class ControladorPropietario {

    private final ServicioPropietario servicio;

    /**
     * Construye el controlador de propietarios con su servicio de negocio.
     *
     * @param servicio servicio de gestión de propietarios
     */
    public ControladorPropietario(ServicioPropietario servicio) {
        this.servicio = servicio;
    }

    /**
     * Muestra el formulario para registrar un nuevo propietario.
     *
     * @param modelo modelo de la vista con un propietario vacío
     * @return ruta de la plantilla {@code propietarios/nuevo_propietario}
     */
    @GetMapping("/nuevo")
    public String formularioNuevo(Model modelo) {
        modelo.addAttribute("propietario", new Propietario());
        return "propietarios/nuevo_propietario";
    }

    /**
     * Procesa el alta de un nuevo propietario. Si fallan las validaciones,
     * regresa al formulario mostrando el mensaje de error.
     *
     * @param datos  datos del propietario capturados en el formulario
     * @param modelo modelo de la vista para reportar errores
     * @return redirección al listado de propietarios o retorno a {@code propietarios/nuevo_propietario}
     */
    @PostMapping("/registrar")
    public String registrar(@ModelAttribute Propietario datos, Model modelo) {
        try {
            servicio.registrar(datos);
            return "redirect:/propietarios?exito=Propietario+registrado+correctamente";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("propietario", datos);
            return "propietarios/nuevo_propietario";
        }
    }

    /**
     * Muestra el listado de propietarios activos registrados en el sistema.
     *
     * @param modelo modelo de la vista con la lista de propietarios activos
     * @return ruta de la plantilla {@code propietarios/index}
     */
    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("propietarios", servicio.listar());
        return "propietarios/index";
    }

    /**
     * Carga los datos de un propietario existente en el formulario de edición.
     *
     * @param id     identificador del propietario
     * @param modelo modelo de la vista con los datos del propietario
     * @return ruta de la plantilla {@code propietarios/editar_propietario}
     */
    @GetMapping("/editar/{id}")
    public String buscar(@PathVariable int id, Model modelo) {
        modelo.addAttribute("propietario", servicio.buscar(id));
        return "propietarios/editar_propietario";
    }

    /**
     * Procesa la actualización de los datos de un propietario existente.
     *
     * @param id     identificador del propietario a modificar
     * @param datos  nuevos datos capturados en el formulario
     * @param modelo modelo de la vista para reportar errores de validación
     * @return redirección al listado de propietarios o retorno a {@code propietarios/editar_propietario}
     */
    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable int id, @ModelAttribute Propietario datos, Model modelo) {
        try {
            servicio.actualizar(id, datos);
            return "redirect:/propietarios?exito=Propietario+actualizado+correctamente";
        } catch (IllegalArgumentException e) {
            datos.setId(id);
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("propietario", datos);
            return "propietarios/editar_propietario";
        }
    }

    /**
     * Ejecuta la baja lógica de un propietario y redirige al catálogo.
     *
     * @param id identificador del propietario a dar de baja
     * @return redirección al listado de propietarios con mensaje de confirmación
     */
    @PostMapping("/baja/{id}")
    public String darDeBaja(@PathVariable int id) {
        servicio.darDeBaja(id);
        return "redirect:/propietarios?exito=Propietario+dado+de+baja";
    }

    /**
     * Muestra el expediente de un propietario junto con las mascotas que tiene asociadas.
     *
     * @param id     identificador del propietario
     * @param modelo modelo con los datos del propietario y su listado de mascotas
     * @return ruta de la plantilla {@code propietarios/mascotas_propietario}
     */
    @GetMapping("/{id}/mascotas")
    public String consultarMascotas(@PathVariable int id, Model modelo) {
        modelo.addAttribute("propietario", servicio.buscar(id));
        modelo.addAttribute("mascotas", servicio.consultarMascotas(id));
        return "propietarios/mascotas_propietario";
    }
}
