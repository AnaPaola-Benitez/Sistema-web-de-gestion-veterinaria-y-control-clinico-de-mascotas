package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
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

/** Baja lógica de propietarios, conservando sus mascotas. */
@ExtendWith(MockitoExtension.class)
class ServicioPropietarioBajaTest {

    @Mock
    private RepositorioPropietario repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioPropietario servicio;

    private Propietario propietario;
    private Mascota mascota;
    private List<Mascota> mascotas;

    @BeforeEach
    void prepararDatos() {
        propietario = new Propietario();
        propietario.setId(15);
        propietario.setNombre("Ana");
        propietario.setApellido("Benitez");
        propietario.setTelefono("9991112233");
        propietario.setCorreo("ana@example.com");
        propietario.setActivo(true);

        mascota = new Mascota();
        mascota.setId(3);
        mascota.setNombre("Luna");
        mascota.setPropietario(propietario);
        mascotas = new ArrayList<>(List.of(mascota));
        propietario.setMascotas(mascotas);
    }

    @Test
    void darDeBaja_propietarioExistenteLoDesactivaSinEliminarSusMascotas() {
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));

        servicio.darDeBaja(15);

        assertAll(
                () -> assertFalse(propietario.isActivo()),
                () -> assertEquals(15, propietario.getId()),
                () -> assertSame(mascotas, propietario.getMascotas()),
                () -> assertEquals(List.of(mascota), propietario.getMascotas()),
                () -> assertSame(propietario, mascota.getPropietario()));
        verify(repositorio).findById(15);
        verify(repositorio).save(propietario);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void darDeBaja_bajaRepetidaConservaPropietarioInactivoYMascotas() {
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));

        servicio.darDeBaja(15);
        servicio.darDeBaja(15);

        assertAll(
                () -> assertFalse(propietario.isActivo()),
                () -> assertSame(mascotas, propietario.getMascotas()),
                () -> assertEquals(List.of(mascota), propietario.getMascotas()),
                () -> assertSame(propietario, mascota.getPropietario()));
        verify(repositorio, times(2)).findById(15);
        verify(repositorio, times(2)).save(propietario);
        verifyNoMoreInteractions(repositorio);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void darDeBaja_propietarioInexistenteLanzaExcepcionSinGuardar() {
        when(repositorio.findById(15)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.darDeBaja(15));

        verify(repositorio).findById(15);
        verify(repositorio, never()).save(any(Propietario.class));
        verifyNoInteractions(repositorioMascotas);
    }
}
