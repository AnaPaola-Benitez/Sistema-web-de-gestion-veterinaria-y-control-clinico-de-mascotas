package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioVacunacion;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.RegistroVacunacion;

/** Registro de dosis y límites válidos e inválidos de las fechas de refuerzo. */
@ExtendWith(MockitoExtension.class)
class ServicioVacunacionRegistroTest {

    private static final LocalDate FECHA_APLICACION = LocalDate.of(2026, 12, 14);
    private static final LocalDate FECHA_REFUERZO = LocalDate.of(2027, 1, 4);

    @Mock
    private RepositorioVacunacion repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioVacunacion servicio;

    private RegistroVacunacion registro;
    private Mascota mascotaPersistida;

    @BeforeEach
    void prepararDatos() {
        Mascota mascotaRecibida = new Mascota();
        mascotaRecibida.setId(7);
        mascotaRecibida.setNombre("Nombre recibido");

        mascotaPersistida = new Mascota();
        mascotaPersistida.setId(7);
        mascotaPersistida.setNombre("Canela");

        registro = new RegistroVacunacion();
        registro.setMascota(mascotaRecibida);
        registro.setVacuna("Rabia");
        registro.setNumeroDosis(2);
        registro.setFechaAplicacion(FECHA_APLICACION);
        registro.setFechaRefuerzo(FECHA_REFUERZO);
    }

    @Test
    void registrar_datosValidos_usaMascotaPersistidaYDevuelveRegistroGuardado() {
        prepararGuardado();

        RegistroVacunacion resultado = servicio.registrar(registro);

        assertAll(
                () -> assertSame(registro, resultado),
                () -> assertEquals(31, resultado.getId()),
                () -> assertSame(mascotaPersistida, resultado.getMascota()),
                () -> assertEquals("Rabia", resultado.getVacuna()),
                () -> assertEquals(2, resultado.getNumeroDosis()),
                () -> assertEquals(FECHA_APLICACION, resultado.getFechaAplicacion()),
                () -> assertEquals(FECHA_REFUERZO, resultado.getFechaRefuerzo()));
        verify(repositorioMascotas).findById(7);
        verify(repositorio).save(registro);
    }

    @Test
    void registrar_primeraDosis_permiteLimiteInferiorValido() {
        registro.setNumeroDosis(1);
        prepararGuardado();

        RegistroVacunacion resultado = servicio.registrar(registro);

        assertEquals(1, resultado.getNumeroDosis());
        verify(repositorio).save(registro);
    }

    @Test
    void registrar_refuerzoMismoDia_permiteFechaIgualALaAplicacion() {
        registro.setFechaRefuerzo(FECHA_APLICACION);
        prepararGuardado();

        RegistroVacunacion resultado = servicio.registrar(registro);

        assertEquals(FECHA_APLICACION, resultado.getFechaRefuerzo());
        verify(repositorio).save(registro);
    }

    @Test
    void registrar_sinFechaRefuerzo_permiteRegistro() {
        registro.setFechaRefuerzo(null);
        prepararGuardado();

        RegistroVacunacion resultado = servicio.registrar(registro);

        assertNull(resultado.getFechaRefuerzo());
        verify(repositorio).save(registro);
    }

    @Test
    void registrar_registroNulo_rechazaSinConsultarNiGuardar() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.registrar(null));

        assertEquals("Los datos de vacunación son obligatorios.", error.getMessage());
        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    @Test
    void registrar_mascotaInexistente_rechazaSinGuardar() {
        when(repositorioMascotas.findById(7)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.registrar(registro));

        assertEquals("La mascota asociada no existe.", error.getMessage());
        verify(repositorioMascotas).findById(7);
        verifyNoInteractions(repositorio);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("datosInvalidos")
    void registrar_datosInvalidos_rechazaSinConsultarNiGuardar(
            String caso, Consumer<RegistroVacunacion> invalidar, String mensajeEsperado) {
        invalidar.accept(registro);

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.registrar(registro));

        assertEquals(mensajeEsperado, error.getMessage());
        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    private static Stream<Arguments> datosInvalidos() {
        return Stream.of(
                Arguments.of("mascota ausente",
                        (Consumer<RegistroVacunacion>) r -> r.setMascota(null),
                        "Debe seleccionar una mascota válida."),
                Arguments.of("identificador de mascota cero",
                        (Consumer<RegistroVacunacion>) r -> r.getMascota().setId(0),
                        "Debe seleccionar una mascota válida."),
                Arguments.of("identificador de mascota negativo",
                        (Consumer<RegistroVacunacion>) r -> r.getMascota().setId(-1),
                        "Debe seleccionar una mascota válida."),
                Arguments.of("vacuna ausente",
                        (Consumer<RegistroVacunacion>) r -> r.setVacuna(null),
                        "El nombre de la vacuna es obligatorio."),
                Arguments.of("vacuna vacía",
                        (Consumer<RegistroVacunacion>) r -> r.setVacuna(""),
                        "El nombre de la vacuna es obligatorio."),
                Arguments.of("vacuna con espacios",
                        (Consumer<RegistroVacunacion>) r -> r.setVacuna("   "),
                        "El nombre de la vacuna es obligatorio."),
                Arguments.of("dosis cero",
                        (Consumer<RegistroVacunacion>) r -> r.setNumeroDosis(0),
                        "El número de dosis debe ser mayor a cero."),
                Arguments.of("dosis negativa",
                        (Consumer<RegistroVacunacion>) r -> r.setNumeroDosis(-1),
                        "El número de dosis debe ser mayor a cero."),
                Arguments.of("fecha de aplicación ausente",
                        (Consumer<RegistroVacunacion>) r -> r.setFechaAplicacion(null),
                        "La fecha de aplicación es obligatoria."),
                Arguments.of("refuerzo anterior a la aplicación",
                        (Consumer<RegistroVacunacion>) r ->
                                r.setFechaRefuerzo(FECHA_APLICACION.minusDays(1)),
                        "La fecha de refuerzo no puede ser anterior a la fecha de aplicación."));
    }

    private void prepararGuardado() {
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.save(registro)).thenAnswer(invocacion -> {
            RegistroVacunacion guardado = invocacion.getArgument(0);
            guardado.setId(31);
            return guardado;
        });
    }
}
