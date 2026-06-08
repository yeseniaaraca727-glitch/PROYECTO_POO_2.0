package pe.edu.upeu.syselectrotech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.model.Categoria;
import pe.edu.upeu.syselectrotech.repository.CategoriaRepository;

import java.util.List;
import java.util.Optional;

public class CategoriaController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Categoria> tblCategorias;
    @FXML private TableColumn<Categoria, Long>   colId;
    @FXML private TableColumn<Categoria, String> colNombre;
    @FXML private TableColumn<Categoria, Void>   colAccion;

    private final CategoriaRepository repo;
    private final ObservableList<Categoria> datos = FXCollections.observableArrayList();
    private Categoria seleccionado = null;

    public CategoriaController(CategoriaRepository repo) { this.repo = repo; }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idCategoria"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        configurarColumnaAcciones();
        cargarTabla();
        tblCategorias.getSelectionModel().selectedItemProperty().addListener((obs, old, nuevo) -> {
            if (nuevo != null) { seleccionado = nuevo; txtNombre.setText(nuevo.getNombre()); }
        });
    }

    @FXML
    public void guardar() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) { mostrarAlerta("El nombre no puede estar vacío."); return; }
        try {
            if (seleccionado == null) {
                repo.save(Categoria.builder().nombre(nombre).build());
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
        tblCategorias.getSelectionModel().clearSelection(); cargarTabla();
    }

    @FXML
    public void buscar() {
        String filtro = txtBuscar.getText().toLowerCase();
        List<Categoria> filtradas = repo.findAll().stream()
                .filter(c -> c.getNombre().toLowerCase().contains(filtro)).toList();
        datos.setAll(filtradas);
    }

    private void cargarTabla() { datos.setAll(repo.findAll()); tblCategorias.setItems(datos); }

    private void configurarColumnaAcciones() {
        colAccion.setCellFactory(col -> new TableCell<>() {
            final Button btnEditar   = new Button("✏ Editar");
            final Button btnEliminar = new Button("🗑 Eliminar");
            final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(6, btnEditar, btnEliminar);
            {
                btnEditar.setStyle("-fx-background-color:#2563EB;-fx-text-fill:white;-fx-font-size:11px;-fx-padding:3 8;");
                btnEliminar.setStyle("-fx-background-color:#EF4444;-fx-text-fill:white;-fx-font-size:11px;-fx-padding:3 8;");
                btnEditar.setOnAction(e -> {
                    Categoria c = getTableView().getItems().get(getIndex());
                    seleccionado = c; txtNombre.setText(c.getNombre());
                });
                btnEliminar.setOnAction(e -> {
                    Categoria c = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Eliminar \"" + c.getNombre() + "\"?", ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    Optional<ButtonType> result = confirm.showAndWait();
                    if (result.isPresent() && result.get() == ButtonType.YES) {
                        repo.deleteById(c.getIdCategoria()); cargarTabla();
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
