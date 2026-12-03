package arqui.registro_mascotas.Modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA que representa a un propietario o tutor registrado en la clínica veterinaria.
 * Un propietario puede tener asociadas múltiples mascotas y admite baja lógica.
 */
@Entity
@Table(name = "propietarios")
public class Propietario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String nombre;

    private String telefono;
    private String correo;
    private String apellido;
    private String direccion;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "propietario")
    private List<Mascota> mascotas = new ArrayList<>();

    /**
     * Construye una instancia vacía de propietario con estado activo por defecto.
     */
    public Propietario() {
    }

    /**
     * Obtiene el identificador único del propietario.
     *
     * @return identificador numérico del propietario
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único del propietario.
     *
     * @param id identificador numérico a asignar
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene el nombre de pila del propietario.
     *
     * @return nombre del propietario
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre de pila del propietario.
     *
     * @param nombre nombre a asignar
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el número telefónico de contacto del propietario.
     *
     * @return teléfono registrado
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Establece el número telefónico de contacto del propietario.
     *
     * @param telefono teléfono a asignar
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Obtiene la dirección de correo electrónico del propietario.
     *
     * @return correo electrónico registrado
     */
    public String getCorreo() {
        return correo;
    }

    /**
     * Establece la dirección de correo electrónico del propietario.
     *
     * @param correo correo electrónico a asignar
     */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /**
     * Obtiene los apellidos del propietario.
     *
     * @return apellido del propietario
     */
    public String getApellido() {
        return apellido;
    }

    /**
     * Establece los apellidos del propietario.
     *
     * @param apellido apellido a asignar
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /**
     * Obtiene el domicilio registrado del propietario.
     *
     * @return dirección física del propietario
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece el domicilio del propietario.
     *
     * @param direccion dirección física a asignar
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * Indica si el propietario se encuentra activo en el catálogo.
     *
     * @return {@code true} si está activo; {@code false} si fue dado de baja lógica
     */
    public boolean isActivo() {
        return activo;
    }

    /**
     * Establece el estado de actividad del propietario.
     *
     * @param activo {@code true} para activo, {@code false} para inactivo
     */
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /**
     * Obtiene la lista de mascotas asociadas a este propietario.
     *
     * @return lista de mascotas vinculadas
     */
    public List<Mascota> getMascotas() {
        return mascotas;
    }

    /**
     * Establece la lista de mascotas asociadas a este propietario.
     *
     * @param mascotas lista de mascotas a vincular
     */
    public void setMascotas(List<Mascota> mascotas) {
        this.mascotas = mascotas;
    }

    /**
     * Aplica la baja lógica del propietario marcándolo como inactivo sin eliminar
     * su registro ni sus mascotas asociadas en la base de datos.
     */
    public void darDeBaja() {
        this.activo = false;
    }
}
