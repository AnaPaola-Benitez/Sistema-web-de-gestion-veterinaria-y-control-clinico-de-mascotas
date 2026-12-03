package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioVacunacion;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.RegistroVacunacion;

/** Consulta de refuerzos; se verifican los argumentos, no el filtrado SQL. */
@ExtendWith(MockitoExtension.class)
class ServicioVacunacionPendientesTest {

    private static final LocalDate FECHA_CONSULTA = LocalDate.of(2026, 12, 14);

    @Mock
    private RepositorioVacunacion repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioVacunacion servicio;

    private RegistroVacunacion refuerzoAnterior;
    private RegistroVacunacion refuerzoMismoDia;
    private Mascota mascota;

    @BeforeEach
    void prepararDatos() {
        mascota = new Mascota();
        mascota.setId(7);
        mascota.setNombre("Canela");

        refuerzoAnterior = crearRegistro(30, FECHA_CONSULTA.minusDays(1));
        refuerzoMismoDia = crearRegistro(31, FECHA_CONSULTA);
    }

    @Test
    void pendientes_fechaExplicita_consultaHastaFechaYDevuelveRespuesta() {
        List<RegistroVacunacion> respuesta = List.of(refuerzoAnterior, refuerzoMismoDia);
        when(repositorio.findByFechaRefuerzoLessThanEqual(FECHA_CONSULTA))
                .thenReturn(respuesta);

        List<RegistroVacunacion> resultado = servicio.pendientes(FECHA_CONSULTA);

        assertIterableEquals(respuesta, resultado);
        verify(repositorio).findByFechaRefuerzoLessThanEqual(FECHA_CONSULTA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void pendientes_sinCoincidencias_devuelveListaVacia() {
        when(repositorio.findByFechaRefuerzoLessThanEqual(FECHA_CONSULTA))
                .thenReturn(List.of());

        List<RegistroVacunacion> resultado = servicio.pendientes(FECHA_CONSULTA);

        assertTrue(resultado.isEmpty());
        verify(repositorio).findByFechaRefuerzoLessThanEqual(FECHA_CONSULTA);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void pendientes_fechaNoIndicada_consultaConFechaActual() {
        LocalDate fechaAntes = LocalDate.now();
        List<RegistroVacunacion> respuesta = List.of(
                crearRegistro(32, fechaAntes.minusDays(1)));
        when(repositorio.findByFechaRefuerzoLessThanEqual(any(LocalDate.class)))
                .thenReturn(respuesta);

        List<RegistroVacunacion> resultado = servicio.pendientes(null);

        LocalDate fechaDespues = LocalDate.now();
        ArgumentCaptor<LocalDate> fechaCapturada = ArgumentCaptor.forClass(LocalDate.class);
        verify(repositorio).findByFechaRefuerzoLessThanEqual(fechaCapturada.capture());
        LocalDate fechaUsada = fechaCapturada.getValue();

        assertNotNull(fechaUsada);
        // El intervalo incluye ambos días si la llamada cruza la medianoche.
        assertAll(
                () -> assertFalse(fechaUsada.isBefore(fechaAntes)),
                () -> assertFalse(fechaUsada.isAfter(fechaDespues)),
                () -> assertIterableEquals(respuesta, resultado));
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    private RegistroVacunacion crearRegistro(int id, LocalDate fechaRefuerzo) {
        RegistroVacunacion registro = new RegistroVacunacion();
        registro.setId(id);
        registro.setMascota(mascota);
        registro.setVacuna("Rabia");
        registro.setNumeroDosis(1);
        registro.setFechaAplicacion(fechaRefuerzo.minusDays(21));
        registro.setFechaRefuerzo(fechaRefuerzo);
        return registro;
    }
}
