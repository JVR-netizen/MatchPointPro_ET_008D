package cl.matchpointpro.model;

import java.util.List;

/**
 * Raqueta junior: longitud de 19 a 26 in y material del marco.
 * <p>
 * Costo del servicio: $12.000; +$4.000 si el marco es de grafito.
 */
public class RaquetaJunior extends Equipamiento {

    public static final String TIPO = "Raqueta junior";
    public static final int ID_TIPO = 2;
    public static final List<String> MATERIALES = List.of("Aluminio", "Grafito", "Compuesto");

    public static final int LONGITUD_MINIMA = 19;
    public static final int LONGITUD_MAXIMA = 26;
    public static final int CAPACIDAD_MAXIMA = 6;

    private static final double COSTO_BASE = 12000;
    private static final double RECARGO_GRAFITO = 4000;
    private static final String MATERIAL_CON_RECARGO = "Grafito";

    private int longitudPulgadas;
    private String materialMarco;

    public RaquetaJunior(String codigoSerie, String marca, String modelo, int anioLanzamiento,
                         double pesoGramos, int idJugador, int longitudPulgadas, String materialMarco) {
        super(codigoSerie, marca, modelo, anioLanzamiento, pesoGramos, idJugador);
        setLongitudPulgadas(longitudPulgadas);
        setMaterialMarco(materialMarco);
    }

    /** @return longitud de la raqueta en pulgadas (in). */
    public int getLongitudPulgadas() {
        return longitudPulgadas;
    }

    public void setLongitudPulgadas(int longitudPulgadas) {
        if (longitudPulgadas < LONGITUD_MINIMA || longitudPulgadas > LONGITUD_MAXIMA) {
            throw new IllegalArgumentException("La longitud debe estar entre "
                    + LONGITUD_MINIMA + " y " + LONGITUD_MAXIMA + " in.");
        }
        this.longitudPulgadas = longitudPulgadas;
    }

    public String getMaterialMarco() {
        return materialMarco;
    }

    /** Acepta el material sin distinguir mayúsculas y lo guarda con su escritura oficial. */
    public void setMaterialMarco(String materialMarco) {
        if (materialMarco != null) {
            for (String material : MATERIALES) {
                if (material.equalsIgnoreCase(materialMarco.trim())) {
                    this.materialMarco = material;
                    return;
                }
            }
        }
        throw new IllegalArgumentException("El material del marco debe ser uno de: "
                + String.join(", ", MATERIALES) + ".");
    }

    @Override
    public double calcularCostoServicio() {
        double costo = COSTO_BASE;
        if (MATERIAL_CON_RECARGO.equals(materialMarco)) {
            costo += RECARGO_GRAFITO;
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
        return "[A-Z]{2}[0-9]{3}";
    }

    @Override
    protected String getDescripcionCodigo() {
        return "dos letras y tres dígitos (ej.: JR042)";
    }

    @Override
    public int getCapacidadMaxima() {
        return CAPACIDAD_MAXIMA;
    }

    @Override
    public String getDetalle() {
        return longitudPulgadas + " in · Marco " + materialMarco.toLowerCase();
    }
}
