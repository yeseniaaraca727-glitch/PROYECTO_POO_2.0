package pe.edu.upeu.syselectrotech.repository;

import pe.edu.upeu.syselectrotech.model.*;
import java.sql.*;
import java.util.List;

public class ProductoRepository extends AbstractJpaRepository<Producto, Long> {

    @Override protected String getTableName() { return "upeu_producto"; }
    @Override protected String getPkColumn()  { return "id_producto"; }

    private static final String SELECT_JOIN =
            "SELECT p.*, c.nombre AS cat_nombre, m.nombre AS marc_nombre, u.nombre_medida " +
            "FROM upeu_producto p " +
            "LEFT JOIN upeu_categoria c   ON p.id_categoria = c.id_categoria " +
            "LEFT JOIN upeu_marca m        ON p.id_marca     = m.id_marca " +
            "LEFT JOIN upeu_unid_medida u  ON p.id_unidad    = u.id_unidad ";

    @Override
    public List<Producto> findAll() { return executeQuery(SELECT_JOIN); }

    @Override
    protected Producto insert(Connection conn, Producto p) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO upeu_producto(nombre,pu,puold,utilidad,stock,stockold,id_categoria,id_marca,id_unidad) VALUES (?,?,?,?,?,?,?,?,?)",
                p.getNombre(), p.getPu(), p.getPuOld(), p.getUtilidad(),
                p.getStock(), p.getStockOld(),
                p.getCategoria()    != null ? p.getCategoria().getIdCategoria()   : null,
                p.getMarca()        != null ? p.getMarca().getIdMarca()           : null,
                p.getUnidadMedida() != null ? p.getUnidadMedida().getIdUnidad()   : null);
        p.setIdProducto(id);
        return p;
    }

    @Override
    protected Producto updateRow(Connection conn, Producto p) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_producto SET nombre=?,pu=?,puold=?,utilidad=?,stock=?,stockold=?,id_categoria=?,id_marca=?,id_unidad=? WHERE id_producto=?",
                p.getNombre(), p.getPu(), p.getPuOld(), p.getUtilidad(),
                p.getStock(), p.getStockOld(),
                p.getCategoria()    != null ? p.getCategoria().getIdCategoria()   : null,
                p.getMarca()        != null ? p.getMarca().getIdMarca()           : null,
                p.getUnidadMedida() != null ? p.getUnidadMedida().getIdUnidad()   : null,
                p.getIdProducto());
        return p;
    }

    @Override
    protected Producto mapRow(ResultSet rs) throws SQLException {
        return Producto.builder()
                .idProducto(rs.getLong("id_producto"))
                .nombre(rs.getString("nombre"))
                .pu(rs.getDouble("pu"))
                .puOld(rs.getDouble("puold"))
                .utilidad(rs.getDouble("utilidad"))
                .stock(rs.getDouble("stock"))
                .stockOld(rs.getDouble("stockold"))
                .categoria(Categoria.builder()
                        .idCategoria(rs.getLong("id_categoria"))
                        .nombre(rs.getString("cat_nombre")).build())
                .marca(Marca.builder()
                        .idMarca(rs.getLong("id_marca"))
                        .nombre(rs.getString("marc_nombre")).build())
                .unidadMedida(UnidadMedida.builder()
                        .idUnidad(rs.getLong("id_unidad"))
                        .nombreMedida(rs.getString("nombre_medida")).build())
                .build();
    }
}
