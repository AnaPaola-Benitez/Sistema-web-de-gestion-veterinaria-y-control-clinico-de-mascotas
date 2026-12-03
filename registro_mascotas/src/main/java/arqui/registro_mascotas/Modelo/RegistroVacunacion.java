package arqui.registro_mascotas.Modelo;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

/**
 * Entidad JPA que almacena la aplicación de una vacuna a una mascota
 * y la fecha programada para su próximo refuerzo.
 */
@Entity
@Table(name = "registros_vacunacion")
public class RegistroVacunacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mascota_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_vacuna_mascota"))
    private Mascota mascota;

    @Column(nullable = false, length = 120)
    private String vacuna;

    @Column(name = "numero_dosis", nullable = false)
    private int numeroDosis;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_aplicacion", nullable = false)
    private LocalDate fechaAplicacion;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_refuerzo")
    private LocalDate fechaRefuerzo;

    /**
     * Construye una instancia vacía de registro de vacunación.
     */
    public RegistroVacunacion() {
    }

    /**
     * Obtiene el identificador único del registro de vacunación.
     *
     * @return identificador numérico del registro
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único del registro de vacunación.
     *
     * @param id identificador numérico a asignar
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene la mascota a la que se le aplicó la vacuna.
     *
     * @return mascota vacunada
     */
    public Mascota getMascota() {
        return mascota;
    }

    /**
     * Establece la mascota a la que se le aplicó la vacuna.
     *
     * @param mascota mascota vacunada
     */
    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    /**
     * Obtiene el nombre del biológico o vacuna aplicada.
     *
     * @return nombre de la vacuna
     */
    public String getVacuna() {
        return vacuna;
    }

    /**
     * Establece el nombre del biológico o vacuna aplicada.
     *
     * @param vacuna nombre de la vacuna
     */
    public void setVacuna(String vacuna) {
        this.vacuna = vacuna;
    }

    /**
     * Obtiene el número consecutivo de dosis aplicada.
     *
     * @return número de dosis
     */
    public int getNumeroDosis() {
        return numeroDosis;
    }

    /**
     * Establece el número consecutivo de dosis aplicada.
     *
     * @param numeroDosis número de dosis a asignar
     */
    public void setNumeroDosis(int numeroDosis) {
        this.numeroDosis = numeroDosis;
    }

    /**
     * Obtiene la fecha en que se aplicó la dosis.
     *
     * @return fecha de aplicación
     */
    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    /**
     * Establece la fecha en que se aplicó la dosis.
     *
     * @param fechaAplicacion fecha de aplicación a asignar
     */
    public void setFechaAplicacion(LocalDate fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    /**
     * Obtiene la fecha programada para el próximo refuerzo de la vacuna.
     *
     * @return fecha de refuerzo o {@code null} si no requiere dosis posterior
     */
    public LocalDate getFechaRefuerzo() {
        return fechaRefuerzo;
    }

    /**
     * Establece la fecha programada para el próximo refuerzo de la vacuna.
     *
     * @param fechaRefuerzo fecha de refuerzo a asignar
     */
    public void setFechaRefuerzo(LocalDate fechaRefuerzo) {
        this.fechaRefuerzo = fechaRefuerzo;
    }

    /**
     * Determina si este registro cuenta con un refuerzo vencido o exigible
     * en la fecha de referencia indicada.
     *
     * @param fecha fecha de corte contra la cual se evalúa el refuerzo
     * @return {@code true} si existe fecha de refuerzo y es anterior o igual a {@code fecha}
     */
    public boolean tieneRefuerzoPendiente(LocalDate fecha) {
        return fechaRefuerzo != null && fecha != null && !fechaRefuerzo.isAfter(fecha);
    }
}
