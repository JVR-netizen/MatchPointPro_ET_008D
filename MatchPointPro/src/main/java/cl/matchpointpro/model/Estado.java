package cl.matchpointpro.model;

/**
 * Estados por los que pasa un equipamiento dentro del taller, en orden:
 * Recibido → En taller → Listo para retiro → Entregado.
 * <p>
 * El orden de declaración de las constantes ES el orden del flujo.
 */
public enum Estado {

    RECIBIDO("Recibido"),
    EN_TALLER("En taller"),
    LISTO_PARA_RETIRO("Listo para retiro"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** @return texto para mostrar en la interfaz. */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** @return true si es el último estado (Entregado). */
    public boolean esFinal() {
        return this == ENTREGADO;
    }

    /**
     * @return el estado que sigue a este en el flujo.
     * @throws IllegalStateException si ya es el último estado.
     */
    public Estado siguiente() {
        if (esFinal()) {
            throw new IllegalStateException("El estado «" + etiqueta + "» es el último: no hay un estado siguiente.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
