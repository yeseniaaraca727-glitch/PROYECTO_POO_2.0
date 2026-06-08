package pe.edu.upeu.syselectrotech.repository;

import pe.edu.upeu.syselectrotech.model.Marca;
import java.sql.*;

public class MarcaRepository extends AbstractJpaRepository<Marca, Long> {

    @Override protected String getTableName() { return "upeu_marca"; }
    @Override protected String getPkColumn()  { return "id_marca"; }

    @Override
    protected Marca insert(Connection conn, Marca m) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO upeu_marca(nombre) VALUES (?)", m.getNombre());
        m.setIdMarca(id);
        return m;
    }

    @Override
    protected Marca updateRow(Connection conn, Marca m) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_marca SET nombre=? WHERE id_marca=?",
                m.getNombre(), m.getIdMarca());
        return m;
    }

    @Override
    protected Marca mapRow(ResultSet rs) throws SQLException {
        return Marca.builder()
                .idMarca(rs.getLong("id_marca"))
                .nombre(rs.getString("nombre"))
                .build();
    }
}
