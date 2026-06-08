package pe.edu.upeu.syselectrotech.repository;

import pe.edu.upeu.syselectrotech.enums.TipoDocumento;
import pe.edu.upeu.syselectrotech.model.Cliente;
import java.sql.*;

public class ClienteRepository extends AbstractJpaRepository<Cliente, String> {

    @Override protected String getTableName() { return "upeu_cliente"; }
    @Override protected String getPkColumn()  { return "dniruc"; }

    @Override
    protected Cliente insert(Connection conn, Cliente c) throws SQLException {
        executeUpdate(conn,
                "INSERT INTO upeu_cliente(dniruc,nombres,tipo_documento,rep_legal) VALUES (?,?,?,?)",
                c.getDniruc(), c.getNombres(),
                c.getTipoDocumento() != null ? c.getTipoDocumento().name() : "",
                c.getRepLegal());
        return c;
    }

    @Override
    protected Cliente updateRow(Connection conn, Cliente c) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_cliente SET nombres=?,tipo_documento=?,rep_legal=? WHERE dniruc=?",
                c.getNombres(),
                c.getTipoDocumento() != null ? c.getTipoDocumento().name() : "",
                c.getRepLegal(), c.getDniruc());
        return c;
    }

    @Override
    protected Cliente mapRow(ResultSet rs) throws SQLException {
        String tipoStr = rs.getString("tipo_documento");
        TipoDocumento tipo = null;
        try { tipo = TipoDocumento.valueOf(tipoStr); } catch (Exception ignored) {}
        return Cliente.builder()
                .dniruc(rs.getString("dniruc"))
                .nombres(rs.getString("nombres"))
                .repLegal(rs.getString("rep_legal"))
                .tipoDocumento(tipo)
                .build();
    }
}
