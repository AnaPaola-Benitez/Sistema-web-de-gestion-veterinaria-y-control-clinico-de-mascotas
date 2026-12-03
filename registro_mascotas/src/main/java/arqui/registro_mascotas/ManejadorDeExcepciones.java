package arqui.registro_mascotas;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Manejador global de excepciones para los controladores web de la aplicación.
 * Intercepta errores no capturados localmente y redirige a la vista general de error.
 */
@ControllerAdvice
public class ManejadorDeExcepciones {

    /**
     * Captura cualquier excepción lanzada durante el procesamiento de una solicitud HTTP
     * y envía un mensaje descriptivo a la plantilla de error.
     *
     * @param ex     excepción capturada durante la ejecución
     * @param modelo modelo de la vista donde se registra el mensaje de error
     * @return nombre lógico de la plantilla Thymeleaf de error
     */
    @ExceptionHandler(Exception.class)
    public String ManejoDeExcepciones(Exception ex, Model modelo) {
        String mensaje = (ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : "Ocurrió un error inesperado en el sistema.";
        modelo.addAttribute("error", mensaje);
        return "error";
    }
}
