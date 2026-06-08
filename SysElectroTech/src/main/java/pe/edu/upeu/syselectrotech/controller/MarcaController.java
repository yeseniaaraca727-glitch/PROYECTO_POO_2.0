package pe.edu.upeu.syselectrotech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.model.Marca;
import pe.edu.upeu.syselectrotech.repository.MarcaRepository;

import java.util.List;
import java.util.Optional;

public class MarcaController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Marca> tblMarcas;
    @FXML private TableColumn<Marca, Long>   colId;
    @FXML private TableColumn<Marca, String> colNombre;
    @FXML private TableColumn<Marca, Void>   colAccion;

    private final MarcaRepository repo;
    private final ObservableList<Marca> datos = FXCollections.observableArrayList();
    private Marca seleccionado = null;

    public MarcaController(MarcaRepository repo) { this.repo = repo; }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idMarca"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        configurarColumnaAcciones();
        cargarTabla();
        tblMarcas.getSelectionModel().selectedItemProperty().addListener((obs, old, nuevo) -> {
            if (nuevo != null) { seleccionado = nuevo; txtNombre.setText(nuevo.getNombre()); }
        });
    }

    @FXML
    public void guardar() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) { mostrarAlerta("El nombre no puede estar vacío."); return; }
        try {
            if (seleccionado == null) {
                repo.save(Marca.builder().nombre(nombre).build());
            } else {
                seleccionado.setNombre(nombre);
                repo.update(seleccionado);
            }
            limpiar(); cargarTabla();
        } catch (Exception e) { mostrarAlerta("Error: " + e.getMessage()); }
    }

    @FXML
    public void limpiar() {
        txtNombre.clear(); txtBuscar.clear(); seleccionado = null;
        tblMarcas.getSelectionModel().clearSelection(); cargarTabla();
    }

    @FXML
    public void buscar() {
        String filtro = txtBuscar.getText().toLowerCase();
        List<Marca> filtradas = repo.findAll().stream()
                .filter(m -> m.getNombre().toLowerCase().contains(filtro)).toList();
        datos.setAll(filtradas);
    }

    private void cargarTabla() { datos.setAll(repo.findAll()); tblMarcas.setItems(datos); }

    private void configurarColumnaAcciones() {
        colAccion.setCellFactory(col -> new TableCell<>() {
            final Button btnEditar   = new Button("✏ Editar");
            final Button btnEliminar = new Button("🗑 Eliminar");
            final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(6, btnEditar, btnEliminar);
            {
                btnEditar.setStyle("-fx-background-color:#2563EB;-fx-text-fill:white;-fx-font-size:11px;-fx-padding:3 8;");
                btnEliminar.setStyle("-fx-background-color:#EF4444;-fx-text-fill:white;-fx-font-size:11px;-fx-padding:3 8;");
                btnEditar.setOnAction(e -> {
                    Marca m = getTableView().getItems().get(getIndex());
                    seleccionado = m; txtNombre.setText(m.getNombre());
                });
                btnEliminar.setOnAction(e -> {
                    Marca m = getTableView().getItems().get(getIndex());
                    Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Eliminar \"" + m.getNombre() + "\"?", ButtonType.YES, ButtonType.NO);
                    c.setHeaderText(null);
                    Optional<ButtonType> r = c.showAndWait();
                    if (r.isPresent() && r.get() == ButtonType.YES) {
                        repo.deleteById(m.getIdMarca()); cargarTabla();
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
