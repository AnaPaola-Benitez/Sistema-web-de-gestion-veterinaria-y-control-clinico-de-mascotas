package arqui.registro_mascotas.Modelo;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad JPA que modela una cita veterinaria programada para una mascota registrada.
 */
@Entity
@Table(name = "citas", uniqueConstraints = @UniqueConstraint(
        name = Cita.RESTRICCION_HORARIO,
        columnNames = {"fecha", "hora", "horario_ocupado"}))
public class Cita {

    /** Nombre de la restricción que impide reservar dos veces un horario activo. */
    public static final String RESTRICCION_HORARIO = "uk_citas_horario_activo";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mascota_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cita_mascota"))
    private Mascota mascota;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate fecha;

    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    @Column(nullable = false)
    private LocalTime hora;

    @Column(nullable = false, length = 250)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCita estado = EstadoCita.PROGRAMADA;

    // La base de datos recalcula este valor al insertar, modificar o cancelar.
    // Los NULL permiten conservar varias canceladas y volver a ocupar el horario.
    @Column(name = "horario_ocupado", insertable = false, updatable = false,
            columnDefinition = "integer generated always as (case when estado = 'CANCELADA' then null else 1 end)")
    private Integer horarioOcupado;

    /**
     * Construye una cita veterinaria vacía con estado inicial {@link EstadoCita#PROGRAMADA}.
     */
    public Cita() {
    }

    /**
     * Obtiene el identificador único de la cita.
     *
     * @return identificador numérico de la cita
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único de la cita.
     *
     * @param id identificador numérico a asignar
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Obtiene la mascota asociada a la cita.
     *
     * @return mascota que recibirá la atención
     */
    public Mascota getMascota() {
        return mascota;
    }

    /**
     * Establece la mascota asociada a la cita.
     *
     * @param mascota mascota a vincular
     */
    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }

    /**
     * Obtiene la fecha programada para la cita.
     *
     * @return fecha de la cita
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Establece la fecha programada para la cita.
     *
     * @param fecha fecha a asignar
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene la hora programada para la cita.
     *
     * @return hora de la cita
     */
    public LocalTime getHora() {
        return hora;
    }

    /**
     * Establece la hora programada para la cita.
     *
     * @param hora hora a asignar
     */
    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    /**
     * Obtiene el motivo de consulta o atención de la cita.
     *
     * @return descripción del motivo de la cita
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Establece el motivo de consulta o atención de la cita.
     *
     * @param motivo motivo a asignar
     */
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    /**
     * Obtiene el estado actual de la cita.
     *
     * @return estado de la cita
     */
    public EstadoCita getEstado() {
        return estado;
    }

    /**
     * Establece el estado actual de la cita.
     *
     * @param estado nuevo estado de la cita
     */
    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    /**
     * Cambia el estado de la cita a {@link EstadoCita#CANCELADA}.
     */
    public void cancelar() {
        this.estado = EstadoCita.CANCELADA;
    }
}
