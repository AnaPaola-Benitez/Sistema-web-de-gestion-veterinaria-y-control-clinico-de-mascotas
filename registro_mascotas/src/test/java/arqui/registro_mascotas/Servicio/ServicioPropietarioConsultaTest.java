package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioPropietario;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.Propietario;

/** Consulta de propietarios activos y de sus mascotas asociadas. */
@ExtendWith(MockitoExtension.class)
class ServicioPropietarioConsultaTest {

    @Mock
    private RepositorioPropietario repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioPropietario servicio;

    private Propietario propietario;

    @BeforeEach
    void prepararDatos() {
        propietario = new Propietario();
        propietario.setId(15);
        propietario.setNombre("Ana");
        propietario.setApellido("Benitez");
        propietario.setTelefono("9991112233");
        propietario.setCorreo("ana@example.com");
        propietario.setActivo(true);
    }

    @Test
    void listar_delegaConsultaDePropietariosActivos() {
        List<Propietario> activos = List.of(propietario);
        when(repositorio.findByActivoTrue()).thenReturn(activos);

        List<Propietario> resultado = servicio.listar();

        assertSame(activos, resultado);
        verify(repositorio).findByActivoTrue();
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void listar_sinPropietariosActivosDevuelveListaVacia() {
        when(repositorio.findByActivoTrue()).thenReturn(List.of());

        List<Propietario> resultado = servicio.listar();

        assertTrue(resultado.isEmpty());
        verify(repositorio).findByActivoTrue();
    }

    @Test
    void buscar_identificadorExistenteDevuelvePropietario() {
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));

        Propietario resultado = servicio.buscar(15);

        assertSame(propietario, resultado);
        verify(repositorio).findById(15);
    }

    @Test
    void buscar_identificadorInexistenteLanzaExcepcion() {
        when(repositorio.findById(15)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.buscar(15));

        verify(repositorio).findById(15);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void consultarMascotas_propietarioExistenteDevuelveSusMascotas() {
        Mascota mascota = new Mascota();
        mascota.setId(3);
        mascota.setNombre("Luna");
        mascota.setPropietario(propietario);
        List<Mascota> mascotas = List.of(mascota);
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));
        when(repositorioMascotas.findByPropietarioId(15)).thenReturn(mascotas);

        List<Mascota> resultado = servicio.consultarMascotas(15);

        assertSame(mascotas, resultado);
        verify(repositorio).findById(15);
        verify(repositorioMascotas).findByPropietarioId(15);
    }

    @Test
    void consultarMascotas_propietarioSinMascotasDevuelveListaVacia() {
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));
        when(repositorioMascotas.findByPropietarioId(15)).thenReturn(List.of());

        List<Mascota> resultado = servicio.consultarMascotas(15);

        assertTrue(resultado.isEmpty());
        verify(repositorio).findById(15);
        verify(repositorioMascotas).findByPropietarioId(15);
    }

    @Test
    void consultarMascotas_propietarioInexistenteNoConsultaMascotas() {
        when(repositorio.findById(15)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.consultarMascotas(15));

        verify(repositorio).findById(15);
        verifyNoInteractions(repositorioMascotas);
    }
}
