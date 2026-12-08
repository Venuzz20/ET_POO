package cl.duoc.herramientas.controller;

import cl.duoc.herramientas.exception.DataAccessException;
import cl.duoc.herramientas.exception.ValidacionException;
import cl.duoc.herramientas.model.Categoria;
import cl.duoc.herramientas.model.Electrica;
import cl.duoc.herramientas.model.Herramienta;
import cl.duoc.herramientas.model.Manual;
import cl.duoc.herramientas.model.TipoHerramienta;
import cl.duoc.herramientas.repository.CategoriaRepository;
import cl.duoc.herramientas.repository.HerramientaRepository;
import cl.duoc.herramientas.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controlador de la única vista. Recibe los eventos de la interfaz,
 * valida el formulario y delega las operaciones en los repositorios.
 */
public class MainController {

    private static final String TODOS = "Todos";
    private static final String CLASE_ERROR = "campo-error";

    private final HerramientaRepository herramientaRepository;
    private final CategoriaRepository categoriaRepository;

    /** Colección observable que respalda la tabla. */
    private final ObservableList<Herramienta> datos = FXCollections.observableArrayList();
    private FilteredList<Herramienta> datosFiltrados;

    /** Herramienta en edición (null = se está creando una nueva). */
    private Herramienta seleccionada;

    // ---------- Buscador ----------
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    // ---------- Tabla ----------
    @FXML private TableView<Herramienta> tblHerramientas;
    @FXML private TableColumn<Herramienta, String> colCodigo;
    @FXML private TableColumn<Herramienta, String> colNombre;
    @FXML private TableColumn<Herramienta, String> colTipo;
    @FXML private TableColumn<Herramienta, String> colCategoria;
    @FXML private TableColumn<Herramienta, String> colFecha;
    @FXML private TableColumn<Herramienta, String> colResultado;

    // ---------- Formulario ----------
    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<TipoHerramienta> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private VBox boxManual;
    @FXML private TextField txtGarantiaFija;
    @FXML private VBox boxElectrica;
    @FXML private TextField txtValorReposicion;
    @FXML private Label lblVistaPrevia;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private HBox boxConfirmacion;
    @FXML private Label lblConfirmacion;
    @FXML private Label lblMensaje;
    @FXML private Label lblResumen;

    public MainController(HerramientaRepository herramientaRepository, CategoriaRepository categoriaRepository) {
        this.herramientaRepository = herramientaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    /** Lo llama FXMLLoader después de inyectar los componentes @FXML. */
    @FXML
    private void initialize() {
        configurarTabla();
        configurarBuscador();
        configurarFormulario();
        cargarDatos();
        limpiarFormulario();
    }

    // =====================================================================
    // Configuración inicial
    // =====================================================================

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getEtiqueta()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria().getNombre()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(Formato.fecha(c.getValue().getFechaIngreso())));
        // Polimorfismo visible: la misma columna muestra el cálculo propio de cada subtipo.
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getResultadoFormateado()));
        colResultado.setComparator((a, b) -> Formato.parsearMonto(a).compareTo(Formato.parsearMonto(b)));
        colResultado.getStyleClass().add("columna-monto");

        datosFiltrados = new FilteredList<>(datos, h -> true);
        SortedList<Herramienta> ordenados = new SortedList<>(datosFiltrados);
        ordenados.comparatorProperty().bind(tblHerramientas.comparatorProperty());
        tblHerramientas.setItems(ordenados);
        tblHerramientas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tblHerramientas.setPlaceholder(new Label("No hay herramientas que coincidan con la búsqueda."));

        tblHerramientas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) -> {
            if (nueva != null) {
                cargarEnFormulario(nueva);
            }
        });
    }

    private void configurarBuscador() {
        cmbFiltroTipo.getItems().add(TODOS);
        for (TipoHerramienta tipo : TipoHerramienta.values()) {
            cmbFiltroTipo.getItems().add(tipo.getEtiqueta());
        }
        cmbFiltroTipo.setValue(TODOS);

        // Filtrado en tiempo real: cada cambio actualiza la tabla sin pulsar botones.
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
    }

    private void configurarFormulario() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoHerramienta.values()));
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarCamposDelTipo(nuevo));

        try {
            cmbCategoria.setItems(FXCollections.observableArrayList(categoriaRepository.listar()));
        } catch (DataAccessException e) {
            mostrarError(e.getMessage());
        }

        dpFechaIngreso.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return Formato.fecha(fecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                return (texto == null || texto.isBlank()) ? null : LocalDate.parse(texto.trim(), Formato.FORMATO_FECHA);
            }
        });
        dpFechaIngreso.setPromptText("dd-mm-aaaa");

        txtGarantiaFija.textProperty().addListener((obs, a, n) -> actualizarVistaPrevia());
        txtValorReposicion.textProperty().addListener((obs, a, n) -> actualizarVistaPrevia());
        txtCodigo.textProperty().addListener((obs, a, n) -> quitarError(txtCodigo));
        txtNombre.textProperty().addListener((obs, a, n) -> quitarError(txtNombre));
    }

    // =====================================================================
    // Eventos de la interfaz
    // =====================================================================

    @FXML
    private void onGuardar() {
        ocultarConfirmacion();
        List<String> errores = validarFormulario();
        if (!errores.isEmpty()) {
            mostrarError("Revisa los campos marcados:\n• " + String.join("\n• ", errores));
            return;
        }
        try {
            Herramienta herramienta = construirDesdeFormulario();
            boolean esNueva = herramienta.getId() == 0;
            herramientaRepository.guardar(herramienta);
            refrescarTabla();
            limpiarFormulario();
            mostrarExito(esNueva
                    ? "Herramienta " + herramienta.getCodigo() + " registrada correctamente."
                    : "Herramienta " + herramienta.getCodigo() + " actualizada correctamente.");
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (DataAccessException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        lblMensaje.setText("");
    }

    /** Primer paso de la eliminación: pide confirmación en la misma vista. */
    @FXML
    private void onEliminar() {
        if (seleccionada == null) {
            mostrarError("Selecciona una herramienta de la tabla para eliminarla.");
            return;
        }
        lblConfirmacion.setText("¿Eliminar " + seleccionada.getCodigo() + " - " + seleccionada.getNombre() + "?");
        boxConfirmacion.setVisible(true);
        boxConfirmacion.setManaged(true);
        lblMensaje.setText("");
    }

    @FXML
    private void onConfirmarEliminar() {
        ocultarConfirmacion();
        if (seleccionada == null) {
            return;
        }
        String codigo = seleccionada.getCodigo();
        try {
            herramientaRepository.eliminar(seleccionada);
            refrescarTabla();
            limpiarFormulario();
            mostrarExito("Herramienta " + codigo + " eliminada.");
        } catch (DataAccessException e) {
            mostrarError("No se pudo eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelarEliminar() {
        ocultarConfirmacion();
    }

    // =====================================================================
    // Lógica auxiliar
    // =====================================================================

    private void cargarDatos() {
        try {
            herramientaRepository.recargar();
            refrescarTabla();
        } catch (DataAccessException e) {
            mostrarError("No se pudieron cargar las herramientas: " + e.getMessage());
        }
    }

    /** Actualiza la colección observable; la tabla se redibuja sola. */
    private void refrescarTabla() {
        datos.setAll(herramientaRepository.listar());
        actualizarResumen();
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        TipoHerramienta tipo = TipoHerramienta.desdeEtiqueta(cmbFiltroTipo.getValue()); // "Todos" -> null
        datosFiltrados.setPredicate(h -> h.coincideCon(texto, tipo));
        actualizarResumen();
    }

    private void actualizarResumen() {
        Map<TipoHerramienta, Integer> conteo = herramientaRepository.contarPorTipo(datosFiltrados);
        BigDecimal total = herramientaRepository.calcularTotalResultados(datosFiltrados);
        lblResumen.setText(String.format("Mostrando %d de %d herramientas   ·   Manuales: %d   ·   Eléctricas: %d   ·   Garantía total: %s",
                datosFiltrados.size(), datos.size(),
                conteo.get(TipoHerramienta.MANUAL), conteo.get(TipoHerramienta.ELECTRICA),
                Formato.moneda(total)));
    }

    private void mostrarCamposDelTipo(TipoHerramienta tipo) {
        boolean esManual = tipo == TipoHerramienta.MANUAL;
        boolean esElectrica = tipo == TipoHerramienta.ELECTRICA;
        boxManual.setVisible(esManual);
        boxManual.setManaged(esManual);
        boxElectrica.setVisible(esElectrica);
        boxElectrica.setManaged(esElectrica);
        quitarError(cmbTipo);
        actualizarVistaPrevia();
    }

    /** Muestra el resultado del subtipo mientras el usuario escribe el monto. */
    private void actualizarVistaPrevia() {
        TipoHerramienta tipo = cmbTipo.getValue();
        TextField campo = (tipo == TipoHerramienta.MANUAL) ? txtGarantiaFija : txtValorReposicion;
        if (tipo == null || campo.getText().isBlank()) {
            lblVistaPrevia.setText("");
            return;
        }
        try {
            BigDecimal monto = Formato.parsearMonto(campo.getText());
            Herramienta temporal = (tipo == TipoHerramienta.MANUAL)
                    ? new Manual("TMP", "temporal", null, null, monto)
                    : new Electrica("TMP", "temporal", null, null, monto);
            lblVistaPrevia.setText("Garantía a informar: " + temporal.getResultadoFormateado()
                    + "  (" + temporal.describirCalculo() + ")");
            quitarError(campo);
        } catch (NumberFormatException e) {
            lblVistaPrevia.setText("El monto debe ser numérico.");
        }
    }

    private void cargarEnFormulario(Herramienta h) {
        limpiarErrores();
        ocultarConfirmacion();
        seleccionada = h;
        cmbTipo.setValue(h.getTipo());
        txtCodigo.setText(h.getCodigo());
        txtNombre.setText(h.getNombre());
        cmbCategoria.setValue(h.getCategoria());
        dpFechaIngreso.setValue(h.getFechaIngreso());
        txtGarantiaFija.clear();
        txtValorReposicion.clear();
        if (h instanceof Manual manual) {
            txtGarantiaFija.setText(manual.getGarantiaFija().toPlainString());
        } else if (h instanceof Electrica electrica) {
            txtValorReposicion.setText(electrica.getValorReposicion().toPlainString());
        }
        lblTituloFormulario.setText("Editar herramienta " + h.getCodigo());
        btnGuardar.setText("Guardar cambios");
        btnEliminar.setDisable(false);
        lblMensaje.setText("");
    }

    private void limpiarFormulario() {
        seleccionada = null;
        tblHerramientas.getSelectionModel().clearSelection();
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtNombre.clear();
        cmbCategoria.setValue(null);
        dpFechaIngreso.setValue(LocalDate.now());
        txtGarantiaFija.clear();
        txtValorReposicion.clear();
        lblVistaPrevia.setText("");
        lblTituloFormulario.setText("Nueva herramienta");
        btnGuardar.setText("Guardar");
        btnEliminar.setDisable(true);
        limpiarErrores();
        ocultarConfirmacion();
        mostrarCamposDelTipo(null);
    }

    /**
     * Valida el formulario antes de procesarlo y marca en rojo los campos con problemas.
     * @return lista de mensajes; vacía si todo está correcto
     */
    private List<String> validarFormulario() {
        limpiarErrores();
        List<String> errores = new ArrayList<>();
        TipoHerramienta tipo = cmbTipo.getValue();

        if (tipo == null) {
            marcar(cmbTipo, errores, "Selecciona el tipo (Manual o Electrica).");
        }
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            marcar(txtCodigo, errores, "El código es obligatorio.");
        } else if (!Herramienta.esCodigoValido(codigo)) {
            marcar(txtCodigo, errores, "El código solo admite letras, números y guion (3 a 15 caracteres). Ej: A-01.");
        }
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            marcar(txtNombre, errores, "El nombre es obligatorio.");
        } else if (nombre.length() < 3) {
            marcar(txtNombre, errores, "El nombre debe tener al menos 3 caracteres.");
        }
        if (cmbCategoria.getValue() == null) {
            marcar(cmbCategoria, errores, "Selecciona una categoría.");
        }
        validarFecha(errores);
        if (tipo == TipoHerramienta.MANUAL) {
            validarMonto(txtGarantiaFija, "La garantía fija", errores);
        } else if (tipo == TipoHerramienta.ELECTRICA) {
            validarMonto(txtValorReposicion, "El valor de reposición", errores);
        }
        return errores;
    }

    private void validarFecha(List<String> errores) {
        try {
            LocalDate fecha = leerFecha();
            if (fecha == null) {
                marcar(dpFechaIngreso, errores, "La fecha de ingreso es obligatoria.");
            } else if (fecha.isAfter(LocalDate.now())) {
                marcar(dpFechaIngreso, errores, "La fecha de ingreso no puede ser futura.");
            }
        } catch (DateTimeParseException e) {
            marcar(dpFechaIngreso, errores, "La fecha de ingreso debe tener el formato dd-mm-aaaa.");
        }
    }

    private void validarMonto(TextField campo, String nombreCampo, List<String> errores) {
        if (campo.getText().isBlank()) {
            marcar(campo, errores, nombreCampo + " es obligatoria/o.");
            return;
        }
        try {
            if (Formato.parsearMonto(campo.getText()).signum() <= 0) {
                marcar(campo, errores, nombreCampo + " debe ser mayor que 0.");
            }
        } catch (NumberFormatException e) {
            marcar(campo, errores, nombreCampo + " debe ser un número, por ejemplo 5000.");
        }
    }

    /** Lee la fecha considerando también lo escrito a mano en el DatePicker. */
    private LocalDate leerFecha() {
        String texto = dpFechaIngreso.getEditor().getText();
        return dpFechaIngreso.getConverter().fromString(texto);
    }

    /** Crea el objeto del subtipo elegido con los datos (ya validados) del formulario. */
    private Herramienta construirDesdeFormulario() {
        long id = (seleccionada == null) ? 0L : seleccionada.getId();
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText().trim();
        Categoria categoria = cmbCategoria.getValue();
        LocalDate fecha = leerFecha();

        if (cmbTipo.getValue() == TipoHerramienta.MANUAL) {
            return new Manual(id, codigo, nombre, fecha, categoria, Formato.parsearMonto(txtGarantiaFija.getText()));
        }
        return new Electrica(id, codigo, nombre, fecha, categoria, Formato.parsearMonto(txtValorReposicion.getText()));
    }

    private void marcar(Node campo, List<String> errores, String mensaje) {
        if (!campo.getStyleClass().contains(CLASE_ERROR)) {
            campo.getStyleClass().add(CLASE_ERROR);
        }
        errores.add(mensaje);
    }

    private void quitarError(Node campo) {
        campo.getStyleClass().remove(CLASE_ERROR);
    }

    private void limpiarErrores() {
        for (Node campo : List.of(cmbTipo, txtCodigo, txtNombre, cmbCategoria, dpFechaIngreso,
                txtGarantiaFija, txtValorReposicion)) {
            quitarError(campo);
        }
    }

    private void ocultarConfirmacion() {
        boxConfirmacion.setVisible(false);
        boxConfirmacion.setManaged(false);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error");
        lblMensaje.getStyleClass().add("mensaje-error");
        lblMensaje.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error");
        lblMensaje.getStyleClass().add("mensaje-exito");
        lblMensaje.setText(mensaje);
    }
}
