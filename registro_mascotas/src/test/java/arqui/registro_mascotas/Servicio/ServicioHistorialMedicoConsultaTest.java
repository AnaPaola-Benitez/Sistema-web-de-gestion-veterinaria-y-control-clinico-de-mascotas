package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioHistorialMedico;
import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.Modelo.AtencionClinica;
import arqui.registro_mascotas.Modelo.Mascota;

/** Consulta del historial; se comprueban llamadas, no el ordenamiento SQL. */
@ExtendWith(MockitoExtension.class)
class ServicioHistorialMedicoConsultaTest {

    @Mock
    private RepositorioHistorialMedico repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioHistorialMedico servicio;

    private Mascota mascota;

    @BeforeEach
    void prepararDatos() {
        mascota = new Mascota();
        mascota.setId(8);
        mascota.setNombre("Luna");
    }

    @Test
    void consultar_mascotaExistenteDevuelveHistorialConsultado() {
        AtencionClinica atencionReciente = new AtencionClinica();
        atencionReciente.setId(31);
        atencionReciente.setMascota(mascota);
        atencionReciente.setFecha(LocalDate.of(2026, 11, 12));
        atencionReciente.setDiagnostico("Dermatitis");
        atencionReciente.setTratamiento("Tratamiento tópico");

        AtencionClinica atencionAnterior = new AtencionClinica();
        atencionAnterior.setId(25);
        atencionAnterior.setMascota(mascota);
        atencionAnterior.setFecha(LocalDate.of(2026, 10, 10));
        atencionAnterior.setDiagnostico("Revisión general");
        atencionAnterior.setTratamiento("Seguimiento habitual");

        List<AtencionClinica> historial = List.of(atencionReciente, atencionAnterior);
        when(repositorioMascotas.existsById(8)).thenReturn(true);
        when(repositorio.findByMascotaIdOrderByFechaDesc(8)).thenReturn(historial);

        List<AtencionClinica> resultado = servicio.consultar(8);

        assertSame(historial, resultado);
        verify(repositorioMascotas).existsById(8);
        verify(repositorio).findByMascotaIdOrderByFechaDesc(8);
    }

    @Test
    void consultar_mascotaSinAtencionesDevuelveListaVacia() {
        when(repositorioMascotas.existsById(8)).thenReturn(true);
        when(repositorio.findByMascotaIdOrderByFechaDesc(8)).thenReturn(List.of());

        List<AtencionClinica> resultado = servicio.consultar(8);

        assertTrue(resultado.isEmpty());
        verify(repositorioMascotas).existsById(8);
        verify(repositorio).findByMascotaIdOrderByFechaDesc(8);
    }

    @Test
    void consultar_mascotaInexistenteNoConsultaHistorial() {
        when(repositorioMascotas.existsById(8)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> servicio.consultar(8));

        verify(repositorioMascotas).existsById(8);
        verifyNoInteractions(repositorio);
    }
}
