package cl.matchpointpro.model;

/**
 * Cliente del taller. Un jugador puede tener varios artículos, pero como máximo
 * {@value #MAX_ARTICULOS_ACTIVOS} sin entregar al mismo tiempo.
 * <p>
 * El identificador (id) vale 0 mientras el jugador no ha sido almacenado.
 */
public class Jugador {

    public static final int MAX_ARTICULOS_ACTIVOS = 3;

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Jugador(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    /** @return RUT normalizado: sin puntos y con guion, por ejemplo "12345678-5". */
    public String getRut() {
        return rut;
    }

    /** Acepta "12.345.678-5", "12345678-5" o "123456785" y valida el dígito verificador. */
    public void setRut(String rut) {
        this.rut = normalizarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    /** Debe incluir al menos nombre y apellido. */
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        String limpio = nombreCompleto.trim().replaceAll("\\s+", " ");
        if (!limpio.contains(" ")) {
            throw new IllegalArgumentException("Ingresa el nombre completo (nombre y apellido).");
        }
        this.nombreCompleto = limpio;
    }

    public String getTelefono() {
        return telefono;
    }

    /** Exactamente 9 dígitos. */
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    // ------------------------------------------------------------ RUT

    /** @return true si el texto es un RUT chileno con dígito verificador correcto. */
    public static boolean esRutValido(String rut) {
        try {
            normalizarRut(rut);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * @return el RUT sin puntos y con guion ("12345678-5").
     * @throws IllegalArgumentException si el formato o el dígito verificador no son válidos.
     */
    public static String normalizarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.trim().replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("[0-9]{7,8}-?[0-9K]")) {
            throw new IllegalArgumentException("El RUT no tiene un formato válido (ej.: 12.345.678-5).");
        }
        limpio = limpio.replace("-", "");
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digito = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != digito) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no corresponde.");
        }
        return cuerpo + "-" + digito;
    }

    /** Módulo 11 con la serie 2, 3, 4, 5, 6, 7 aplicada de derecha a izquierda. */
    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    /** Texto que se muestra en las listas desplegables. */
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
