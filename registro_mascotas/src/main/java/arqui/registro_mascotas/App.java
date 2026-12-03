package arqui.registro_mascotas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de arranque del sistema web de gestión veterinaria
 * y control clínico de mascotas.
 */
@SpringBootApplication
public class App {

    /**
     * Punto de entrada principal que inicializa el contexto de Spring Boot
     * y levanta el servidor embebido.
     *
     * @param args argumentos de línea de comandos recibidos al iniciar la aplicación
     */
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
