package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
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

import arqui.registro_mascotas.BD.RepositorioHistorialMedico;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.AtencionClinica;
import arqui.registro_mascotas.Modelo.Mascota;

/** Registro de atenciones con datos válidos, valores opcionales y errores. */
@ExtendWith(MockitoExtension.class)
class ServicioHistorialMedicoRegistroTest {

    @Mock
    private RepositorioHistorialMedico repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioHistorialMedico servicio;

    private AtencionClinica atencion;
    private Mascota mascotaPersistida;

    @BeforeEach
    void prepararDatos() {
        Mascota mascotaSeleccionada = new Mascota();
        mascotaSeleccionada.setId(8);

        mascotaPersistida = new Mascota();
        mascotaPersistida.setId(8);
        mascotaPersistida.setNombre("Luna");

        atencion = new AtencionClinica();
        atencion.setMascota(mascotaSeleccionada);
        atencion.setFecha(LocalDate.of(2026, 11, 12));
        atencion.setDiagnostico("Dermatitis");
        atencion.setTratamiento("Aplicar tratamiento tópico durante siete días");
        atencion.setObservaciones("Revisar evolución en una semana");
    }

    @Test
    void registrar_datosValidosConservaInformacionYUsaMascotaPersistida() {
        when(repositorioMascotas.findById(8)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.save(atencion)).thenAnswer(invocacion -> {
            AtencionClinica guardada = invocacion.getArgument(0);
            guardada.setId(31);
            return guardada;
        });

        AtencionClinica resultado = servicio.registrar(atencion);

        assertAll(
                () -> assertSame(atencion, resultado),
                () -> assertEquals(31, resultado.getId()),
                () -> assertSame(mascotaPersistida, resultado.getMascota()),
                () -> assertEquals(LocalDate.of(2026, 11, 12), resultado.getFecha()),
                () -> assertEquals("Dermatitis", resultado.getDiagnostico()),
                () -> assertEquals(
                        "Aplicar tratamiento tópico durante siete días",
                        resultado.getTratamiento()),
                () -> assertEquals(
                        "Revisar evolución en una semana",
                        resultado.getObservaciones()));
        verify(repositorioMascotas).findById(8);
        verify(repositorio).save(atencion);
    }

    @Test
    void registrar_sinFechaNiObservacionesAsignaFechaActualYGuarda() {
        atencion.setFecha(null);
        atencion.setObservaciones(null);
        when(repositorioMascotas.findById(8)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.save(atencion)).thenReturn(atencion);
        LocalDate antes = LocalDate.now();

        AtencionClinica resultado = servicio.registrar(atencion);

        LocalDate despues = LocalDate.now();
        assertSame(atencion, resultado);
        assertNotNull(resultado.getFecha());
        // El intervalo evita que un cambio de día vuelva inestable esta prueba.
        assertFalse(resultado.getFecha().isBefore(antes));
        assertFalse(resultado.getFecha().isAfter(despues));
        assertNull(resultado.getObservaciones());
        verify(repositorio).save(atencion);
    }

    @ParameterizedTest(name = "{0} con valor \"{1}\"")
    @MethodSource("datosClinicosInvalidos")
    void registrar_datosClinicosInvalidosNoConsultanNiGuardan(String campo, String valor) {
        if ("diagnostico".equals(campo)) {
            atencion.setDiagnostico(valor);
        } else {
            atencion.setTratamiento(valor);
        }

        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(atencion));

        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    private static Stream<Arguments> datosClinicosInvalidos() {
        return Stream.of(
                Arguments.of("diagnostico", null),
                Arguments.of("diagnostico", ""),
                Arguments.of("diagnostico", "   "),
                Arguments.of("tratamiento", null),
                Arguments.of("tratamiento", ""),
                Arguments.of("tratamiento", "   "));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mascotasInvalidas")
    void registrar_mascotaInvalidaNoConsultaNiGuarda(String caso, Integer mascotaId) {
        if (mascotaId == null) {
            atencion.setMascota(null);
        } else {
            atencion.getMascota().setId(mascotaId);
        }

        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(atencion));

        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    private static Stream<Arguments> mascotasInvalidas() {
        return Stream.of(
                Arguments.of("sin mascota", null),
                Arguments.of("identificador cero", 0),
                Arguments.of("identificador negativo", -1));
    }

    @Test
    void registrar_atencionNulaNoConsultaNiGuarda() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(null));

        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    @Test
    void registrar_mascotaInexistenteNoGuardaAtencion() {
        when(repositorioMascotas.findById(8)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(atencion));

        verify(repositorioMascotas).findById(8);
        verifyNoInteractions(repositorio);
    }
}
