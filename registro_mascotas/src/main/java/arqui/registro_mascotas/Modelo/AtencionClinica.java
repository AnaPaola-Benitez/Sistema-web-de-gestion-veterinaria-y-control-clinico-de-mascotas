package arqui.registro_mascotas.Modelo;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

/**
 * Entidad JPA que registra una atención clínica dentro del historial médico de una mascota.
 */
@Entity
@Table(name = "atenciones_clinicas")
public class AtencionClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mascota_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_atencion_mascota"))
    private Mascota mascota;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String diagnostico;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String tratamiento;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    /**
     * Construye una instancia vacía de atención clínica.
     */
    public AtencionClinica() {
    }

    /**
     * Obtiene el identificador único del registro de atención clínica.
     *
     * @return identificador numérico de la atención
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único del registro de atención clínica.
     *
     * @param id identificador numérico a asignar
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene la mascota a la que pertenece este registro clínico.
     *
     * @return mascota atendida
     */
    public Mascota getMascota() {
        return mascota;
    }

    /**
     * Establece la mascota a la que pertenece este registro clínico.
     *
     * @param mascota mascota atendida
     */
    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    /**
     * Obtiene la fecha en la que se realizó la atención clínica.
     *
     * @return fecha de la consulta
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Establece la fecha en la que se realizó la atención clínica.
     *
     * @param fecha fecha de la consulta
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene el diagnóstico médico emitido durante la consulta.
     *
     * @return texto del diagnóstico
     */
    public String getDiagnostico() {
        return diagnostico;
    }

    /**
     * Establece el diagnóstico médico emitido durante la consulta.
     *
     * @param diagnostico texto del diagnóstico
     */
    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    /**
     * Obtiene el tratamiento prescrito para la mascota.
     *
     * @return texto del tratamiento
     */
    public String getTratamiento() {
        return tratamiento;
    }

    /**
     * Establece el tratamiento prescrito para la mascota.
     *
     * @param tratamiento texto del tratamiento
     */
    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    /**
     * Obtiene las notas u observaciones adicionales de la atención clínica.
     *
     * @return observaciones complementarias o {@code null} si no se capturaron
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * Establece las notas u observaciones adicionales de la atención clínica.
     *
     * @param observaciones observaciones complementarias
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
