package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioVacunacion;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.RegistroVacunacion;

/** Consulta de vacunas por mascota; el ordenamiento JPA no se ejecuta con mocks. */
@ExtendWith(MockitoExtension.class)
class ServicioVacunacionConsultaTest {

    private static final int ID_MASCOTA = 7;

    @Mock
    private RepositorioVacunacion repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioVacunacion servicio;

    private RegistroVacunacion reciente;
    private RegistroVacunacion anterior;
    private Mascota mascota;

    @BeforeEach
    void prepararDatos() {
        mascota = new Mascota();
        mascota.setId(ID_MASCOTA);
        mascota.setNombre("Canela");

        reciente = crearRegistro(31, LocalDate.of(2026, 12, 14));
        anterior = crearRegistro(30, LocalDate.of(2026, 11, 14));
    }

    @Test
    void consultar_mascotaExistente_solicitaConsultaDescendenteYDevuelveRespuesta() {
        List<RegistroVacunacion> respuesta = List.of(reciente, anterior);
        when(repositorioMascotas.existsById(ID_MASCOTA)).thenReturn(true);
        when(repositorio.findByMascotaIdOrderByFechaAplicacionDesc(ID_MASCOTA))
                .thenReturn(respuesta);

        List<RegistroVacunacion> resultado = servicio.consultar(ID_MASCOTA);

        assertIterableEquals(respuesta, resultado);
        verify(repositorioMascotas).existsById(ID_MASCOTA);
        verify(repositorio).findByMascotaIdOrderByFechaAplicacionDesc(ID_MASCOTA);
        verifyNoMoreInteractions(repositorio);
    }

    @Test
    void consultar_mascotaSinVacunaciones_devuelveListaVacia() {
        when(repositorioMascotas.existsById(ID_MASCOTA)).thenReturn(true);
        when(repositorio.findByMascotaIdOrderByFechaAplicacionDesc(ID_MASCOTA))
                .thenReturn(List.of());

        List<RegistroVacunacion> resultado = servicio.consultar(ID_MASCOTA);

        assertTrue(resultado.isEmpty());
        verify(repositorioMascotas).existsById(ID_MASCOTA);
        verify(repositorio).findByMascotaIdOrderByFechaAplicacionDesc(ID_MASCOTA);
        verifyNoMoreInteractions(repositorio);
    }

    @Test
    void consultar_mascotaInexistente_rechazaSinConsultarVacunaciones() {
        when(repositorioMascotas.existsById(ID_MASCOTA)).thenReturn(false);

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> servicio.consultar(ID_MASCOTA));

        assertEquals("Id de mascota inexistente", error.getMessage());
        verify(repositorioMascotas).existsById(ID_MASCOTA);
        verifyNoInteractions(repositorio);
    }

    private RegistroVacunacion crearRegistro(int id, LocalDate fechaAplicacion) {
        RegistroVacunacion registro = new RegistroVacunacion();
        registro.setId(id);
        registro.setMascota(mascota);
        registro.setVacuna("Rabia");
        registro.setNumeroDosis(1);
        registro.setFechaAplicacion(fechaAplicacion);
        registro.setFechaRefuerzo(fechaAplicacion.plusDays(21));
        return registro;
    }
}
