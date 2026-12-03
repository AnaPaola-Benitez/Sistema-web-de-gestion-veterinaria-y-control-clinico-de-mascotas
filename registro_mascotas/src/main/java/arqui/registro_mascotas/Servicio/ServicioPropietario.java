package arqui.registro_mascotas.Servicio;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import arqui.registro_mascotas.BD.RepositorioMascotas;
import arqui.registro_mascotas.BD.RepositorioPropietario;
import arqui.registro_mascotas.Modelo.Mascota;
import arqui.registro_mascotas.Modelo.Propietario;

/**
 * Servicio de negocio para la administración de propietarios y la consulta
 * de sus mascotas vinculadas (RF-07 a RF-10).
 */
@Service
public class ServicioPropietario {

    private final RepositorioPropietario repositorio;
    private final RepositorioMascotas repositorioMascotas;

    /**
     * Construye el servicio de propietarios con sus dependencias de persistencia.
     *
     * @param repositorio         repositorio de propietarios
     * @param repositorioMascotas repositorio de mascotas asociadas
     */
    @Autowired
    public ServicioPropietario(RepositorioPropietario repositorio,
                               RepositorioMascotas repositorioMascotas) {
        this.repositorio = repositorio;
        this.repositorioMascotas = repositorioMascotas;
    }

    /**
     * Registra un nuevo propietario tras validar sus datos de contacto y asignarle estado activo.
     *
     * @param p datos del propietario a registrar
     * @return propietario persistido con su identificador generado
     * @throws IllegalArgumentException si los datos son inválidos o el objeto ya posee un ID
     */
    @Transactional
    public Propietario registrar(Propietario p) {
        validar(p);
        if (p.getId() != 0) {
            throw new IllegalArgumentException("Un propietario nuevo no debe tener identificador.");
        }
        p.setActivo(true);
        return repositorio.save(p);
    }

    /**
     * Obtiene la lista de propietarios que se encuentran activos en el sistema.
     *
     * @return lista de propietarios activos
     */
    @Transactional(readOnly = true)
    public List<Propietario> listar() {
        return repositorio.findByActivoTrue();
    }

    /**
     * Busca un propietario por su identificador único.
     *
     * @param id identificador del propietario
     * @return propietario encontrado
     * @throws IllegalArgumentException si no existe un propietario con el ID indicado
     */
    @Transactional(readOnly = true)
    public Propietario buscar(int id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Id de propietario inexistente"));
    }

    /**
     * Actualiza los datos personales y de contacto de un propietario existente.
     *
     * @param id identificador del propietario a actualizar
     * @param p  nuevos datos del propietario
     * @return propietario actualizado en base de datos
     * @throws IllegalArgumentException si los datos son inválidos o el propietario no existe
     */
    @Transactional
    public Propietario actualizar(int id, Propietario p) {
        validar(p);
        Propietario existente = buscar(id);
        existente.setNombre(p.getNombre().trim());
        existente.setApellido(p.getApellido().trim());
        existente.setTelefono(p.getTelefono().trim());
        existente.setCorreo(p.getCorreo().trim());
        existente.setDireccion(p.getDireccion());
        return repositorio.save(existente);
    }

    /**
     * Da de baja lógica a un propietario existente sin eliminar sus registros históricos.
     *
     * @param id identificador del propietario a dar de baja
     * @throws IllegalArgumentException si el propietario no existe
     */
    @Transactional
    public void darDeBaja(int id) {
        Propietario existente = buscar(id);
        existente.darDeBaja();
        repositorio.save(existente);
    }

    /**
     * Consulta todas las mascotas registradas bajo la responsabilidad de un propietario.
     *
     * @param id identificador del propietario
     * @return lista de mascotas pertenecientes al propietario
     * @throws IllegalArgumentException si el propietario no existe
     */
    @Transactional(readOnly = true)
    public List<Mascota> consultarMascotas(int id) {
        buscar(id);
        return repositorioMascotas.findByPropietarioId(id);
    }

    /**
     * Valida los campos obligatorios del propietario y el formato de su correo electrónico.
     *
     * @param p propietario a validar
     * @throws IllegalArgumentException si falta nombre, apellido, teléfono o el correo tiene formato inválido
     */
    public void validar(Propietario p) {
        if (p == null) {
            throw new IllegalArgumentException("Los datos del propietario son obligatorios.");
        }
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del propietario es obligatorio.");
        }
        if (p.getApellido() == null || p.getApellido().isBlank()) {
            throw new IllegalArgumentException("El apellido del propietario es obligatorio.");
        }
        if (p.getTelefono() == null || p.getTelefono().isBlank()) {
            throw new IllegalArgumentException("El teléfono del propietario es obligatorio.");
        }
        if (p.getCorreo() == null || !p.getCorreo().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("El correo electrónico del propietario no es válido.");
        }
    }
}
