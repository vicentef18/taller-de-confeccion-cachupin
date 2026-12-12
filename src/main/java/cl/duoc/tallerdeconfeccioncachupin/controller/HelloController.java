package cl.duoc.tallerdeconfeccioncachupin.controller;

import cl.duoc.tallerdeconfeccioncachupin.dao.PersistenciaException;
import cl.duoc.tallerdeconfeccioncachupin.dao.PrendaDAO;
import cl.duoc.tallerdeconfeccioncachupin.dao.PrendaDAOImpl;
import cl.duoc.tallerdeconfeccioncachupin.model.Camisa;
import cl.duoc.tallerdeconfeccioncachupin.model.Cliente;
import cl.duoc.tallerdeconfeccioncachupin.model.Pantalon;
import cl.duoc.tallerdeconfeccioncachupin.model.Prenda;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HelloController {
    private static final List<String> ESTADOS = List.of("Recibido", "En confección", "Entregado");

    private final PrendaDAO dao = new PrendaDAOImpl();
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private Prenda enEdicion;

    @FXML private BorderPane vista;
    @FXML private ComboBox<String> tipo, estado, manga, cuello, corte, tiro;
    @FXML private TextField codigo, color, cantidad, rut, nombre, telefono;
    @FXML private TableView<Prenda> tabla;
    @FXML private TableColumn<Prenda, String> colCodigo, colTipo, colCliente, colColor,
            colCantidad, colEstado, colPrecio;
    @FXML private Button guardar, cancelar, editar, eliminar;
    @FXML private Label mensaje;

    @FXML
    private void initialize() {
        vista.sceneProperty().addListener((observable, anterior, escena) -> {
            if (escena != null) {
                escena.windowProperty().addListener((propiedad, anteriorVentana, ventana) -> {
                    if (ventana instanceof Stage stage) {
                        stage.setOnShowing(evento -> {
                            stage.setTitle("Taller de Confección Cachupin");
                            stage.setMinWidth(830);
                            stage.setMinHeight(560);
                            stage.setWidth(1100);
                            stage.setHeight(690);
                        });
                    }
                });
            }
        });

        tipo.getItems().setAll("Camisa", "Pantalón");
        estado.getItems().setAll(ESTADOS);
        manga.getItems().setAll("Corta", "Larga");
        cuello.getItems().setAll("Clásico", "Mao");
        corte.getItems().setAll("Recto", "Ajustado");
        tiro.getItems().setAll("Medio", "Alto");

        tipo.valueProperty().addListener((observable, anterior, actual) -> habilitarTipo());
        editar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        eliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        colCodigo.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCodigo()));
        colTipo.setCellValueFactory(fila -> new SimpleStringProperty(
                fila.getValue() instanceof Camisa ? "Camisa" : "Pantalón"));
        colCliente.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getCliente().getRut()));
        colColor.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getColor()));
        colCantidad.setCellValueFactory(fila -> new SimpleStringProperty(
                String.valueOf(fila.getValue().getCantidad())));
        colEstado.setCellValueFactory(fila -> new SimpleStringProperty(fila.getValue().getEstado()));
        colPrecio.setCellValueFactory(fila -> new SimpleStringProperty(
                moneda.format(fila.getValue().calcularPrecio())));

        limpiar();
        cargarTabla();
    }

    private void habilitarTipo() {
        boolean camisa = "Camisa".equals(tipo.getValue());
        boolean pantalon = "Pantalón".equals(tipo.getValue());
        manga.setDisable(!camisa);
        cuello.setDisable(!camisa);
        corte.setDisable(!pantalon);
        tiro.setDisable(!pantalon);
    }

    private void limpiar() {
        enEdicion = null;
        for (TextField campo : List.of(codigo, color, cantidad, rut, nombre, telefono)) {
            campo.clear();
        }
        for (ComboBox<String> campo : List.of(tipo, manga, cuello, corte, tiro)) {
            campo.setValue(null);
        }
        estado.setValue(ESTADOS.get(0));
        estado.setDisable(true);
        codigo.setDisable(false);
        tipo.setDisable(false);
        guardar.setText("Registrar");
        cancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
        habilitarTipo();
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos().stream()
                    .sorted(Comparator.comparingInt((Prenda prenda) -> ESTADOS.indexOf(prenda.getEstado()))
                            .thenComparing(Prenda::getCodigo))
                    .toList()));
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrar(e.getMessage(), true);
        }
    }

    @FXML
    private void guardar() {
        try {
            Prenda prenda = leerFormulario();
            validarLimites(prenda, dao.obtenerTodos());

            if (enEdicion == null) {
                dao.insertar(prenda);
                mostrar("Pedido registrado. Total: " + moneda.format(prenda.calcularPrecio()), false);
            } else {
                dao.actualizar(prenda);
                mostrar("Pedido actualizado. Total: " + moneda.format(prenda.calcularPrecio()), false);
            }

            limpiar();
            cargarTabla();
        } catch (NumberFormatException e) {
            mostrar("La cantidad debe ser un número entero.", true);
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrar(e.getMessage(), true);
        }
    }

    private Prenda leerFormulario() {
        if (tipo.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el tipo de prenda.");
        }

        boolean esCamisa = "Camisa".equals(tipo.getValue());
        String codigoPrenda = codigo.getText().trim().toUpperCase(Locale.ROOT);
        String prefijo = esCamisa ? "CA" : "PA";

        if (!codigoPrenda.matches(prefijo + "[0-9]{4}")) {
            throw new IllegalArgumentException(
                    "El código debe comenzar con " + prefijo + " y tener cuatro números.");
        }

        String numero = telefono.getText().trim();
        if (!numero.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener nueve dígitos.");
        }

        Cliente cliente = new Cliente(rut.getText().trim(), nombre.getText().trim(), numero);
        int unidades = Integer.parseInt(cantidad.getText().trim());

        if (esCamisa) {
            return new Camisa(codigoPrenda, color.getText(), unidades, estado.getValue(), cliente,
                    manga.getValue(), cuello.getValue());
        }

        return new Pantalon(codigoPrenda, color.getText(), unidades, estado.getValue(), cliente,
                corte.getValue(), tiro.getValue());
    }

    private void validarLimites(Prenda prenda, List<Prenda> pedidos) {
        int pedidosCliente = 0;
        int pedidosActivosDelTipo = 0;

        for (Prenda pedido : pedidos) {
            if (pedido.getCodigo().equalsIgnoreCase(prenda.getCodigo())) {
                if (enEdicion == null) {
                    throw new IllegalArgumentException("Ya existe un pedido con ese código.");
                }
                continue;
            }

            if (pedido.getCliente().getRut().equalsIgnoreCase(prenda.getCliente().getRut())) {
                pedidosCliente++;
            }

            if (pedido.getTipo().equals(prenda.getTipo()) && !"Entregado".equals(pedido.getEstado())) {
                pedidosActivosDelTipo++;
            }
        }

        if (pedidosCliente >= 5) {
            throw new IllegalArgumentException("El cliente ya tiene cinco pedidos.");
        }

        if (!"Entregado".equals(prenda.getEstado()) && pedidosActivosDelTipo >= 10) {
            throw new IllegalArgumentException("Ya hay diez pedidos activos de ese tipo.");
        }
    }

    @FXML
    private void editar() {
        enEdicion = tabla.getSelectionModel().getSelectedItem();
        if (enEdicion == null) {
            return;
        }

        codigo.setText(enEdicion.getCodigo());
        color.setText(enEdicion.getColor());
        cantidad.setText(String.valueOf(enEdicion.getCantidad()));
        estado.setValue(enEdicion.getEstado());

        Cliente cliente = enEdicion.getCliente();
        rut.setText(cliente.getRut());
        nombre.setText(cliente.getNombreCompleto());
        telefono.setText(cliente.getTelefono());

        if (enEdicion instanceof Camisa camisa) {
            tipo.setValue("Camisa");
            manga.setValue(camisa.getTipoManga());
            cuello.setValue(camisa.getTipoCuello());
        } else if (enEdicion instanceof Pantalon pantalon) {
            tipo.setValue("Pantalón");
            corte.setValue(pantalon.getTipoCorte());
            tiro.setValue(pantalon.getTipoTiro());
        }

        codigo.setDisable(true);
        tipo.setDisable(true);
        estado.setDisable(false);
        guardar.setText("Guardar cambios");
        cancelar.setDisable(false);
        mostrar("", false);
    }

    @FXML
    private void cancelar() {
        limpiar();
        mostrar("", false);
    }

    @FXML
    private void eliminar() {
        Prenda seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.initOwner(vista.getScene().getWindow());
        confirmacion.setTitle("Eliminar pedido");
        confirmacion.setHeaderText("¿Quieres eliminar el pedido " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("El pedido se borrará de la base de datos.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionada.getCodigo());
            limpiar();
            mostrar("Pedido eliminado.", false);
            cargarTabla();
        } catch (PersistenciaException e) {
            mostrar(e.getMessage(), true);
        }
    }

    private void mostrar(String texto, boolean error) {
        mensaje.setText(texto);
        mensaje.setStyle(error ? "-fx-text-fill: #a61b1b;" : "-fx-text-fill: #17643a;");
    }
}