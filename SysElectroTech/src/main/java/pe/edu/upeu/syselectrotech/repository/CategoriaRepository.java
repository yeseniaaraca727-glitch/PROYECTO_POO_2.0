package pe.edu.upeu.syselectrotech.repository;

import pe.edu.upeu.syselectrotech.model.Categoria;
import java.sql.*;

public class CategoriaRepository extends AbstractJpaRepository<Categoria, Long> {

    @Override protected String getTableName() { return "upeu_categoria"; }
    @Override protected String getPkColumn()  { return "id_categoria"; }

    @Override
    protected Categoria insert(Connection conn, Categoria c) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO upeu_categoria(nombre) VALUES (?)", c.getNombre());
        c.setIdCategoria(id);
        return c;
    }

    @Override
    protected Categoria updateRow(Connection conn, Categoria c) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_categoria SET nombre=? WHERE id_categoria=?",
                c.getNombre(), c.getIdCategoria());
        return c;
    }

    @Override
    protected Categoria mapRow(ResultSet rs) throws SQLException {
        return Categoria.builder()
                .idCategoria(rs.getLong("id_categoria"))
                .nombre(rs.getString("nombre"))
                .build();
    }
}
