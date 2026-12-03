package arqui.registro_mascotas.Servicio;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import arqui.registro_mascotas.BD.RepositorioPropietario;
import arqui.registro_mascotas.Modelo.Propietario;

/** Casos normales, límite y de error del registro de propietarios. */
@ExtendWith(MockitoExtension.class)
class ServicioPropietarioRegistroTest {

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
        propietario.setNombre("Ana");
        propietario.setApellido("Benitez");
        propietario.setTelefono("9991112233");
        propietario.setCorreo("ana@example.com");
        propietario.setDireccion("Calle 10");
    }

    @Test
    void registrar_propietarioValidoLoGuardaYActiva() {
        propietario.setActivo(false);
        when(repositorio.save(propietario)).thenReturn(propietario);

        Propietario resultado = servicio.registrar(propietario);

        assertSame(propietario, resultado);
        assertTrue(resultado.isActivo());
        verify(repositorio).save(propietario);
        verifyNoInteractions(repositorioMascotas);
    }

    @Test
    void registrar_datosNulosLanzanExcepcionSinGuardar() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(null));

        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    @ParameterizedTest(name = "{0} con valor \"{1}\"")
    @MethodSource("datosInvalidos")
    void registrar_datosInvalidosLanzanExcepcionSinGuardar(String campo, String valor) {
        switch (campo) {
            case "nombre":
                propietario.setNombre(valor);
                break;
            case "apellido":
                propietario.setApellido(valor);
                break;
            case "telefono":
                propietario.setTelefono(valor);
                break;
            case "correo":
                propietario.setCorreo(valor);
                break;
            default:
                throw new IllegalArgumentException("Campo de prueba desconocido: " + campo);
        }

        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(propietario));

        verifyNoInteractions(repositorio, repositorioMascotas);
    }

    private static Stream<Arguments> datosInvalidos() {
        return Stream.of(
                Arguments.of("nombre", null),
                Arguments.of("nombre", "   "),
                Arguments.of("apellido", null),
                Arguments.of("apellido", "   "),
                Arguments.of("telefono", null),
                Arguments.of("telefono", "   "),
                Arguments.of("correo", null),
                Arguments.of("correo", ""),
                Arguments.of("correo", "correo-invalido"));
    }

    @Test
    void registrar_propietarioConIdentificadorLanzaExcepcionSinGuardar() {
        propietario.setId(7);

        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(propietario));

        verifyNoInteractions(repositorio, repositorioMascotas);
    }
}
