package pe.edu.upeu.syselectrotech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.enums.TipoDocumento;
import pe.edu.upeu.syselectrotech.model.Cliente;
import pe.edu.upeu.syselectrotech.repository.ClienteRepository;

import java.util.List;

public class ClienteController {

    @FXML private TextField txtDniRuc, txtNombres, txtRepLegal, txtBuscar;
    @FXML private ComboBox<TipoDocumento> cmbTipoDoc;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colDniRuc, colNombres, colRepLegal, colTipo;
    @FXML private TableColumn<Cliente, Void>   colAccion;

    private final ClienteRepository repo;
    private final ObservableList<Cliente> datos = FXCollections.observableArrayList();
    private Cliente seleccionado = null;

    public ClienteController(ClienteRepository repo) { this.repo = repo; }

    @FXML
    public void initialize() {
        cmbTipoDoc.setItems(FXCollections.observableArrayList(TipoDocumento.values()));
        cmbTipoDoc.getSelectionModel().selectFirst();

        colDniRuc.setCellValueFactory(new PropertyValueFactory<>("dniruc"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colRepLegal.setCellValueFactory(new PropertyValueFactory<>("repLegal"));
        colTipo.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getTipoDocumento() != null ? cd.getValue().getTipoDocumento().name() : ""));
        configurarColumnaAcciones();
        cargarTabla();

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, old, c) -> {
            if (c != null) { seleccionado = c; cargarFormulario(c); }
        });
    }

    private void cargarFormulario(Cliente c) {
        txtDniRuc.setText(c.getDniruc());
        txtNombres.setText(c.getNombres());
        txtRepLegal.setText(c.getRepLegal());
        cmbTipoDoc.setValue(c.getTipoDocumento());
    }

    @FXML
    public void guardar() {
        if (txtDniRuc.getText().isBlank() || txtNombres.getText().isBlank()) {
            mostrarAlerta("DNI/RUC y Nombres son obligatorios."); return;
        }
        Cliente c = Cliente.builder()
                .dniruc(txtDniRuc.getText().trim())
                .nombres(txtNombres.getText().trim())
                .repLegal(txtRepLegal.getText().trim())
                .tipoDocumento(cmbTipoDoc.getValue())
                .build();
        try {
            if (seleccionado == null) { repo.save(c); }
            else { repo.update(c); }
            limpiar(); cargarTabla();
        } catch (Exception e) { mostrarAlerta("Error: " + e.getMessage()); }
    }

    @FXML
    public void limpiar() {
        txtDniRuc.clear(); txtNombres.clear(); txtRepLegal.clear(); txtBuscar.clear();
        cmbTipoDoc.getSelectionModel().selectFirst();
        seleccionado = null;
        tblClientes.getSelectionModel().clearSelection();
        cargarTabla();
    }

    @FXML
    public void buscar() {
        String f = txtBuscar.getText().toLowerCase();
        List<Cliente> filtrados = repo.findAll().stream()
                .filter(c -> c.getNombres().toLowerCase().contains(f)
                          || c.getDniruc().toLowerCase().contains(f)).toList();
        datos.setAll(filtrados);
    }

    private void cargarTabla() { datos.setAll(repo.findAll()); tblClientes.setItems(datos); }

    private void configurarColumnaAcciones() {
        colAccion.setCellFactory(col -> new TableCell<>() {
            final Button btnE = new Button("✏ Editar");
            final Button btnD = new Button("🗑 Eliminar");
            final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(6, btnE, btnD);
            {
                btnE.setStyle("-fx-background-color:#2563EB;-fx-text-fill:white;-fx-padding:3 8;");
                btnD.setStyle("-fx-background-color:#EF4444;-fx-text-fill:white;-fx-padding:3 8;");
                btnE.setOnAction(e -> {
                    Cliente c = getTableView().getItems().get(getIndex());
                    seleccionado = c; cargarFormulario(c);
                });
                btnD.setOnAction(e -> {
                    Cliente c = getTableView().getItems().get(getIndex());
                    Alert al = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Eliminar a " + c.getNombres() + "?", ButtonType.YES, ButtonType.NO);
                    al.setHeaderText(null);
                    if (al.showAndWait().filter(r -> r == ButtonType.YES).isPresent()) {
                        repo.deleteById(c.getDniruc()); cargarTabla();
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
