package cl.matchpointpro.model;

import java.time.Year;

/**
 * Datos comunes de todo el equipamiento de tenis que ingresa al taller.
 * <p>
 * El identificador (id) vale 0 mientras el artículo no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Equipamiento implements Gestionable {

    public static final int ANIO_MINIMO = 2000;
    public static final double PESO_MAXIMO_GRAMOS = 400;

    private int id;
    private String codigoSerie;
    private String marca;
    private String modelo;
    private int anioLanzamiento;
    private double pesoGramos;
    private Estado estado = Estado.RECIBIDO;
    private int idJugador;

    protected Equipamiento(String codigoSerie, String marca, String modelo,
                           int anioLanzamiento, double pesoGramos, int idJugador) {
        setCodigoSerie(codigoSerie);
        setMarca(marca);
        setModelo(modelo);
        setAnioLanzamiento(anioLanzamiento);
        setPesoGramos(pesoGramos);
        setIdJugador(idJugador);
    }

    // ------------------------------------------------------------ datos comunes

    /** @return identificador (0 si aún no ha sido almacenado). */
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoSerie() {
        return codigoSerie;
    }

    /** El código se guarda en mayúsculas y debe cumplir el formato del tipo. */
    public void setCodigoSerie(String codigoSerie) {
        if (codigoSerie == null || codigoSerie.isBlank()) {
            throw new IllegalArgumentException("El código de serie no puede estar vacío.");
        }
        String normalizado = codigoSerie.trim().toUpperCase();
        if (!normalizado.matches(getPatronCodigo())) {
            throw new IllegalArgumentException("El código de serie de " + getTipo().toLowerCase()
                    + " debe tener " + getDescripcionCodigo() + ".");
        }
        this.codigoSerie = normalizado;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    /** Entre 2000 y el año actual. */
    public void setAnioLanzamiento(int anioLanzamiento) {
        int anioActual = Year.now().getValue();
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > anioActual) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre "
                    + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    /** @return peso sin encordar, en gramos. */
    public double getPesoGramos() {
        return pesoGramos;
    }

    /** Mayor que 0 y hasta 400 g. */
    public void setPesoGramos(double pesoGramos) {
        if (Double.isNaN(pesoGramos) || pesoGramos <= 0 || pesoGramos > PESO_MAXIMO_GRAMOS) {
            throw new IllegalArgumentException("El peso sin encordar debe ser mayor que 0 y de hasta "
                    + (int) PESO_MAXIMO_GRAMOS + " g.");
        }
        this.pesoGramos = pesoGramos;
    }

    public Estado getEstado() {
        return estado;
    }

    /**
     * Asigna el estado tal como está almacenado (lo usa el DAO al leer la base de datos).
     * Para hacer progresar un artículo se debe usar {@link #avanzarEstado()}.
     */
    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    /** @return id del jugador dueño del artículo. */
    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        if (idJugador <= 0) {
            throw new IllegalArgumentException("El artículo debe pertenecer a un jugador.");
        }
        this.idJugador = idJugador;
    }

    // ------------------------------------------------------------ estado (R1)

    /** @return true si el artículo ya fue entregado (último estado). */
    public boolean estaEntregado() {
        return estado.esFinal();
    }

    /** @return false si el artículo está en el último estado: no puede editarse ni eliminarse. */
    public boolean puedeModificarse() {
        return !estaEntregado();
    }

    @Override
    public void avanzarEstado() {
        estado = estado.siguiente();
    }

    // ------------------------------------------------------------ Gestionable

    @Override
    public boolean validarCodigoSerie() {
        return codigoSerie != null && codigoSerie.matches(getPatronCodigo());
    }

    // ------------------------------------------------------------ por tipo

    /** @return nombre del tipo, por ejemplo "Raqueta junior". */
    public abstract String getTipo();

    /** @return identificador del tipo en la tabla tipo_equipamiento. */
    public abstract int getIdTipo();

    /** @return expresión regular que debe cumplir el código de serie del tipo. */
    protected abstract String getPatronCodigo();

    /** @return descripción legible del formato, para los mensajes de error. */
    protected abstract String getDescripcionCodigo();

    /** @return máximo de artículos de este tipo que pueden estar sin entregar en el taller. */
    public abstract int getCapacidadMaxima();

    /** @return resumen de los datos propios del tipo, para mostrar en la tabla. */
    public abstract String getDetalle();
}
