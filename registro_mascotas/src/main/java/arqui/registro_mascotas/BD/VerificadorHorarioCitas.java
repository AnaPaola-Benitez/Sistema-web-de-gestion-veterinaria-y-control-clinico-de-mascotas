package arqui.registro_mascotas.BD;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javax.sql.DataSource;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import arqui.registro_mascotas.Modelo.Cita;

/**
 * Verifica la protección de RF-15 después de la actualización del esquema.
 * Impide arrancar sin el índice si hay citas previas duplicadas o falla el DDL.
 */
@Component
@DependsOn("entityManagerFactory")
public class VerificadorHorarioCitas implements InitializingBean {

    private final DataSource dataSource;

    /**
     * Construye el verificador de la restricción de horarios.
     * @param dataSource conexión a la base de datos de la aplicación
     */
    public VerificadorHorarioCitas(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Comprueba que existe el índice único creado por Hibernate.
     * @throws SQLException si no se pueden consultar los metadatos de la base de datos
     * @throws IllegalStateException si no está instalada la protección de horarios
     */
    @Override
    public void afterPropertiesSet() throws SQLException {
        try (Connection conexion = dataSource.getConnection()) {
            DatabaseMetaData metadata = conexion.getMetaData();
            String tabla = metadata.storesUpperCaseIdentifiers() ? "CITAS" : "citas";
            Map<String, Map<Short, String>> indices = new HashMap<>();
            try (ResultSet filas = metadata.getIndexInfo(conexion.getCatalog(), null, tabla, true, false)) {
                while (filas.next()) {
                    String nombre = filas.getString("INDEX_NAME");
                    String columna = filas.getString("COLUMN_NAME");
                    if (nombre != null && columna != null) {
                        indices.computeIfAbsent(nombre.toLowerCase(Locale.ROOT), k -> new TreeMap<>())
                                .put(filas.getShort("ORDINAL_POSITION"), columna.toLowerCase(Locale.ROOT));
                    }
                }
            }
            boolean protegido = indices.entrySet().stream().anyMatch(indice ->
                    (indice.getKey().equals(Cita.RESTRICCION_HORARIO)
                            || indice.getKey().startsWith(Cita.RESTRICCION_HORARIO + "_"))
                    && List.copyOf(indice.getValue().values()).equals(
                            List.of("fecha", "hora", "horario_ocupado")));
            if (!protegido) {
                throw new IllegalStateException("No se pudo habilitar la protección de horarios de citas. "
                        + "Revise si existen citas no canceladas con la misma fecha y hora, "
                        + "y los errores de actualización del esquema. No se modificaron ni cancelaron citas automáticamente.");
            }
        }
    }
}
