package arqui.registro_mascotas.BD;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

/** Comprueba que una actualización fallida no permita operar sin protección. */
class VerificadorHorarioCitasTest {

    @Test
    void indiceCorrecto_permiteArrancar() throws Exception {
        JdbcDataSource fuente = fuente();
        try (Connection conexion = fuente.getConnection()) {
            crearTabla(conexion);
            conexion.createStatement().execute("ALTER TABLE citas ADD CONSTRAINT uk_citas_horario_activo "
                    + "UNIQUE(fecha, hora, horario_ocupado)");

            assertDoesNotThrow(() -> new VerificadorHorarioCitas(fuente).afterPropertiesSet());
        }
    }

    @Test
    void indiceAusente_impideArrancar() throws Exception {
        JdbcDataSource fuente = fuente();
        try (Connection conexion = fuente.getConnection()) {
            crearTabla(conexion);

            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> new VerificadorHorarioCitas(fuente).afterPropertiesSet());

            assertTrue(error.getMessage().contains("No se pudo habilitar la protección"));
        }
    }

    @Test
    void indiceConColumnasIncorrectas_noSeAceptaComoProteccion() throws Exception {
        JdbcDataSource fuente = fuente();
        try (Connection conexion = fuente.getConnection()) {
            crearTabla(conexion);
            conexion.createStatement().execute("ALTER TABLE citas ADD CONSTRAINT uk_citas_horario_activo "
                    + "UNIQUE(fecha, horario_ocupado)");

            assertThrows(IllegalStateException.class,
                    () -> new VerificadorHorarioCitas(fuente).afterPropertiesSet());
        }
    }

    @Test
    void duplicadosPrevios_detieneArranqueSinCancelarNiEliminarCitas() throws Exception {
        JdbcDataSource fuente = fuente();
        try (Connection conexion = fuente.getConnection()) {
            crearTabla(conexion);
            conexion.createStatement().execute("INSERT INTO citas(fecha,hora,estado) VALUES "
                    + "('2026-12-20','10:00','PROGRAMADA'),('2026-12-20','10:00','PROGRAMADA')");
            assertThrows(SQLException.class, () -> conexion.createStatement().execute(
                    "ALTER TABLE citas ADD CONSTRAINT uk_citas_horario_activo UNIQUE(fecha,hora,horario_ocupado)"));

            assertThrows(IllegalStateException.class,
                    () -> new VerificadorHorarioCitas(fuente).afterPropertiesSet());
            try (var filas = conexion.createStatement().executeQuery("SELECT COUNT(*) FROM citas WHERE estado='PROGRAMADA'")) {
                assertTrue(filas.next());
                assertEquals(2, filas.getInt(1));
            }
        }
    }

    private JdbcDataSource fuente() {
        JdbcDataSource fuente = new JdbcDataSource();
        fuente.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL");
        return fuente;
    }

    private void crearTabla(Connection conexion) throws SQLException {
        conexion.createStatement().execute("CREATE TABLE citas(fecha DATE NOT NULL, hora TIME NOT NULL, "
                + "estado VARCHAR(20) NOT NULL, horario_ocupado INTEGER GENERATED ALWAYS AS "
                + "(CASE WHEN estado='CANCELADA' THEN NULL ELSE 1 END))");
    }
}
