package pe.edu.upeu.syselectrotech.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.config.DatabaseConfig;
import pe.edu.upeu.syselectrotech.dto.SessionManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

public class VentaController {

    @FXML private ComboBox<ClienteOption> cbCliente;
    @FXML private ComboBox<ProductoOption> cbProducto;
    @FXML private TextField txtSerie;
    @FXML private TextField txtNumero;
    @FXML private TextField txtCantidad;
    @FXML private Label lblSubtotal;
    @FXML private Label lblIgv;
    @FXML private Label lblTotal;
    @FXML private TableView<CarritoRow> tblCarrito;
    @FXML private TableColumn<CarritoRow, String> colProducto;
    @FXML private TableColumn<CarritoRow, String> colMarca;
    @FXML private TableColumn<CarritoRow, Double> colCantidad;
    @FXML private TableColumn<CarritoRow, String> colPrecio;
    @FXML private TableColumn<CarritoRow, String> colImporte;
    @FXML private TableColumn<CarritoRow, Void> colAcciones;

    private final ObservableList<CarritoRow> carrito = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        txtSerie.setText("B001");
        txtCantidad.setText("1");
        txtNumero.setText(generarNumeroSiguiente());

        colProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(row -> new SimpleStringProperty(moneda(row.getValue().getPrecio())));
        colImporte.setCellValueFactory(row -> new SimpleStringProperty(moneda(row.getValue().getImporte())));
        configurarColumnaAcciones();

        tblCarrito.setItems(carrito);
        cargarClientes();
        cargarProductos();
        actualizarTotales();
    }

    @FXML
    private void agregarProducto() {
        ProductoOption producto = cbProducto.getValue();
        if (producto == null) {
            alerta("Selecciona un producto.");
            return;
        }

        double cantidad = leerCantidad();
        if (cantidad <= 0) {
            alerta("Ingresa una cantidad mayor a cero.");
            return;
        }
        if (cantidad > producto.stock()) {
            alerta("Stock insuficiente. Disponible: " + producto.stock());
            return;
        }

        Optional<CarritoRow> existente = carrito.stream()
                .filter(item -> item.getProductoId() == producto.id())
                .findFirst();

        if (existente.isPresent()) {
            CarritoRow row = existente.get();
            double nuevaCantidad = row.getCantidad() + cantidad;
            if (nuevaCantidad > producto.stock()) {
                alerta("Stock insuficiente. Disponible: " + producto.stock());
                return;
            }
            row.setCantidad(nuevaCantidad);
            tblCarrito.refresh();
        } else {
            carrito.add(new CarritoRow(producto.id(), producto.nombre(), producto.marca(), cantidad, producto.precio()));
        }

        cbProducto.getSelectionModel().clearSelection();
        txtCantidad.setText("1");
        actualizarTotales();
    }

    @FXML
    private void limpiarCarrito() {
        carrito.clear();
        actualizarTotales();
    }

    @FXML
    private void registrarVenta() {
        if (cbCliente.getValue() == null) {
            alerta("Selecciona un cliente.");
            return;
        }
        if (carrito.isEmpty()) {
            alerta("Agrega al menos un producto al carrito.");
            return;
        }

        String serie = txtSerie.getText().trim().isEmpty() ? "B001" : txtSerie.getText().trim();
        String numero = txtNumero.getText().trim().isEmpty() ? generarNumeroSiguiente() : txtNumero.getText().trim();
        double total = carrito.stream().mapToDouble(CarritoRow::getImporte).sum();
        double base = redondear(total / 1.18);
        double igv = redondear(total - base);

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long ventaId = insertarVenta(conn, base, igv, total, cbCliente.getValue().dniruc(), serie, numero);
                for (CarritoRow item : carrito) {
                    insertarDetalle(conn, ventaId, item);
                    descontarStock(conn, item);
                }
                conn.commit();
                alertaInfo("Venta registrada correctamente.");
                limpiarCarrito();
                cargarProductos();
                txtNumero.setText(generarNumeroSiguiente());
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception ex) {
            alerta("No se pudo registrar la venta: " + ex.getMessage());
        }
    }

    private long insertarVenta(Connection conn, double base, double igv, double total, String dniruc, String serie, String numero) throws SQLException {
        String sql = "INSERT INTO upeu_venta (preciobase, igv, preciototal, dniruc, id_usuario, num_doc, fecha_gener, serie, tipo_doc) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, base);
            ps.setDouble(2, igv);
            ps.setDouble(3, total);
            ps.setString(4, dniruc);
            ps.setLong(5, usuarioActual());
            ps.setString(6, numero);
            ps.setDate(7, Date.valueOf(LocalDate.now()));
            ps.setString(8, serie);
            ps.setString(9, "BOLETA");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se genero el codigo de venta.");
    }

    private void insertarDetalle(Connection conn, long ventaId, CarritoRow item) throws SQLException {
        String sql = "INSERT INTO upeu_venta_detalle (pu, cantidad, descuento, subtotal, id_venta, id_producto) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, item.getPrecio());
            ps.setDouble(2, item.getCantidad());
            ps.setDouble(3, 0.0);
            ps.setDouble(4, item.getImporte());
            ps.setLong(5, ventaId);
            ps.setLong(6, item.getProductoId());
            ps.executeUpdate();
        }
    }

    private void descontarStock(Connection conn, CarritoRow item) throws SQLException {
        String sql = "UPDATE upeu_producto SET stock = stock - ? WHERE id_producto = ? AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, item.getCantidad());
            ps.setLong(2, item.getProductoId());
            ps.setDouble(3, item.getCantidad());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Stock insuficiente para " + item.getProducto());
            }
        }
    }

    private void cargarClientes() {
        ObservableList<ClienteOption> clientes = FXCollections.observableArrayList();
        String sql = "SELECT dniruc, nombres FROM upeu_cliente ORDER BY nombres";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new ClienteOption(rs.getString("dniruc"), rs.getString("nombres")));
            }
            cbCliente.setItems(clientes);
            if (!clientes.isEmpty()) cbCliente.getSelectionModel().selectFirst();
        } catch (SQLException ex) {
            alerta("No se pudieron cargar clientes: " + ex.getMessage());
        }
    }

    private void cargarProductos() {
        ObservableList<ProductoOption> productos = FXCollections.observableArrayList();
        String sql = """
                SELECT p.id_producto, p.nombre, p.pu, p.stock, m.nombre AS marca
                FROM upeu_producto p
                LEFT JOIN upeu_marca m ON m.id_marca = p.id_marca
                WHERE p.stock > 0
                ORDER BY p.nombre
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(new ProductoOption(
                        rs.getLong("id_producto"),
                        rs.getString("nombre"),
                        rs.getString("marca"),
                        rs.getDouble("pu"),
                        rs.getDouble("stock")));
            }
            cbProducto.setItems(productos);
        } catch (SQLException ex) {
            alerta("No se pudieron cargar productos: " + ex.getMessage());
        }
    }

    private void configurarColumnaAcciones() {
        colAcciones.setCellFactory(column -> new TableCell<>() {
            private final Button btn = new Button("Quitar");
            {
                btn.setOnAction(event -> {
                    CarritoRow item = getTableView().getItems().get(getIndex());
                    carrito.remove(item);
                    actualizarTotales();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void actualizarTotales() {
        double total = carrito.stream().mapToDouble(CarritoRow::getImporte).sum();
        double base = redondear(total / 1.18);
        double igv = redondear(total - base);
        lblSubtotal.setText(moneda(base));
        lblIgv.setText(moneda(igv));
        lblTotal.setText(moneda(total));
    }

    private String generarNumeroSiguiente() {
        String sql = "SELECT COALESCE(MAX(id_venta), 0) + 1 AS siguiente FROM upeu_venta";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return String.format("%06d", rs.getLong("siguiente"));
            }
        } catch (SQLException ignored) {
        }
        return "000001";
    }

    private double leerCantidad() {
        try {
            return Double.parseDouble(txtCantidad.getText().trim().replace(",", "."));
        } catch (Exception ex) {
            return 0;
        }
    }

    private long usuarioActual() {
        Long id = SessionManager.getInstance().getUserId();
        return id == null ? 1L : id;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private String moneda(double valor) {
        return String.format("S/ %.2f", valor);
    }

    private void alerta(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK).showAndWait();
    }

    private void alertaInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK).showAndWait();
    }

    public record ClienteOption(String dniruc, String nombre) {
        @Override public String toString() { return nombre + " - " + dniruc; }
    }

    public record ProductoOption(long id, String nombre, String marca, double precio, double stock) {
        @Override public String toString() { return nombre + " | " + marca + " | " + String.format("S/ %.2f", precio) + " | Stock: " + stock; }
    }

    public static class CarritoRow {
        private final long productoId;
        private final String producto;
        private final String marca;
        private double cantidad;
        private final double precio;

        public CarritoRow(long productoId, String producto, String marca, double cantidad, double precio) {
            this.productoId = productoId;
            this.producto = producto;
            this.marca = marca == null ? "" : marca;
            this.cantidad = cantidad;
            this.precio = precio;
        }

        public long getProductoId() { return productoId; }
        public String getProducto() { return producto; }
        public String getMarca() { return marca; }
        public double getCantidad() { return cantidad; }
        public void setCantidad(double cantidad) { this.cantidad = cantidad; }
        public double getPrecio() { return precio; }
        public double getImporte() { return precio * cantidad; }
    }
}
