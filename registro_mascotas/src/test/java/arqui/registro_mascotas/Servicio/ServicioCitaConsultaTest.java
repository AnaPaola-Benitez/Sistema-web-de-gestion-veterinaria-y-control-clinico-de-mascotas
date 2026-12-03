package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioCita;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.Cita;
import arqui.registro_mascotas.Modelo.EstadoCita;
import arqui.registro_mascotas.Modelo.Mascota;

/** Consultas y disponibilidad; se comprueban llamadas, no consultas SQL reales. */
@ExtendWith(MockitoExtension.class)
class ServicioCitaConsultaTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 14);
    private static final LocalTime HORA = LocalTime.of(10, 30);

    @Mock
    private RepositorioCita repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioCita servicio;

    private Cita primera;
    private Cita segunda;
    private Mascota mascota;

    @BeforeEach
    void prepararDatos() {
        mascota = new Mascota();
        mascota.setId(7);
        mascota.setNombre("Canela");
        primera = crearCita(25, FECHA, HORA);
        segunda = crearCita(26, FECHA.plusDays(1), HORA);
    }

    @Test
    void listar_conRegistros_solicitaConsultaOrdenadaYDevuelveRespuesta() {
        List<Cita> respuesta = List.of(primera, segunda);
        when(repositorio.findAllByOrderByFechaAscHoraAsc()).thenReturn(respuesta);

        List<Cita> resultado = servicio.listar();

        assertIterableEquals(respuesta, resultado);
        verify(repositorio).findAllByOrderByFechaAscHoraAsc();
        verifyNoMoreInteractions(repositorio);
    }

    @Test
    void listar_sinRegistros_devuelveListaVacia() {
        when(repositorio.findAllByOrderByFechaAscHoraAsc()).thenReturn(List.of());

        List<Cita> resultado = servicio.listar();

        assertTrue(resultado.isEmpty());
        verify(repositorio).findAllByOrderByFechaAscHoraAsc();
    }

    @Test
    void buscar_idExistente_devuelveCitaEncontrada() {
        when(repositorio.findById(25)).thenReturn(Optional.of(primera));

        Cita resultado = servicio.buscar(25);

        assertSame(primera, resultado);
        verify(repositorio).findById(25);
    }

    @Test
    void buscar_idInexistente_lanzaErrorSinEscribir() {
        when(repositorio.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.buscar(99));

        assertEquals("Id de cita inexistente", error.getMessage());
        verify(repositorio).findById(99);
        verifyNoMoreInteractions(repositorio);
    }

    @Test
    void proximas_fechaFija_consultaDesdeFechaSoloProgramadas() {
        List<Cita> respuesta = List.of(primera, segunda);
        when(repositorio.findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                FECHA, EstadoCita.PROGRAMADA)).thenReturn(respuesta);

        List<Cita> resultado = servicio.proximas(FECHA);

        assertIterableEquals(respuesta, resultado);
        verify(repositorio).findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                FECHA, EstadoCita.PROGRAMADA);
        verifyNoMoreInteractions(repositorio);
    }

    @Test
    void proximas_sinCoincidencias_devuelveListaVacia() {
        LocalDate fechaConsulta = FECHA.plusDays(30);
        when(repositorio.findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                fechaConsulta, EstadoCita.PROGRAMADA)).thenReturn(List.of());

        List<Cita> resultado = servicio.proximas(fechaConsulta);

        assertTrue(resultado.isEmpty());
        verify(repositorio).findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                fechaConsulta, EstadoCita.PROGRAMADA);
    }

    @Test
    void proximas_fechaNula_consultaDesdeHoySoloProgramadas() {
        when(repositorio.findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                any(LocalDate.class), eq(EstadoCita.PROGRAMADA))).thenReturn(List.of());
        LocalDate fechaAntes = LocalDate.now();

        List<Cita> resultado = servicio.proximas(null);

        LocalDate fechaDespues = LocalDate.now();
        ArgumentCaptor<LocalDate> fechaCapturada = ArgumentCaptor.forClass(LocalDate.class);
        verify(repositorio).findByFechaGreaterThanEqualAndEstadoOrderByFechaAscHoraAsc(
                fechaCapturada.capture(), eq(EstadoCita.PROGRAMADA));
        assertTrue(resultado.isEmpty());
        assertTrue(!fechaCapturada.getValue().isBefore(fechaAntes)
                && !fechaCapturada.getValue().isAfter(fechaDespues));
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @ParameterizedTest(name = "ocupado={0}, disponible={1}")
    @CsvSource({"false, true", "true, false"})
    void disponible_sinExcluirId_consultaHorarioExcluyendoCanceladas(
            boolean ocupado, boolean disponibilidadEsperada) {
        when(repositorio.existsByFechaAndHoraAndEstadoNot(
                FECHA, HORA, EstadoCita.CANCELADA)).thenReturn(ocupado);

        boolean resultado = servicio.disponible(FECHA, HORA, null);

        assertEquals(disponibilidadEsperada, resultado);
        verify(repositorio).existsByFechaAndHoraAndEstadoNot(
                FECHA, HORA, EstadoCita.CANCELADA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @ParameterizedTest(name = "ocupado={0}, disponible={1}")
    @CsvSource({"false, true", "true, false"})
    void disponible_excluyendoCita_consultaHorarioConIdExcluido(
            boolean ocupado, boolean disponibilidadEsperada) {
        when(repositorio.existsByFechaAndHoraAndEstadoNotAndIdNot(
                FECHA, HORA, EstadoCita.CANCELADA, 25)).thenReturn(ocupado);

        boolean resultado = servicio.disponible(FECHA, HORA, 25);

        assertEquals(disponibilidadEsperada, resultado);
        verify(repositorio).existsByFechaAndHoraAndEstadoNotAndIdNot(
                FECHA, HORA, EstadoCita.CANCELADA, 25);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    private Cita crearCita(int id, LocalDate fecha, LocalTime hora) {
        Cita cita = new Cita();
        cita.setId(id);
        cita.setMascota(mascota);
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setMotivo("Consulta general");
        cita.setEstado(EstadoCita.PROGRAMADA);
        return cita;
    }
}
