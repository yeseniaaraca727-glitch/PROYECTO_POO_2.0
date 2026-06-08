package pe.edu.upeu.syselectrotech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.model.Proveedor;
import pe.edu.upeu.syselectrotech.repository.ProveedorRepository;

import java.util.List;

public class ProveedorController {

    @FXML private TextField txtDniRuc, txtNombre, txtCelular, txtEmail, txtDireccion, txtBuscar;
    @FXML private ComboBox<String> cmbTipoDoc;
    @FXML private TableView<Proveedor> tblProveedores;
    @FXML private TableColumn<Proveedor, Long>   colId;
    @FXML private TableColumn<Proveedor, String> colDniRuc, colNombre, colTipo, colCelular, colEmail;
    @FXML private TableColumn<Proveedor, Void>   colAccion;

    private final ProveedorRepository repo;
    private final ObservableList<Proveedor> datos = FXCollections.observableArrayList();
    private Proveedor seleccionado = null;

    public ProveedorController(ProveedorRepository repo) { this.repo = repo; }

    @FXML
    public void initialize() {
        cmbTipoDoc.setItems(FXCollections.observableArrayList("DNI", "RUC", "CE"));
        cmbTipoDoc.getSelectionModel().selectFirst();

        colId.setCellValueFactory(new PropertyValueFactory<>("idProveedor"));
        colDniRuc.setCellValueFactory(new PropertyValueFactory<>("dniRuc"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombresRaso"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoDoc"));
        colCelular.setCellValueFactory(new PropertyValueFactory<>("celular"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        configurarColumnaAcciones();
        cargarTabla();

        tblProveedores.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            if (p != null) { seleccionado = p; cargarFormulario(p); }
        });
    }

    private void cargarFormulario(Proveedor p) {
        txtDniRuc.setText(p.getDniRuc());
        txtNombre.setText(p.getNombresRaso());
        cmbTipoDoc.setValue(p.getTipoDoc());
        txtCelular.setText(p.getCelular());
        txtEmail.setText(p.getEmail());
        txtDireccion.setText(p.getDireccion());
    }

    @FXML
    public void guardar() {
        if (txtDniRuc.getText().isBlank() || txtNombre.getText().isBlank()) {
            mostrarAlerta("DNI/RUC y Nombre son obligatorios."); return;
        }
        Proveedor p = Proveedor.builder()
                .dniRuc(txtDniRuc.getText().trim())
                .nombresRaso(txtNombre.getText().trim())
                .tipoDoc(cmbTipoDoc.getValue())
                .celular(txtCelular.getText().trim())
                .email(txtEmail.getText().trim())
                .direccion(txtDireccion.getText().trim())
                .build();
        try {
            if (seleccionado == null) { repo.save(p); }
            else { p.setIdProveedor(seleccionado.getIdProveedor()); repo.update(p); }
            limpiar(); cargarTabla();
        } catch (Exception e) { mostrarAlerta("Error: " + e.getMessage()); }
    }

    @FXML
    public void limpiar() {
        txtDniRuc.clear(); txtNombre.clear(); txtCelular.clear();
        txtEmail.clear(); txtDireccion.clear(); txtBuscar.clear();
        cmbTipoDoc.getSelectionModel().selectFirst();
        seleccionado = null;
        tblProveedores.getSelectionModel().clearSelection();
        cargarTabla();
    }

    @FXML
    public void buscar() {
        String f = txtBuscar.getText().toLowerCase();
        List<Proveedor> filtrados = repo.findAll().stream()
                .filter(p -> p.getNombresRaso().toLowerCase().contains(f)
                          || p.getDniRuc().toLowerCase().contains(f)).toList();
        datos.setAll(filtrados);
    }

    private void cargarTabla() { datos.setAll(repo.findAll()); tblProveedores.setItems(datos); }

    private void configurarColumnaAcciones() {
        colAccion.setCellFactory(col -> new TableCell<>() {
            final Button btnE = new Button("✏ Editar");
            final Button btnD = new Button("🗑 Eliminar");
            final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(6, btnE, btnD);
            {
                btnE.setStyle("-fx-background-color:#2563EB;-fx-text-fill:white;-fx-padding:3 8;");
                btnD.setStyle("-fx-background-color:#EF4444;-fx-text-fill:white;-fx-padding:3 8;");
                btnE.setOnAction(e -> {
                    Proveedor p = getTableView().getItems().get(getIndex());
                    seleccionado = p; cargarFormulario(p);
                });
                btnD.setOnAction(e -> {
                    Proveedor p = getTableView().getItems().get(getIndex());
                    Alert al = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Eliminar a " + p.getNombresRaso() + "?", ButtonType.YES, ButtonType.NO);
                    al.setHeaderText(null);
                    if (al.showAndWait().filter(r -> r == ButtonType.YES).isPresent()) {
                        repo.deleteById(p.getIdProveedor()); cargarTabla();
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
