package arqui.registro_mascotas.Modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

/**
 * Entidad JPA que representa una mascota registrada en la clínica veterinaria,
 * incluyendo sus datos generales, clínicos básicos y su propietario responsable.
 */
@Entity
@Table(name = "mascotas")
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nombre;
    private int edad;

    @Column(length = 500)
    private String urlImagen;

    @ManyToOne(optional = false)
    @JoinColumn(name = "propietario_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_mascotas_propietario"))
    private Propietario propietario;

    private String especie;
    private String raza;
    private String sexo;

    @Column(nullable = false)
    @ColumnDefault("0")
    private double peso;

    /**
     * Construye una instancia vacía de mascota requerida por JPA.
     */
    public Mascota() {
    }

    /**
     * Obtiene el identificador único de la mascota.
     *
     * @return identificador numérico de la mascota
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único de la mascota.
     *
     * @param id identificador numérico a asignar
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene el nombre de la mascota.
     *
     * @return nombre de la mascota
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre de la mascota.
     *
     * @param nombre nombre a asignar
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene la edad de la mascota expresada en años.
     *
     * @return edad en años
     */
    public int getEdad() {
        return edad;
    }

    /**
     * Establece la edad de la mascota expresada en años.
     *
     * @param edad edad en años a asignar
     */
    public void setEdad(int edad) {
        this.edad = edad;
    }

    /**
     * Obtiene la dirección URL de la fotografía de la mascota.
     *
     * @return URL de la imagen o {@code null} si no tiene
     */
    public String getUrlImagen() {
        return urlImagen;
    }

    /**
     * Establece la dirección URL de la fotografía de la mascota.
     *
     * @param urlImagen URL HTTP o HTTPS de la fotografía
     */
    public void setUrlImagen(String urlImagen) {
        this.urlImagen = urlImagen;
    }

    /**
     * Obtiene el propietario registrado al que pertenece la mascota.
     *
     * @return propietario responsable
     */
    public Propietario getPropietario() {
        return propietario;
    }

    /**
     * Asigna el propietario responsable de la mascota.
     *
     * @param propietario propietario registrado a vincular
     */
    public void setPropietario(Propietario propietario) {
        this.propietario = propietario;
    }

    /**
     * Obtiene la especie animal de la mascota (por ejemplo, perro o gato).
     *
     * @return especie de la mascota
     */
    public String getEspecie() {
        return especie;
    }

    /**
     * Establece la especie animal de la mascota.
     *
     * @param especie especie a asignar
     */
    public void setEspecie(String especie) {
        this.especie = especie;
    }

    /**
     * Obtiene la raza de la mascota.
     *
     * @return raza de la mascota
     */
    public String getRaza() {
        return raza;
    }

    /**
     * Establece la raza de la mascota.
     *
     * @param raza raza a asignar
     */
    public void setRaza(String raza) {
        this.raza = raza;
    }

    /**
     * Obtiene el sexo de la mascota.
     *
     * @return sexo registrado de la mascota
     */
    public String getSexo() {
        return sexo;
    }

    /**
     * Establece el sexo de la mascota.
     *
     * @param sexo sexo a asignar
     */
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    /**
     * Obtiene el peso corporal de la mascota en kilogramos.
     *
     * @return peso en kilogramos; {@code 0} indica que aún no se ha capturado
     */
    public double getPeso() {
        return peso;
    }

    /**
     * Establece el peso corporal de la mascota en kilogramos.
     *
     * @param peso peso en kilogramos a asignar
     */
    public void setPeso(double peso) {
        this.peso = peso;
    }
}
