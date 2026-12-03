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
 * Gestiona la administración de propietarios y la consulta de sus mascotas asociadas (RF-07 a RF-10).
 */
@Service
public class ServicioPropietario {

    private final RepositorioPropietario repositorio;
    private final RepositorioMascotas repositorioMascotas;

    @Autowired
    public ServicioPropietario(RepositorioPropietario repositorio,
                               RepositorioMascotas repositorioMascotas) {
        this.repositorio = repositorio;
        this.repositorioMascotas = repositorioMascotas;
    }

    public ServicioPropietario(RepositorioPropietario repositorio) {
        this(repositorio, null);
    }

    @Transactional
    public Propietario registrar(Propietario p) {
        validar(p);
        if (p.getId() != 0) {
            throw new IllegalArgumentException("Un propietario nuevo no debe tener identificador.");
        }
        p.setActivo(true);
        return repositorio.save(p);
    }

    @Transactional(readOnly = true)
    public List<Propietario> listar() {
        return repositorio.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public Propietario buscar(int id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Id de propietario inexistente"));
    }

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

    @Transactional
    public void darDeBaja(int id) {
        Propietario existente = buscar(id);
        existente.darDeBaja();
        repositorio.save(existente);
    }

    @Transactional(readOnly = true)
    public List<Mascota> consultarMascotas(int id) {
        buscar(id);
        if (repositorioMascotas == null) {
            return List.of();
        }
        return repositorioMascotas.findByPropietarioId(id);
    }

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
