package cl.matchpointpro.model;

/**
 * Bolso técnico: capacidad de 3 a 15 raquetas y de 0 a 3 compartimentos térmicos.
 * <p>
 * Costo del servicio: $15.000 + $3.500 por cada compartimento térmico.
 */
public class BolsoTecnico extends Equipamiento {

    public static final String TIPO = "Bolso técnico";
    public static final int ID_TIPO = 3;

    public static final int CAPACIDAD_RAQUETAS_MINIMA = 3;
    public static final int CAPACIDAD_RAQUETAS_MAXIMA = 15;
    public static final int COMPARTIMENTOS_MAXIMO = 3;
    public static final int CAPACIDAD_MAXIMA = 3;

    private static final double COSTO_BASE = 15000;
    private static final double COSTO_POR_COMPARTIMENTO = 3500;

    private int capacidadRaquetas;
    private int compartimentosTermicos;

    public BolsoTecnico(String codigoSerie, String marca, String modelo, int anioLanzamiento,
                        double pesoGramos, int idJugador, int capacidadRaquetas, int compartimentosTermicos) {
        super(codigoSerie, marca, modelo, anioLanzamiento, pesoGramos, idJugador);
        setCapacidadRaquetas(capacidadRaquetas);
        setCompartimentosTermicos(compartimentosTermicos);
    }

    /** @return cantidad de raquetas que cabe en el bolso. */
    public int getCapacidadRaquetas() {
        return capacidadRaquetas;
    }

    public void setCapacidadRaquetas(int capacidadRaquetas) {
        if (capacidadRaquetas < CAPACIDAD_RAQUETAS_MINIMA || capacidadRaquetas > CAPACIDAD_RAQUETAS_MAXIMA) {
            throw new IllegalArgumentException("La capacidad debe estar entre "
                    + CAPACIDAD_RAQUETAS_MINIMA + " y " + CAPACIDAD_RAQUETAS_MAXIMA + " raquetas.");
        }
        this.capacidadRaquetas = capacidadRaquetas;
    }

    public int getCompartimentosTermicos() {
        return compartimentosTermicos;
    }

    public void setCompartimentosTermicos(int compartimentosTermicos) {
        if (compartimentosTermicos < 0 || compartimentosTermicos > COMPARTIMENTOS_MAXIMO) {
            throw new IllegalArgumentException("Los compartimentos térmicos deben estar entre 0 y "
                    + COMPARTIMENTOS_MAXIMO + ".");
        }
        this.compartimentosTermicos = compartimentosTermicos;
    }

    @Override
    public double calcularCostoServicio() {
        return COSTO_BASE + COSTO_POR_COMPARTIMENTO * compartimentosTermicos;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getIdTipo() {
        return ID_TIPO;
    }

    @Override
    protected String getPatronCodigo() {
        return "[A-Z]{3}[0-9]{3}";
    }

    @Override
    protected String getDescripcionCodigo() {
        return "tres letras y tres dígitos (ej.: BBL025)";
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public String getDetalle() {
        return "Para " + capacidadRaquetas + " raquetas · " + compartimentosTermicos + " comp. térmicos";
    }
}
