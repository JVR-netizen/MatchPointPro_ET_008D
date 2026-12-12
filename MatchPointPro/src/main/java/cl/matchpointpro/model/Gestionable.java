package cl.matchpointpro.model;

/**
 * Comportamiento común que comparten todos los tipos de equipamiento del taller.
 */
public interface Gestionable {

    /** @return costo estimado del servicio, en pesos chilenos (CLP). */
    double calcularCostoServicio();

    /** @return true si el código de serie cumple el formato exigido por el tipo. */
    boolean validarCodigoSerie();

    /**
     * Pasa el elemento al estado siguiente del flujo.
     *
     * @throws IllegalStateException si el elemento ya está en el último estado.
     */
    void avanzarEstado();
}
