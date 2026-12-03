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
 * Controlador web para la administración de propietarios (RF-07 a RF-10).
 */
@Controller
@RequestMapping("/propietarios")
public class ControladorPropietario {

    private final ServicioPropietario servicio;

    public ControladorPropietario(ServicioPropietario servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model modelo) {
        modelo.addAttribute("propietario", new Propietario());
        return "propietarios/nuevo_propietario";
    }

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

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("propietarios", servicio.listar());
        return "propietarios/index";
    }

    @GetMapping("/editar/{id}")
    public String buscar(@PathVariable int id, Model modelo) {
        modelo.addAttribute("propietario", servicio.buscar(id));
        return "propietarios/editar_propietario";
    }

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

    @PostMapping("/baja/{id}")
    public String darDeBaja(@PathVariable int id) {
        servicio.darDeBaja(id);
        return "redirect:/propietarios?exito=Propietario+dado+de+baja";
    }

    @GetMapping("/{id}/mascotas")
    public String consultarMascotas(@PathVariable int id, Model modelo) {
        modelo.addAttribute("propietario", servicio.buscar(id));
        modelo.addAttribute("mascotas", servicio.consultarMascotas(id));
        return "propietarios/mascotas_propietario";
    }
}
