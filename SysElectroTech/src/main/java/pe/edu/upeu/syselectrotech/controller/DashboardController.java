package pe.edu.upeu.syselectrotech.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.syselectrotech.dto.SessionManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardController {

    @FXML Label  lblFecha;
    @FXML Label  kpiVentasDia;
    @FXML Label  kpiVentasTrend;
    @FXML Label  kpiProductos;
    @FXML Label  kpiClientes;
    @FXML Label  kpiStockBajo;

    @FXML BarChart<String, Number>  barVentas;
    @FXML PieChart                  pieCategoria;

    @FXML TableView<VentaRow>      tblUltimasVentas;
    @FXML TableColumn<VentaRow,String> colFecha;
    @FXML TableColumn<VentaRow,String> colCliente;
    @FXML TableColumn<VentaRow,String> colTotal;
    @FXML TableColumn<VentaRow,String> colSerie;
    @FXML TableColumn<VentaRow,String> colEstado;

    @FXML
    public void initialize() {
        // Fecha
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM yyyy", new Locale("es", "PE"));
        lblFecha.setText("Hoy · " + LocalDate.now().format(fmt) +
                         " · Usuario: " + SessionManager.getInstance().getUserName());

        // KPIs de muestra
        kpiVentasDia.setText("S/ 4,850.00");
        kpiVentasTrend.setText("↑ 12 transacciones hoy");
        kpiProductos.setText("148");
        kpiClientes.setText("37");
        kpiStockBajo.setText("5");

        // BarChart — Ventas por mes (datos de muestra)
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Ventas S/");
        String[] meses = {"Ene","Feb","Mar","Abr","May","Jun"};
        double[] vals  = {3200, 4100, 5400, 3800, 6200, 4850};
        for (int i = 0; i < meses.length; i++)
            series.getData().add(new XYChart.Data<>(meses[i], vals[i]));
        barVentas.getData().add(series);
        barVentas.getStyleClass().add("bar-chart");

        // PieChart — por categoría (datos de muestra)
        pieCategoria.getData().addAll(
            new PieChart.Data("Laptops",     35),
            new PieChart.Data("Celulares",   28),
            new PieChart.Data("Accesorios",  18),
            new PieChart.Data("Tablets",     10),
            new PieChart.Data("Componentes",  9)
        );

        // Tabla últimas ventas
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colSerie.setCellValueFactory(new PropertyValueFactory<>("serie"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        tblUltimasVentas.setItems(FXCollections.observableArrayList(
            new VentaRow("01/06/2026 09:12","Juan Pérez",       "S/ 2,400.00","001-0001","✅ Completado"),
            new VentaRow("01/06/2026 10:05","María García",     "S/   850.00","001-0002","✅ Completado"),
            new VentaRow("01/06/2026 11:30","Empresa TechSAC",  "S/ 1,600.00","001-0003","✅ Completado"),
            new VentaRow("01/06/2026 12:48","Carlos López",     "S/ 1,200.00","001-0004","🕐 Pendiente"),
            new VentaRow("31/05/2026 17:20","Ana Mamani",       "S/   320.00","001-0005","✅ Completado")
        ));
    }

    // DTO para la tabla
    public static class VentaRow {
        private final String fecha, cliente, total, serie, estado;
        public VentaRow(String f, String c, String t, String s, String e) {
            fecha=f; cliente=c; total=t; serie=s; estado=e;
        }
        public String getFecha()   { return fecha; }
        public String getCliente() { return cliente; }
        public String getTotal()   { return total; }
        public String getSerie()   { return serie; }
        public String getEstado()  { return estado; }
    }
}
