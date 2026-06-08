package pe.edu.upeu.syselectrotech.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.config.DatabaseConfig;

import java.sql.*;
import java.time.LocalDate;

public class ReporteController {

    @FXML private ComboBox<String> cbTipoReporte;
    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private TextField txtFiltro;
    @FXML private Label lblVentas;
    @FXML private Label lblCompras;
    @FXML private Label lblMargen;
    @FXML private LineChart<String, Number> chartMensual;
    @FXML private PieChart chartCategorias;
    @FXML private TableView<ReporteRow> tblReporte;
    @FXML private TableColumn<ReporteRow, String> colFecha;
    @FXML private TableColumn<ReporteRow, String> colOperacion;
    @FXML private TableColumn<ReporteRow, String> colDocumento;
    @FXML private TableColumn<ReporteRow, String> colNombre;
    @FXML private TableColumn<ReporteRow, String> colTotal;
    @FXML private TableColumn<ReporteRow, String> colEstado;

    private final ObservableList<ReporteRow> reporte = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbTipoReporte.setItems(FXCollections.observableArrayList("Ventas", "Inventario"));
        cbTipoReporte.getSelectionModel().selectFirst();
        dpDesde.setValue(LocalDate.now().minusMonths(1));
        dpHasta.setValue(LocalDate.now());

        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colOperacion.setCellValueFactory(new PropertyValueFactory<>("operacion"));
        colDocumento.setCellValueFactory(new PropertyValueFactory<>("documento"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTotal.setCellValueFactory(row -> new SimpleStringProperty(moneda(row.getValue().getTotal())));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tblReporte.setItems(reporte);

        consultarReporte();
    }

    @FXML
    private void consultarReporte() {
        String tipo = cbTipoReporte.getValue();
        if ("Inventario".equals(tipo)) {
            cargarInventario();
        } else {
            cargarVentas();
        }
        cargarKpis();
        cargarGraficoMensual();
        cargarGraficoCategorias();
    }

    private void cargarVentas() {
        reporte.clear();
        String sql = """
                SELECT v.fecha_gener,
                       v.serie,
                       v.num_doc,
                       c.nombres AS cliente,
                       p.nombre AS producto,
                       vd.cantidad,
                       vd.subtotal
                FROM upeu_venta v
                JOIN upeu_cliente c ON c.dniruc = v.dniruc
                JOIN upeu_venta_detalle vd ON vd.id_venta = v.id_venta
                JOIN upeu_producto p ON p.id_producto = vd.id_producto
                WHERE v.fecha_gener BETWEEN ? AND ?
                  AND (LOWER(c.nombres) LIKE ? OR LOWER(v.num_doc) LIKE ? OR LOWER(v.serie) LIKE ? OR LOWER(p.nombre) LIKE ?)
                ORDER BY v.fecha_gener DESC, v.id_venta DESC, vd.id_venta_detalle DESC
                """;
        String filtro = "%" + txtFiltro.getText().trim().toLowerCase() + "%";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde()));
            ps.setDate(2, Date.valueOf(hasta()));
            ps.setString(3, filtro);
            ps.setString(4, filtro);
            ps.setString(5, filtro);
            ps.setString(6, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reporte.add(new ReporteRow(
                            rs.getDate("fecha_gener").toString(),
                            "Venta",
                            rs.getString("serie") + "-" + rs.getString("num_doc"),
                            rs.getString("cliente") + " | " + rs.getString("producto"),
                            rs.getDouble("subtotal"),
                            "Cant.: " + rs.getDouble("cantidad")));
                }
            }
        } catch (SQLException ex) {
            alerta("No se pudo consultar el reporte: " + ex.getMessage());
        }
    }

    private void cargarInventario() {
        reporte.clear();
        String filtro = "%" + txtFiltro.getText().trim().toLowerCase() + "%";
        String sql = """
                SELECT p.nombre, m.nombre AS marca, c.nombre AS categoria, p.pu, p.stock
                FROM upeu_producto p
                LEFT JOIN upeu_marca m ON m.id_marca = p.id_marca
                LEFT JOIN upeu_categoria c ON c.id_categoria = p.id_categoria
                WHERE LOWER(p.nombre) LIKE ? OR LOWER(m.nombre) LIKE ? OR LOWER(c.nombre) LIKE ?
                ORDER BY p.nombre
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reporte.add(new ReporteRow(
                            LocalDate.now().toString(),
                            "Inventario",
                            rs.getString("categoria"),
                            rs.getString("nombre") + " - " + rs.getString("marca"),
                            rs.getDouble("pu") * rs.getDouble("stock"),
                            rs.getDouble("stock") > 0 ? "Stock: " + rs.getDouble("stock") : "Sin stock"));
                }
            }
        } catch (SQLException ex) {
            alerta("No se pudo consultar inventario: " + ex.getMessage());
        }
    }

    private void cargarKpis() {
        lblVentas.setText(moneda(suma("SELECT COALESCE(SUM(preciototal),0) FROM upeu_venta WHERE fecha_gener BETWEEN ? AND ?")));
        lblCompras.setText(moneda(valorInventario()));
        double ventas = valorMoneda(lblVentas.getText());
        double compras = valorMoneda(lblCompras.getText());
        double margen = ventas <= 0 ? 0 : ((ventas - compras) / ventas) * 100;
        lblMargen.setText(String.format("%.0f%%", margen));
    }

    private void cargarGraficoMensual() {
        chartMensual.getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        String sql = """
                SELECT FORMATDATETIME(fecha_gener, 'yyyy-MM') AS mes, SUM(preciototal) AS total
                FROM upeu_venta
                WHERE fecha_gener BETWEEN ? AND ?
                GROUP BY FORMATDATETIME(fecha_gener, 'yyyy-MM')
                ORDER BY mes
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde()));
            ps.setDate(2, Date.valueOf(hasta()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    serie.getData().add(new XYChart.Data<>(rs.getString("mes"), rs.getDouble("total")));
                }
            }
        } catch (SQLException ex) {
            alerta("No se pudo cargar grafico mensual: " + ex.getMessage());
        }
        chartMensual.getData().add(serie);
    }

    private void cargarGraficoCategorias() {
        chartCategorias.getData().clear();
        String sql = """
                SELECT c.nombre, COALESCE(SUM(vd.subtotal), 0) AS total
                FROM upeu_venta_detalle vd
                JOIN upeu_producto p ON p.id_producto = vd.id_producto
                JOIN upeu_categoria c ON c.id_categoria = p.id_categoria
                JOIN upeu_venta v ON v.id_venta = vd.id_venta
                WHERE v.fecha_gener BETWEEN ? AND ?
                GROUP BY c.nombre
                ORDER BY total DESC
                """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde()));
            ps.setDate(2, Date.valueOf(hasta()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    chartCategorias.getData().add(new PieChart.Data(rs.getString("nombre"), rs.getDouble("total")));
                }
            }
        } catch (SQLException ex) {
            alerta("No se pudo cargar grafico por categoria: " + ex.getMessage());
        }
    }

    private double suma(String sql) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde()));
            ps.setDate(2, Date.valueOf(hasta()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException ex) {
            alerta("No se pudieron calcular indicadores: " + ex.getMessage());
        }
        return 0;
    }

    private double valorInventario() {
        String sql = "SELECT COALESCE(SUM(pu * stock), 0) FROM upeu_producto";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            alerta("No se pudo calcular inventario: " + ex.getMessage());
        }
        return 0;
    }

    private LocalDate desde() {
        return dpDesde.getValue() == null ? LocalDate.now().minusMonths(1) : dpDesde.getValue();
    }

    private LocalDate hasta() {
        return dpHasta.getValue() == null ? LocalDate.now() : dpHasta.getValue();
    }

    private String moneda(double valor) {
        return String.format("S/ %.2f", valor);
    }

    private double valorMoneda(String texto) {
        try {
            return Double.parseDouble(texto.replace("S/", "").trim());
        } catch (Exception ex) {
            return 0;
        }
    }

    private void alerta(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK).showAndWait();
    }

    public static class ReporteRow {
        private final String fecha;
        private final String operacion;
        private final String documento;
        private final String nombre;
        private final double total;
        private final String estado;

        public ReporteRow(String fecha, String operacion, String documento, String nombre, double total, String estado) {
            this.fecha = fecha;
            this.operacion = operacion;
            this.documento = documento;
            this.nombre = nombre;
            this.total = total;
            this.estado = estado;
        }

        public String getFecha() { return fecha; }
        public String getOperacion() { return operacion; }
        public String getDocumento() { return documento; }
        public String getNombre() { return nombre; }
        public double getTotal() { return total; }
        public String getEstado() { return estado; }
    }
}
