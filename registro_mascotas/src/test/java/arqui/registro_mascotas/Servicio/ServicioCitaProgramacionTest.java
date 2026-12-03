package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.sql.SQLException;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;

/** Programación con disponibilidad y rechazo de solicitudes inválidas. */
@ExtendWith(MockitoExtension.class)
class ServicioCitaProgramacionTest {

    @Mock
    private RepositorioCita repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioCita servicio;

    private Cita cita;
    private Mascota mascotaPersistida;

    @BeforeEach
    void prepararDatos() {
        Mascota mascotaRecibida = new Mascota();
        mascotaRecibida.setId(7);
        mascotaRecibida.setNombre("Nombre recibido");

        mascotaPersistida = new Mascota();
        mascotaPersistida.setId(7);
        mascotaPersistida.setNombre("Canela");

        cita = new Cita();
        cita.setMascota(mascotaRecibida);
        cita.setFecha(LocalDate.of(2026, 12, 14));
        cita.setHora(LocalTime.of(10, 30));
        cita.setMotivo("Consulta general");
    }

    @Test
    void programar_mascotaExistenteYHorarioLibre_guardaCitaProgramada() {
        cita.setEstado(EstadoCita.ATENDIDA);
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.existsByFechaAndHoraAndEstadoNot(
                cita.getFecha(), cita.getHora(), EstadoCita.CANCELADA)).thenReturn(false);
        when(repositorio.saveAndFlush(cita)).thenReturn(cita);

        Cita resultado = servicio.programar(cita);

        assertAll(
                () -> assertSame(cita, resultado),
                () -> assertSame(mascotaPersistida, resultado.getMascota()),
                () -> assertEquals(LocalDate.of(2026, 12, 14), resultado.getFecha()),
                () -> assertEquals(LocalTime.of(10, 30), resultado.getHora()),
                () -> assertEquals("Consulta general", resultado.getMotivo()),
                () -> assertEquals(EstadoCita.PROGRAMADA, resultado.getEstado()));
        verify(repositorio).existsByFechaAndHoraAndEstadoNot(
                cita.getFecha(), cita.getHora(), EstadoCita.CANCELADA);
        verify(repositorio).saveAndFlush(cita);
    }

    @Test
    void programar_horarioOcupado_rechazaSinGuardar() {
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        when(repositorio.existsByFechaAndHoraAndEstadoNot(
                cita.getFecha(), cita.getHora(), EstadoCita.CANCELADA)).thenReturn(true);

        IllegalStateException error = assertThrows(
                IllegalStateException.class, () -> servicio.programar(cita));

        assertEquals("Ya existe una cita programada en esa fecha y hora.", error.getMessage());
        verify(repositorio, never()).saveAndFlush(any(Cita.class));
    }

    @Test
    void programar_colisionConcurrente_devuelveConflictoDeHorario() {
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        var violacion = new ConstraintViolationException("Horario duplicado",
                new SQLException("Duplicate entry", "23000", 1062), Cita.RESTRICCION_HORARIO);
        var errorBD = new DataIntegrityViolationException("Horario duplicado", violacion);
        when(repositorio.saveAndFlush(cita)).thenThrow(errorBD);

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> servicio.programar(cita));

        assertEquals("Ya existe una cita programada en esa fecha y hora.", error.getMessage());
        assertSame(errorBD, error.getCause());
    }

    @Test
    void programar_otroErrorDeIntegridad_noLoPresentaComoHorarioOcupado() {
        when(repositorioMascotas.findById(7)).thenReturn(Optional.of(mascotaPersistida));
        var errorBD = new DataIntegrityViolationException("Otra restricción");
        when(repositorio.saveAndFlush(cita)).thenThrow(errorBD);

        assertSame(errorBD, assertThrows(DataIntegrityViolationException.class, () -> servicio.programar(cita)));
    }

    @Test
    void programar_mascotaInexistente_rechazaSinConsultarDisponibilidad() {
        when(repositorioMascotas.findById(7)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.programar(cita));

        assertEquals("La mascota seleccionada no existe.", error.getMessage());
        verify(repositorioMascotas).findById(7);
        verifyNoInteractions(repositorio);
    }

    @Test
    void programar_citaNula_rechazaSinConsultarRepositorios() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.programar(null));

        assertEquals("Los datos de la cita son obligatorios.", error.getMessage());
        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("datosInvalidos")
    void programar_datosObligatoriosInvalidos_rechazaSinConsultarNiGuardar(
            String caso, Consumer<Cita> invalidar, String mensajeEsperado) {
        invalidar.accept(cita);

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.programar(cita));

        assertEquals(mensajeEsperado, error.getMessage());
        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    private static Stream<Arguments> datosInvalidos() {
        return Stream.of(
                Arguments.of("mascota ausente",
                        (Consumer<Cita>) c -> c.setMascota(null),
                        "Debe seleccionar una mascota válida."),
                Arguments.of("identificador cero",
                        (Consumer<Cita>) c -> c.getMascota().setId(0),
                        "Debe seleccionar una mascota válida."),
                Arguments.of("identificador negativo",
                        (Consumer<Cita>) c -> c.getMascota().setId(-1),
                        "Debe seleccionar una mascota válida."),
                Arguments.of("fecha ausente",
                        (Consumer<Cita>) c -> c.setFecha(null),
                        "La fecha de la cita es obligatoria."),
                Arguments.of("hora ausente",
                        (Consumer<Cita>) c -> c.setHora(null),
                        "La hora de la cita es obligatoria."),
                Arguments.of("motivo ausente",
                        (Consumer<Cita>) c -> c.setMotivo(null),
                        "El motivo de atención es obligatorio."),
                Arguments.of("motivo vacío",
                        (Consumer<Cita>) c -> c.setMotivo(""),
                        "El motivo de atención es obligatorio."),
                Arguments.of("motivo con espacios",
                        (Consumer<Cita>) c -> c.setMotivo("   "),
                        "El motivo de atención es obligatorio."));
    }
}
