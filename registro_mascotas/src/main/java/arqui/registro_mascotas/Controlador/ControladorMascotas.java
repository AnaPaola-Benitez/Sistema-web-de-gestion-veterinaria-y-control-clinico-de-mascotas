package arqui.registro_mascotas.Controlador;

import java.beans.PropertyEditorSupport;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Servicio.ServicioMascota;
import arqui.registro_mascotas.Servicio.ServicioPropietario;

/**
 * Controlador web Spring MVC que coordina las vistas y operaciones CRUD
 * de mascotas (RF-01 a RF-06). Expone las operaciones principales del modelo
 * y delega las reglas de negocio a {@link ServicioMascota}.
 */
@Controller
@RequestMapping("/mascotas")
public class ControladorMascotas {

    private final ServicioMascota servicio;
    private final ServicioPropietario servicioPropietario;

    /**
     * Construye el controlador de mascotas con sus servicios requeridos.
     *
     * @param servicio            servicio de lógica de negocio de mascotas
     * @param servicioPropietario servicio de propietarios para poblar los selectores
     */
    public ControladorMascotas(ServicioMascota servicio, ServicioPropietario servicioPropietario) {
        this.servicio = servicio;
        this.servicioPropietario = servicioPropietario;
    }

    /**
     * Configura el enlace de datos del formulario de mascota para convertir entradas
     * vacías del campo opcional {@code peso} al valor por defecto {@code 0.0}.
     *
     * @param binder enlazador de parámetros web de Spring MVC
     */
    @InitBinder("mascota")
    public void configurarFormulario(WebDataBinder binder) {
        binder.registerCustomEditor(double.class, "peso", new PropertyEditorSupport() {
            @Override
            public void setAsText(String texto) {
                setValue(texto == null || texto.isBlank() ? 0.0 : Double.parseDouble(texto));
            }
        });
    }

    /**
     * Lista todas las mascotas registradas (RF-02).
     *
     * @param modelo datos para la vista
     * @return nombre de la vista del listado {@code mascotas/index}
     */
    @GetMapping("")
    public String listar(Model modelo) {
        var mascotas = servicio.listar();
        modelo.addAttribute("mascotas", mascotas);
        return "mascotas/index";
    }

    /**
     * Muestra el formulario para registrar una nueva mascota junto con la lista
     * de propietarios activos disponibles.
     *
     * @param modelo modelo de la vista
     * @return nombre de la plantilla {@code mascotas/nueva_mascota}
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioDeNuevaMascota(Model modelo) {
        modelo.addAttribute("mascota", new Mascota());
        modelo.addAttribute("propietarios", servicioPropietario.listar());
        return "mascotas/nueva_mascota";
    }

    /**
     * Recibe la petición POST del formulario de alta y delega en {@link #registrar(Mascota, Model)}.
     *
     * @param mascota            datos de la mascota capturados en el formulario
     * @param redirectAttributes atributos flash para conservar mensajes tras la redirección
     * @return redirección al listado de mascotas
     */
    @PostMapping("/guardar")
    public String guardarMascota(@ModelAttribute("mascota") Mascota mascota, RedirectAttributes redirectAttributes) {
        return registrar(mascota, redirectAttributes);
    }

    /**
     * Registra una mascota validada por el servicio (RF-01 y RF-06).
     *
     * @param datos  datos de la mascota y su propietario
     * @param modelo modelo que recibe la confirmación del registro
     * @return redirección al listado de mascotas
     */
    public String registrar(Mascota datos, Model modelo) {
        Mascota registrada = servicio.registrar(datos);
        agregarMensajeExito(modelo,
                "Se registró la mascota " + registrada.getNombre() + " con ID " + registrada.getId() + " correctamente.");
        return "redirect:/mascotas";
    }

    /**
     * Busca una mascota por ID y muestra sus datos en el formulario de consulta
     * y edición (RF-02 y RF-03).
     *
     * @param id     identificador de la mascota
     * @param modelo datos para la vista y selección de propietario
     * @return nombre de la vista de edición {@code mascotas/editar_mascota}
     */
    @GetMapping("/editar/{id}")
    public String buscar(@PathVariable("id") int id, Model modelo) {
        var mascota = servicio.buscar(id);
        modelo.addAttribute("mascota", mascota);
        modelo.addAttribute("propietarios", servicioPropietario.listar());
        return "mascotas/editar_mascota";
    }

    /**
     * Recibe la petición POST del formulario de edición y delega en {@link #actualizar(int, Mascota, Model)}.
     *
     * @param id                 identificador de la mascota a actualizar
     * @param mascota            datos modificados de la mascota
     * @param redirectAttributes atributos flash para mostrar la confirmación tras redirigir
     * @return redirección al listado de mascotas
     */
    @PostMapping("/actualizar/{id}")
    public String actualizarMascota(@PathVariable("id") int id, @ModelAttribute("mascota") Mascota mascota,
                                    RedirectAttributes redirectAttributes) {
        return actualizar(id, mascota, redirectAttributes);
    }

    /**
     * Actualiza una mascota existente mediante el servicio (RF-03 y RF-06).
     *
     * @param id     identificador de la mascota que se actualizará
     * @param datos  nuevos datos de la mascota
     * @param modelo modelo que recibe la confirmación de la actualización
     * @return redirección al listado de mascotas
     */
    public String actualizar(int id, Mascota datos, Model modelo) {
        servicio.actualizar(id, datos);
        agregarMensajeExito(modelo,
                "La mascota con ID " + id + " se actualizó correctamente.");
        return "redirect:/mascotas";
    }

    /**
     * Muestra la pantalla de confirmación previa antes de eliminar una mascota.
     *
     * @param id     identificador de la mascota a eliminar
     * @param modelo modelo con los datos de la mascota a confirmar
     * @return nombre de la plantilla {@code mascotas/confirmar_eliminacion}
     */
    @GetMapping("/eliminar/{id}")
    public String mostrarConfirmacionDeEliminarMascota(@PathVariable("id") int id, Model modelo) {
        modelo.addAttribute("mascota", servicio.buscar(id));
        return "mascotas/confirmar_eliminacion";
    }

    /**
     * Procesa la eliminación individual de una mascota tras verificar la confirmación del usuario.
     *
     * @param id                 identificador de la mascota
     * @param confirmado         bandera que indica si el usuario confirmó la operación
     * @param redirectAttributes atributos flash para informar el resultado
     * @return redirección al listado de mascotas
     */
    @PostMapping("/eliminar/{id}")
    public String eliminarMascota(@PathVariable("id") int id,
                                  @RequestParam(value = "confirmado", defaultValue = "false") boolean confirmado,
                                  RedirectAttributes redirectAttributes) {
        if (!confirmado) {
            redirectAttributes.addFlashAttribute("mensajeAviso", "La eliminación fue cancelada.");
            return "redirect:/mascotas";
        }
        String destino = eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito",
                "La mascota con ID " + id + " se eliminó correctamente.");
        return destino;
    }

    /**
     * Elimina una mascota mediante el servicio (RF-04). El flujo HTTP invoca
     * esta operación después de comprobar la confirmación del usuario.
     *
     * @param id identificador de la mascota
     * @return redirección al listado de mascotas
     */
    public String eliminar(int id) {
        servicio.eliminar(id);
        return "redirect:/mascotas";
    }

    /**
     * Procesa la eliminación por lote de las mascotas seleccionadas en el listado.
     *
     * @param mascotasIds        lista opcional de identificadores seleccionados
     * @param redirectAttributes atributos flash para informar el resultado
     * @return redirección al listado de mascotas
     */
    @PostMapping("/eliminar-multiples")
    public String procesarEliminacionMultiple(
            @RequestParam(value = "mascotasIds", required = false) List<Integer> mascotasIds,
            RedirectAttributes redirectAttributes) {
        String destino = eliminarMultiples(mascotasIds);
        if (mascotasIds == null || mascotasIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeAviso", "No se seleccionaron mascotas para eliminar.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeExito", "Se eliminaron las mascotas seleccionadas correctamente.");
        }
        return destino;
    }

    /**
     * Elimina las mascotas seleccionadas mediante el servicio (RF-05).
     *
     * @param ids identificadores seleccionados, o una selección vacía
     * @return redirección al listado de mascotas
     */
    public String eliminarMultiples(List<Integer> ids) {
        servicio.eliminarMultiples(ids);
        return "redirect:/mascotas";
    }

    // Permite invocar registrar/actualizar tanto desde peticiones HTTP con RedirectAttributes
    // como desde pruebas unitarias que pasen un Model estándar.
    private void agregarMensajeExito(Model modelo, String mensaje) {
        if (modelo instanceof RedirectAttributes redirectAttributes) {
            redirectAttributes.addFlashAttribute("mensajeExito", mensaje);
        } else {
            modelo.addAttribute("mensajeExito", mensaje);
        }
    }
}
