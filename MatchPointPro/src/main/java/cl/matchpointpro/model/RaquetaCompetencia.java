package cl.matchpointpro.model;

import java.util.List;

/**
 * Raqueta de competencia: aro de 85 a 115 sq in y un patrón de encordado.
 * <p>
 * Costo del servicio: $18.000; +$5.000 si el patrón es 18x20; −$3.000 si el aro supera 105 sq in
 * (las dos condiciones se evalúan por separado).
 */
public class RaquetaCompetencia extends Equipamiento {

    public static final String TIPO = "Raqueta de competencia";
    public static final int ID_TIPO = 1;
    public static final List<String> PATRONES = List.of("16x19", "18x20", "16x18");

    public static final int ARO_MINIMO = 85;
    public static final int ARO_MAXIMO = 115;
    public static final int CAPACIDAD_MAXIMA = 10;

    private static final double COSTO_BASE = 18000;
    private static final double RECARGO_PATRON = 5000;
    private static final String PATRON_CON_RECARGO = "18x20";
    private static final double DESCUENTO_ARO = 3000;
    private static final int ARO_CON_DESCUENTO = 105;

    private int tamanoAro;
    private String patronEncordado;

    public RaquetaCompetencia(String codigoSerie, String marca, String modelo, int anioLanzamiento,
                              double pesoGramos, int idJugador, int tamanoAro, String patronEncordado) {
        super(codigoSerie, marca, modelo, anioLanzamiento, pesoGramos, idJugador);
        setTamanoAro(tamanoAro);
        setPatronEncordado(patronEncordado);
    }

    /** @return tamaño del aro en pulgadas cuadradas (sq in). */
    public int getTamanoAro() {
        return tamanoAro;
    }

    public void setTamanoAro(int tamanoAro) {
        if (tamanoAro < ARO_MINIMO || tamanoAro > ARO_MAXIMO) {
            throw new IllegalArgumentException("El tamaño del aro debe estar entre "
                    + ARO_MINIMO + " y " + ARO_MAXIMO + " sq in.");
        }
        this.tamanoAro = tamanoAro;
    }

    public String getPatronEncordado() {
        return patronEncordado;
    }

    public void setPatronEncordado(String patronEncordado) {
        if (patronEncordado == null || !PATRONES.contains(patronEncordado.trim())) {
            throw new IllegalArgumentException("El patrón de encordado debe ser uno de: "
                    + String.join(", ", PATRONES) + ".");
        }
        this.patronEncordado = patronEncordado.trim();
    }

    @Override
    public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if (PATRON_CON_RECARGO.equals(patronEncordado)) {
            costo += RECARGO_PATRON;
        }
        if (tamanoAro > ARO_CON_DESCUENTO) {
            costo -= DESCUENTO_ARO;
        }
        return costo;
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
        return "tres letras y tres dígitos (ej.: WLS104)";
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public String getDetalle() {
        return "Aro " + tamanoAro + " sq in · Patrón " + patronEncordado;
    }
}
