package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataIntegrityViolationException;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioPropietario;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.Propietario;

/** Regresión de RF-15 con transacciones y restricciones reales, sin MySQL externo. */
@SpringBootTest(properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:citas_concurrencia;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "logging.level.root=WARN",
        "logging.level.org.springframework=WARN",
        "logging.level.org.hibernate=WARN",
        "debug=false",
        "spring.main.banner-mode=off"
})
@Import(ServicioCitaConcurrenciaTest.Configuracion.class)
class ServicioCitaConcurrenciaTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 20);
    private static final LocalTime HORA = LocalTime.of(10, 0);

    @Autowired private ServicioConBarrera servicio;
    @Autowired private RepositorioCita citas;
    @Autowired private RepositorioMascotas mascotas;
    @Autowired private RepositorioPropietario propietarios;
    private Mascota luna;
    private Mascota sol;

    @BeforeEach
    void preparar() {
        servicio.sincronizar(null);
        citas.deleteAllInBatch();
        mascotas.deleteAllInBatch();
        propietarios.deleteAllInBatch();
        Propietario propietario = new Propietario();
        propietario.setNombre("Propietario de prueba");
        propietario = propietarios.saveAndFlush(propietario);
        luna = mascota("Luna", propietario);
        sol = mascota("Sol", propietario);
    }

    @Test
    void dosAltasSimultaneas_soloUnaSeConfirmaAunqueAmbasVeanElHorarioLibre() throws Exception {
        servicio.sincronizar(new CyclicBarrier(2));

        List<Resultado> resultados = simultaneas(
                () -> servicio.programar(cita(luna, HORA)),
                () -> servicio.programar(cita(sol, HORA)));

        comprobarUnaReservaYUnConflicto(resultados, "Ya existe una cita programada en esa fecha y hora.");
        assertEquals(1, citas.count());
        assertEquals(1, citas.findAll().stream().filter(c -> c.getEstado() == EstadoCita.PROGRAMADA).count());
    }

    @Test
    void dosReprogramacionesSimultaneas_soloUnaSeMueveYLaOtraConservaSusDatos() throws Exception {
        Cita primera = servicio.programar(cita(luna, LocalTime.of(8, 0)));
        Cita segunda = servicio.programar(cita(sol, LocalTime.of(9, 0)));
        servicio.sincronizar(new CyclicBarrier(2));

        List<Resultado> resultados = simultaneas(
                () -> servicio.modificar(primera.getId(), cita(luna, HORA)),
                () -> servicio.modificar(segunda.getId(), cita(sol, HORA)));

        comprobarUnaReservaYUnConflicto(resultados, "El nuevo horario solicitado ya está ocupado.");
        List<Cita> guardadas = citas.findAll();
        assertEquals(2, guardadas.size());
        assertEquals(1, guardadas.stream().filter(c -> c.getHora().equals(HORA)).count());
        assertEquals(1, guardadas.stream().filter(c -> c.getHora().equals(LocalTime.of(8, 0))
                || c.getHora().equals(LocalTime.of(9, 0))).count());
    }

    @Test
    void altaYReprogramacionSimultaneas_soloUnaOcupaElHorario() throws Exception {
        Cita original = servicio.programar(cita(luna, LocalTime.of(8, 0)));
        servicio.sincronizar(new CyclicBarrier(2));

        List<Resultado> resultados = simultaneas(
                () -> servicio.programar(cita(sol, HORA)),
                () -> servicio.modificar(original.getId(), cita(luna, HORA)));

        assertEquals(1, resultados.stream().filter(r -> r.error() == null).count());
        assertEquals(1, resultados.stream().filter(r -> r.error() instanceof IllegalStateException).count());
        assertEquals(resultados.get(0).error() == null
                ? "El nuevo horario solicitado ya está ocupado."
                : "Ya existe una cita programada en esa fecha y hora.",
                resultados.stream().map(Resultado::error).filter(e -> e != null).findFirst().orElseThrow().getMessage());
        List<Cita> guardadas = citas.findAll();
        assertEquals(1, guardadas.stream().filter(c -> c.getHora().equals(HORA)).count());
        Cita conservada = citas.findById(original.getId()).orElseThrow();
        assertEquals(resultados.get(1).error() == null ? HORA : LocalTime.of(8, 0), conservada.getHora());
        assertEquals(resultados.get(0).error() == null ? 2 : 1, guardadas.size());
    }

    @Test
    void altasSimultaneasEnHorariosDistintos_ambasSeConfirman() throws Exception {
        servicio.sincronizar(new CyclicBarrier(2));

        List<Resultado> resultados = simultaneas(
                () -> servicio.programar(cita(luna, HORA)),
                () -> servicio.programar(cita(luna, LocalTime.of(11, 0))));

        assertAll(
                () -> assertNull(resultados.get(0).error()),
                () -> assertNull(resultados.get(1).error()));
        assertEquals(2, citas.count());
    }

    @Test
    void cancelarVariasVeces_permiteReutilizarHorarioYConservaTodasLasCanceladas() {
        Cita primera = servicio.programar(cita(luna, HORA));
        servicio.cancelar(primera.getId());
        Cita segunda = servicio.programar(cita(sol, HORA));
        servicio.cancelar(segunda.getId());
        servicio.programar(cita(luna, HORA));

        assertEquals(3, citas.count());
        assertEquals(2, citas.findAll().stream().filter(c -> c.getEstado() == EstadoCita.CANCELADA).count());
        assertEquals(1, citas.findAll().stream().filter(c -> c.getEstado() == EstadoCita.PROGRAMADA).count());
    }

    @Test
    void citaAtendida_sigueOcupandoHorarioInclusoSiSeIntentaGuardarDirectamente() {
        Cita guardada = servicio.programar(cita(luna, HORA));
        Cita cambios = cita(luna, HORA);
        cambios.setEstado(EstadoCita.ATENDIDA);
        servicio.modificar(guardada.getId(), cambios);

        assertThrows(IllegalStateException.class, () -> servicio.programar(cita(sol, HORA)));
        assertThrows(DataIntegrityViolationException.class, () -> citas.saveAndFlush(cita(sol, HORA)));
        assertEquals(1, citas.count());
    }

    private void comprobarUnaReservaYUnConflicto(List<Resultado> resultados, String mensaje) {
        assertEquals(1, resultados.stream().filter(r -> r.error() == null).count(),
                "Solo una solicitud debe confirmar la transacción");
        Throwable error = resultados.stream().map(Resultado::error).filter(e -> e != null).findFirst().orElseThrow();
        assertInstanceOf(IllegalStateException.class, error);
        assertEquals(mensaje, error.getMessage());
    }

    private List<Resultado> simultaneas(Callable<Cita> primera, Callable<Cita> segunda) throws Exception {
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> ejecutar(primera));
            var b = executor.submit(() -> ejecutar(segunda));
            return List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS));
        } finally {
            servicio.sincronizar(null);
        }
    }

    private Resultado ejecutar(Callable<Cita> operacion) {
        try {
            operacion.call();
            return new Resultado(null);
        } catch (Exception error) {
            return new Resultado(error);
        }
    }

    private Mascota mascota(String nombre, Propietario propietario) {
        Mascota mascota = new Mascota();
        mascota.setNombre(nombre);
        mascota.setPropietario(propietario);
        return mascotas.saveAndFlush(mascota);
    }

    private Cita cita(Mascota mascota, LocalTime hora) {
        Cita cita = new Cita();
        cita.setMascota(mascota);
        cita.setFecha(FECHA);
        cita.setHora(hora);
        cita.setMotivo("Revisión");
        return cita;
    }

    private record Resultado(Throwable error) { }

    @TestConfiguration(proxyBeanMethods = false)
    static class Configuracion {
        @Bean
        @Primary
        ServicioConBarrera servicioConBarrera(RepositorioCita citas, RepositorioMascotas mascotas) {
            return new ServicioConBarrera(citas, mascotas);
        }
    }

    /** Fuerza la carrera original después de que ambas transacciones ven libre el horario. */
    static class ServicioConBarrera extends ServicioCita {
        private volatile CyclicBarrier barrera;

        ServicioConBarrera(RepositorioCita citas, RepositorioMascotas mascotas) {
            super(citas, mascotas);
        }

        public void sincronizar(CyclicBarrier barrera) {
            this.barrera = barrera;
        }

        @Override
        public boolean disponible(LocalDate fecha, LocalTime hora, Integer excluirId) {
            boolean libre = super.disponible(fecha, hora, excluirId);
            CyclicBarrier actual = barrera;
            if (actual != null) {
                try {
                    actual.await(5, TimeUnit.SECONDS);
                } catch (Exception error) {
                    throw new IllegalStateException("No se sincronizaron las solicitudes de prueba.", error);
                }
            }
            return libre;
        }
    }
}
