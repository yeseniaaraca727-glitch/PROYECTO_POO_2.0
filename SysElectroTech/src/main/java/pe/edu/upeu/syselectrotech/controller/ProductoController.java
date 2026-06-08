package pe.edu.upeu.syselectrotech.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.model.*;
import pe.edu.upeu.syselectrotech.repository.*;

import java.util.List;

public class ProductoController {

    @FXML private TextField txtNombre, txtPu, txtStock, txtUtilidad, txtBuscar;
    @FXML private ComboBox<Categoria>     cmbCategoria;
    @FXML private ComboBox<Marca>         cmbMarca;
    @FXML private ComboBox<UnidadMedida>  cmbUnidad;
    @FXML private TableView<Producto>     tblProductos;
    @FXML private TableColumn<Producto, Long>   colId;
    @FXML private TableColumn<Producto, String> colNombre, colPu, colStock, colCategoria, colMarca;
    @FXML private TableColumn<Producto, Void>   colAccion;

    private final ProductoRepository      repoProducto;
    private final CategoriaRepository     repoCategoria;
    private final MarcaRepository         repoMarca;
    private final UnidadMedidaRepository  repoUnidad;
    private final ObservableList<Producto> datos = FXCollections.observableArrayList();
    private Producto seleccionado = null;

    public ProductoController(ProductoRepository repoProducto,
                              CategoriaRepository repoCategoria,
                              MarcaRepository repoMarca,
                              UnidadMedidaRepository repoUnidad) {
        this.repoProducto  = repoProducto;
        this.repoCategoria = repoCategoria;
        this.repoMarca     = repoMarca;
        this.repoUnidad    = repoUnidad;
    }

    @FXML
    public void initialize() {
        cmbCategoria.setItems(FXCollections.observableArrayList(repoCategoria.findAll()));
        cmbMarca.setItems(FXCollections.observableArrayList(repoMarca.findAll()));
        cmbUnidad.setItems(FXCollections.observableArrayList(repoUnidad.findAll()));

        setCellFactoryCombo(cmbCategoria, Categoria::getNombre);
        setCellFactoryCombo(cmbMarca,     Marca::getNombre);
        setCellFactoryCombo(cmbUnidad,    UnidadMedida::getNombreMedida);

        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPu.setCellValueFactory(cd -> new SimpleStringProperty("S/ " + cd.getValue().getPu()));
        colStock.setCellValueFactory(cd -> new SimpleStringProperty(String.valueOf(cd.getValue().getStock())));
        colCategoria.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getCategoria() != null ? cd.getValue().getCategoria().getNombre() : ""));
        colMarca.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getMarca() != null ? cd.getValue().getMarca().getNombre() : ""));

        configurarColumnaAcciones();
        cargarTabla();

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            if (p != null) { seleccionado = p; cargarFormulario(p); }
        });
    }

    private <T> void setCellFactoryCombo(ComboBox<T> combo, java.util.function.Function<T, String> labelFn) {
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : labelFn.apply(item));
            }
        });
        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : labelFn.apply(item));
            }
        });
    }

    private void cargarFormulario(Producto p) {
        txtNombre.setText(p.getNombre());
        txtPu.setText(String.valueOf(p.getPu()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtUtilidad.setText(String.valueOf(p.getUtilidad()));
        cmbCategoria.setValue(p.getCategoria());
        cmbMarca.setValue(p.getMarca());
        cmbUnidad.setValue(p.getUnidadMedida());
    }

    @FXML
    public void guardar() {
        if (txtNombre.getText().isBlank()) { mostrarAlerta("El nombre es obligatorio."); return; }
        try {
            double pu       = Double.parseDouble(txtPu.getText().trim());
            double stock    = Double.parseDouble(txtStock.getText().trim());
            double utilidad = Double.parseDouble(txtUtilidad.getText().trim());

            Producto p = Producto.builder()
                    .nombre(txtNombre.getText().trim())
                    .pu(pu).puOld(pu).stock(stock).stockOld(stock).utilidad(utilidad)
                    .categoria(cmbCategoria.getValue())
                    .marca(cmbMarca.getValue())
                    .unidadMedida(cmbUnidad.getValue())
                    .build();

            if (seleccionado == null) { repoProducto.save(p); }
            else { p.setIdProducto(seleccionado.getIdProducto()); repoProducto.update(p); }
            limpiar(); cargarTabla();
        } catch (NumberFormatException ex) {
            mostrarAlerta("Precio, stock y utilidad deben ser números válidos.");
        } catch (Exception ex) { mostrarAlerta("Error: " + ex.getMessage()); }
    }

    @FXML
    public void limpiar() {
        txtNombre.clear(); txtPu.clear(); txtStock.clear(); txtUtilidad.clear(); txtBuscar.clear();
        cmbCategoria.getSelectionModel().clearSelection();
        cmbMarca.getSelectionModel().clearSelection();
        cmbUnidad.getSelectionModel().clearSelection();
        seleccionado = null;
        tblProductos.getSelectionModel().clearSelection();
        cargarTabla();
    }

    @FXML
    public void buscar() {
        String f = txtBuscar.getText().toLowerCase();
        List<Producto> filtrados = repoProducto.findAll().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(f)).toList();
        datos.setAll(filtrados);
    }

    private void cargarTabla() { datos.setAll(repoProducto.findAll()); tblProductos.setItems(datos); }

    private void configurarColumnaAcciones() {
        colAccion.setCellFactory(col -> new TableCell<>() {
            final Button btnE = new Button("✏ Editar");
            final Button btnD = new Button("🗑 Eliminar");
            final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(6, btnE, btnD);
            {
                btnE.setStyle("-fx-background-color:#2563EB;-fx-text-fill:white;-fx-padding:3 8;");
                btnD.setStyle("-fx-background-color:#EF4444;-fx-text-fill:white;-fx-padding:3 8;");
                btnE.setOnAction(e -> {
                    Producto p = getTableView().getItems().get(getIndex());
                    seleccionado = p; cargarFormulario(p);
                });
                btnD.setOnAction(e -> {
                    Producto p = getTableView().getItems().get(getIndex());
                    Alert al = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Eliminar \"" + p.getNombre() + "\"?", ButtonType.YES, ButtonType.NO);
                    al.setHeaderText(null);
                    if (al.showAndWait().filter(r -> r == ButtonType.YES).isPresent()) {
                        repoProducto.deleteById(p.getIdProducto()); cargarTabla();
                    }
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty); setGraphic(empty ? null : box);
            }
        });
    }

    private void mostrarAlerta(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
