package cl.matchpointpro.controller;

import cl.matchpointpro.dao.EquipamientoDAO;
import cl.matchpointpro.dao.JugadorDAO;
import cl.matchpointpro.dao.PersistenciaException;
import cl.matchpointpro.model.BolsoTecnico;
import cl.matchpointpro.model.Equipamiento;
import cl.matchpointpro.model.Estado;
import cl.matchpointpro.model.Jugador;
import cl.matchpointpro.model.RaquetaCompetencia;
import cl.matchpointpro.model.RaquetaJunior;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final EquipamientoDAO dao = new EquipamientoDAO();
    private final JugadorDAO jugadorDao = new JugadorDAO();

    // --- datos generales del equipamiento
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPeso;

    // --- datos del jugador (dueño del artículo)
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreJugador;
    @FXML private TextField txtTelefono;

    // --- datos propios de cada tipo
    @FXML private VBox boxCompetencia;
    @FXML private TextField txtTamanoAro;
    @FXML private ComboBox<String> cbPatron;

    @FXML private VBox boxJunior;
    @FXML private TextField txtLongitud;
    @FXML private ComboBox<String> cbMaterial;

    @FXML private VBox boxBolso;
    @FXML private TextField txtCapacidad;
    @FXML private ComboBox<Integer> cbCompartimentos;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Equipamiento> tabla;
    @FXML private TableColumn<Equipamiento, Integer> colId;
    @FXML private TableColumn<Equipamiento, String> colCodigo;
    @FXML private TableColumn<Equipamiento, String> colTipo;
    @FXML private TableColumn<Equipamiento, String> colMarcaModelo;
    @FXML private TableColumn<Equipamiento, Integer> colAnio;
    @FXML private TableColumn<Equipamiento, String> colPeso;
    @FXML private TableColumn<Equipamiento, String> colDetalle;
    @FXML private TableColumn<Equipamiento, String> colJugador;
    @FXML private TableColumn<Equipamiento, Estado> colEstado;
    @FXML private TableColumn<Equipamiento, String> colCosto;

    @FXML private Label lblMensaje;

    /** Artículo que se está editando; null cuando el formulario registra uno nuevo. */
    private Equipamiento enEdicion;

    /** Jugadores por id, para mostrar el nombre del dueño en la tabla. */
    private final Map<Integer, Jugador> jugadoresPorId = new HashMap<>();

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                RaquetaCompetencia.TIPO, RaquetaJunior.TIPO, BolsoTecnico.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbPatron.setItems(FXCollections.observableArrayList(RaquetaCompetencia.PATRONES));
        cbMaterial.setItems(FXCollections.observableArrayList(RaquetaJunior.MATERIALES));
        cbCompartimentos.setItems(FXCollections.observableArrayList(
                0, 1, 2, BolsoTecnico.COMPARTIMENTOS_MAXIMO));

        // Al salir del campo RUT se completan nombre y teléfono si el jugador ya existe.
        txtRut.focusedProperty().addListener((obs, tenia, tiene) -> {
            if (!tiene) {
                autocompletarJugador();
            }
        });

        configurarTabla();
        limpiarFormulario();
        cargarTabla();
    }

    private void configurarTabla() {
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("No hay equipamiento registrado."));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoSerie()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarcaModelo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioLanzamiento()));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(LOCALE_CL, "%.1f g", c.getValue().getPesoGramos())));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colJugador.setCellValueFactory(c -> new SimpleStringProperty(nombreJugador(c.getValue().getIdJugador())));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                formatearMonto(c.getValue().calcularCostoServicio())));

        // El estado se muestra con un color propio (ver style.css).
        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Estado estado, boolean vacio) {
                super.updateItem(estado, vacio);
                getStyleClass().removeIf(clase -> clase.startsWith("estado-"));
                if (vacio || estado == null) {
                    setText(null);
                    return;
                }
                setText(estado.getEtiqueta());
                getStyleClass().add("estado-" + estado.name().toLowerCase(LOCALE_CL).replace('_', '-'));
            }
        });

        // Las filas entregadas se ven apagadas: ya no se pueden editar ni eliminar (R1).
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Equipamiento equipamiento, boolean vacio) {
                super.updateItem(equipamiento, vacio);
                getStyleClass().remove("fila-entregada");
                if (!vacio && equipamiento != null && equipamiento.estaEntregado()) {
                    getStyleClass().add("fila-entregada");
                }
            }
        });
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Equipamiento articulo;
        Jugador datosJugador;
        try {
            // El id de jugador (1) es provisional: aquí solo se validan los datos del formulario.
            articulo = crearDesdeFormulario(1);
            datosJugador = new Jugador(txtRut.getText(), txtNombreJugador.getText(), txtTelefono.getText());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            Jugador existente = jugadorDao.buscarPorRut(datosJugador.getRut());
            if (enEdicion == null) {
                verificarCodigoUnico(articulo, 0);
                verificarCapacidadDelTaller(articulo);                     // R3
                if (existente != null) {
                    verificarLimiteDelJugador(existente);                  // R2
                }
                articulo.setIdJugador(guardarJugador(datosJugador, existente));
                dao.insertar(articulo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(articulo) + " registrado correctamente.");
            } else {
                if (!enEdicion.puedeModificarse()) {                       // R1
                    mostrarError("El artículo ya fue entregado y no puede editarse.");
                    return;
                }
                articulo.setId(enEdicion.getId());
                articulo.setEstado(enEdicion.getEstado());
                verificarCodigoUnico(articulo, articulo.getId());
                if (existente != null && existente.getId() != enEdicion.getIdJugador()) {
                    verificarLimiteDelJugador(existente);                  // R2: cambia de dueño
                }
                articulo.setIdJugador(guardarJugador(datosJugador, existente));
                dao.actualizar(articulo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(articulo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException | IllegalStateException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Equipamiento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para editar.");
            return;
        }
        if (!seleccionado.puedeModificarse()) {                            // R1
            mostrarError(describir(seleccionado) + " ya fue entregado y no puede editarse.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigoSerie());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtAnio.setText(String.valueOf(seleccionado.getAnioLanzamiento()));
        txtPeso.setText(formatearNumero(seleccionado.getPesoGramos()));

        Jugador dueno = jugadoresPorId.get(seleccionado.getIdJugador());
        if (dueno != null) {
            txtRut.setText(dueno.getRut());
            txtNombreJugador.setText(dueno.getNombreCompleto());
            txtTelefono.setText(dueno.getTelefono());
        }

        if (seleccionado instanceof RaquetaCompetencia competencia) {
            txtTamanoAro.setText(String.valueOf(competencia.getTamanoAro()));
            cbPatron.setValue(competencia.getPatronEncordado());
        } else if (seleccionado instanceof RaquetaJunior junior) {
            txtLongitud.setText(String.valueOf(junior.getLongitudPulgadas()));
            cbMaterial.setValue(junior.getMaterialMarco());
        } else if (seleccionado instanceof BolsoTecnico bolso) {
            txtCapacidad.setText(String.valueOf(bolso.getCapacidadRaquetas()));
            cbCompartimentos.setValue(bolso.getCompartimentosTermicos());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtMarca.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". El estado no se edita aquí: usa Avanzar estado.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Equipamiento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para eliminar.");
            return;
        }
        if (!seleccionado.puedeModificarse()) {                            // R1
            mostrarError(describir(seleccionado) + " ya fue entregado y no puede eliminarse.");
            return;
        }
        if (!confirmar("¿Eliminar " + describir(seleccionado) + "?")) {
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /** R1: pasa el artículo seleccionado al estado siguiente del flujo. */
    @FXML
    private void onAvanzarEstado() {
        Equipamiento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para avanzar su estado.");
            return;
        }
        int id = seleccionado.getId();
        Estado anterior = seleccionado.getEstado();
        try {
            seleccionado.avanzarEstado();                // lanza IllegalStateException si ya está Entregado
            dao.actualizarEstado(id, anterior, seleccionado.getEstado());
            if (enEdicion != null && enEdicion.getId() == id) {
                limpiarFormulario();
            }
            cargarTabla();
            seleccionarEnTabla(id);
            mostrarExito(describir(seleccionado) + ": " + anterior.getEtiqueta()
                    + " → " + seleccionado.getEstado().getEtiqueta() + ".");
        } catch (IllegalStateException e) {
            mostrarError(describir(seleccionado) + " ya está en el último estado (Entregado).");
        } catch (PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- reglas de negocio

    private void verificarCodigoUnico(Equipamiento articulo, int excluirId) throws PersistenciaException {
        if (dao.existeCodigo(articulo.getCodigoSerie(), excluirId)) {
            throw new IllegalStateException("Ya existe un artículo con el código de serie "
                    + articulo.getCodigoSerie() + ".");
        }
    }

    /** R3: no se puede superar la capacidad del taller para el tipo (solo cuentan los sin entregar). */
    private void verificarCapacidadDelTaller(Equipamiento articulo) throws PersistenciaException {
        int sinEntregar = dao.contarSinEntregarPorTipo(articulo.getIdTipo());
        if (sinEntregar >= articulo.getCapacidadMaxima()) {
            throw new IllegalStateException("El taller ya tiene el máximo de " + articulo.getCapacidadMaxima()
                    + " artículos sin entregar de tipo «" + articulo.getTipo() + "».");
        }
    }

    /** R2: un jugador no puede tener más de 3 artículos activos (sin entregar). */
    private void verificarLimiteDelJugador(Jugador jugador) throws PersistenciaException {
        int activos = dao.contarActivosPorJugador(jugador.getId());
        if (activos >= Jugador.MAX_ARTICULOS_ACTIVOS) {
            throw new IllegalStateException(jugador.getNombreCompleto() + " ya tiene "
                    + Jugador.MAX_ARTICULOS_ACTIVOS + " artículos activos. "
                    + "Debe retirar alguno antes de registrar otro.");
        }
    }

    // ---------------------------------------------------------------- jugador

    /**
     * Deja guardado al jugador del formulario y devuelve su id: lo crea si el RUT no existe;
     * si ya existe, lo reutiliza y actualiza su nombre o teléfono solo si cambiaron.
     */
    private int guardarJugador(Jugador datos, Jugador existente) throws PersistenciaException {
        if (existente == null) {
            jugadorDao.insertar(datos);
            return datos.getId();
        }
        boolean cambio = !existente.getNombreCompleto().equals(datos.getNombreCompleto())
                || !existente.getTelefono().equals(datos.getTelefono());
        if (cambio) {
            datos.setId(existente.getId());
            jugadorDao.actualizar(datos);
        }
        return existente.getId();
    }

    /** Si el RUT escrito es válido y ya existe, completa el nombre y el teléfono del jugador. */
    private void autocompletarJugador() {
        try {
            String rut = Jugador.normalizarRut(txtRut.getText());
            Jugador jugador = jugadorDao.buscarPorRut(rut);
            txtRut.setText(rut);
            if (jugador != null) {
                txtNombreJugador.setText(jugador.getNombreCompleto());
                txtTelefono.setText(jugador.getTelefono());
            }
        } catch (IllegalArgumentException e) {
            // RUT vacío o incompleto: se valida recién al registrar.
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer jugadores y equipamiento desde la base de datos y los muestra en la tabla. */
    private void cargarTabla() {
        try {
            List<Jugador> jugadores = jugadorDao.obtenerTodos();
            jugadoresPorId.clear();
            for (Jugador jugador : jugadores) {
                jugadoresPorId.put(jugador.getId(), jugador);
            }
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void seleccionarEnTabla(int id) {
        for (Equipamiento articulo : tabla.getItems()) {
            if (articulo.getId() == id) {
                tabla.getSelectionModel().select(articulo);
                return;
            }
        }
    }

    private String nombreJugador(int idJugador) {
        Jugador jugador = jugadoresPorId.get(idJugador);
        return jugador == null ? "(jugador " + idJugador + ")" : jugador.getNombreCompleto();
    }

    private Equipamiento crearDesdeFormulario(int idJugador) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de equipamiento.");
        }
        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "Año de lanzamiento: debe ser un número entero.");
        double peso = leerDecimal(txtPeso.getText(), "Peso: debe ser un número en gramos (ej.: 300 o 285,5).");

        switch (tipo) {
            case RaquetaCompetencia.TIPO -> {
                int aro = leerEntero(txtTamanoAro.getText(), "Tamaño del aro: debe ser un número entero.");
                if (cbPatron.getValue() == null) {
                    throw new IllegalArgumentException("Selecciona el patrón de encordado.");
                }
                return new RaquetaCompetencia(codigo, marca, modelo, anio, peso, idJugador,
                        aro, cbPatron.getValue());
            }
            case RaquetaJunior.TIPO -> {
                int longitud = leerEntero(txtLongitud.getText(), "Longitud: debe ser un número entero.");
                if (cbMaterial.getValue() == null) {
                    throw new IllegalArgumentException("Selecciona el material del marco.");
                }
                return new RaquetaJunior(codigo, marca, modelo, anio, peso, idJugador,
                        longitud, cbMaterial.getValue());
            }
            default -> {
                int capacidad = leerEntero(txtCapacidad.getText(), "Capacidad: debe ser un número entero.");
                if (cbCompartimentos.getValue() == null) {
                    throw new IllegalArgumentException("Selecciona los compartimentos térmicos (0 a 3).");
                }
                return new BolsoTecnico(codigo, marca, modelo, anio, peso, idJugador,
                        capacidad, cbCompartimentos.getValue());
            }
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Muestra solo los datos propios del tipo elegido. */
    private void actualizarCamposPorTipo() {
        mostrar(boxCompetencia, RaquetaCompetencia.TIPO.equals(cbTipo.getValue()));
        mostrar(boxJunior, RaquetaJunior.TIPO.equals(cbTipo.getValue()));
        mostrar(boxBolso, BolsoTecnico.TIPO.equals(cbTipo.getValue()));
    }

    private void mostrar(VBox caja, boolean visible) {
        caja.setVisible(visible);
        caja.setManaged(visible);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        txtPeso.clear();
        txtRut.clear();
        txtNombreJugador.clear();
        txtTelefono.clear();
        txtTamanoAro.clear();
        cbPatron.setValue(null);
        txtLongitud.clear();
        cbMaterial.setValue(null);
        txtCapacidad.clear();
        cbCompartimentos.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Equipamiento articulo) {
        return articulo.getTipo() + " " + articulo.getCodigoSerie();
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    /** 300.0 se muestra como "300" y 285.5 como "285,5". */
    private String formatearNumero(double valor) {
        return valor == Math.rint(valor)
                ? String.valueOf((long) valor)
                : String.valueOf(valor).replace('.', ',');
    }

    private boolean confirmar(String pregunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        alerta.setTitle("Confirmar");
        return alerta.showAndWait().filter(boton -> boton == ButtonType.YES).isPresent();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(mensaje);
    }
}
