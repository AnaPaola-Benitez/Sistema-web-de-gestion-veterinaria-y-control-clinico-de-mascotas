package arqui.registro_mascotas.Modelo;

/**
 * Enumeración que representa los estados posibles del ciclo de vida
 * de una cita veterinaria.
 */
public enum EstadoCita {
    /** Cita agendada y pendiente de realizarse. */
    PROGRAMADA,
    /** Cita cuya consulta clínica ya fue concluida. */
    ATENDIDA,
    /** Cita anulada que libera el horario previamente reservado. */
    CANCELADA
}
