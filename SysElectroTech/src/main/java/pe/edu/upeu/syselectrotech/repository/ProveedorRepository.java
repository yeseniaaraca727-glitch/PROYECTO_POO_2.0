package pe.edu.upeu.syselectrotech.repository;

import pe.edu.upeu.syselectrotech.model.Proveedor;
import java.sql.*;

public class ProveedorRepository extends AbstractJpaRepository<Proveedor, Long> {

    @Override protected String getTableName() { return "upeu_proveedor"; }
    @Override protected String getPkColumn()  { return "id_proveedor"; }

    @Override
    protected Proveedor insert(Connection conn, Proveedor p) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO upeu_proveedor(dniruc,nombres_raso,tipo_doc,celular,email,direccion) VALUES (?,?,?,?,?,?)",
                p.getDniRuc(), p.getNombresRaso(), p.getTipoDoc(),
                p.getCelular(), p.getEmail(), p.getDireccion());
        p.setIdProveedor(id);
        return p;
    }

    @Override
    protected Proveedor updateRow(Connection conn, Proveedor p) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_proveedor SET dniruc=?,nombres_raso=?,tipo_doc=?,celular=?,email=?,direccion=? WHERE id_proveedor=?",
                p.getDniRuc(), p.getNombresRaso(), p.getTipoDoc(),
                p.getCelular(), p.getEmail(), p.getDireccion(), p.getIdProveedor());
        return p;
    }

    @Override
    protected Proveedor mapRow(ResultSet rs) throws SQLException {
        return Proveedor.builder()
                .idProveedor(rs.getLong("id_proveedor"))
                .dniRuc(rs.getString("dniruc"))
                .nombresRaso(rs.getString("nombres_raso"))
                .tipoDoc(rs.getString("tipo_doc"))
                .celular(rs.getString("celular"))
                .email(rs.getString("email"))
                .direccion(rs.getString("direccion"))
                .build();
    }
}
