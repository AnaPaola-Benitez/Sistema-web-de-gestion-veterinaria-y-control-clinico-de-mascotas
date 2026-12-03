package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

/** Actualización de datos, identidad y asociaciones de propietarios. */
@ExtendWith(MockitoExtension.class)
class ServicioPropietarioActualizacionTest {

    @Mock
    private RepositorioPropietario repositorio;

    @Mock
    private RepositorioMascotas repositorioMascotas;

    @InjectMocks
    private ServicioPropietario servicio;

    private Propietario propietario;
    private Propietario cambios;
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
        propietario.setDireccion("Calle 10");

        mascota = new Mascota();
        mascota.setId(3);
        mascota.setNombre("Luna");
        mascota.setPropietario(propietario);
        mascotas = new ArrayList<>(List.of(mascota));
        propietario.setMascotas(mascotas);

        cambios = new Propietario();
        cambios.setId(99);
        cambios.setNombre("  Astrid  ");
        cambios.setApellido("  Osorno  ");
        cambios.setTelefono("  9994445566  ");
        cambios.setCorreo("astrid@example.com");
        cambios.setDireccion("Calle 20");
    }

    @Test
    void actualizar_datosValidosNormalizanEspaciosYConservanIdentidadYMascotas() {
        propietario.setActivo(false);
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));
        when(repositorio.save(propietario)).thenReturn(propietario);

        Propietario resultado = servicio.actualizar(15, cambios);

        assertAll(
                () -> assertSame(propietario, resultado),
                () -> assertEquals(15, resultado.getId()),
                () -> assertEquals("Astrid", resultado.getNombre()),
                () -> assertEquals("Osorno", resultado.getApellido()),
                () -> assertEquals("9994445566", resultado.getTelefono()),
                () -> assertEquals("astrid@example.com", resultado.getCorreo()),
                () -> assertEquals("Calle 20", resultado.getDireccion()),
                () -> assertFalse(resultado.isActivo()),
                () -> assertSame(mascotas, resultado.getMascotas()),
                () -> assertEquals(List.of(mascota), resultado.getMascotas()),
                () -> assertSame(propietario, mascota.getPropietario()));
        verify(repositorio).save(propietario);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void actualizar_direccionOpcionalPermiteGuardarValorNulo() {
        cambios.setDireccion(null);
        when(repositorio.findById(15)).thenReturn(Optional.of(propietario));
        when(repositorio.save(propietario)).thenReturn(propietario);

        Propietario resultado = servicio.actualizar(15, cambios);

        assertNull(resultado.getDireccion());
        verify(repositorio).save(propietario);
    }

    @Test
    void actualizar_propietarioInexistenteLanzaExcepcionSinGuardar() {
        when(repositorio.findById(15)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.actualizar(15, cambios));

        verify(repositorio).findById(15);
        verify(repositorio, never()).save(any(Propietario.class));
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void actualizar_datosInvalidosNoModificanPropietarioNiGuardan() {
        cambios.setCorreo("correo-invalido");

        assertThrows(IllegalArgumentException.class, () -> servicio.actualizar(15, cambios));

        assertAll(
                () -> assertEquals(15, propietario.getId()),
                () -> assertEquals("Ana", propietario.getNombre()),
                () -> assertEquals("Benitez", propietario.getApellido()),
                () -> assertEquals("9991112233", propietario.getTelefono()),
                () -> assertEquals("ana@example.com", propietario.getCorreo()),
                () -> assertEquals("Calle 10", propietario.getDireccion()),
                () -> assertSame(mascotas, propietario.getMascotas()),
                () -> assertSame(propietario, mascota.getPropietario()));
        verifyNoInteractions(repositorio, repositorioMascotas);
    }
}
