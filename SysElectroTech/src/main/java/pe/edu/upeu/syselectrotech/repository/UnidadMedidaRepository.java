package pe.edu.upeu.syselectrotech.repository;

import pe.edu.upeu.syselectrotech.model.UnidadMedida;
import java.sql.*;

public class UnidadMedidaRepository extends AbstractJpaRepository<UnidadMedida, Long> {

    @Override protected String getTableName() { return "upeu_unid_medida"; }
    @Override protected String getPkColumn()  { return "id_unidad"; }

    @Override
    protected UnidadMedida insert(Connection conn, UnidadMedida u) throws SQLException {
        long id = executeInsertGetKey(conn,
                "INSERT INTO upeu_unid_medida(nombre_medida) VALUES (?)", u.getNombreMedida());
        u.setIdUnidad(id);
        return u;
    }

    @Override
    protected UnidadMedida updateRow(Connection conn, UnidadMedida u) throws SQLException {
        executeUpdate(conn,
                "UPDATE upeu_unid_medida SET nombre_medida=? WHERE id_unidad=?",
                u.getNombreMedida(), u.getIdUnidad());
        return u;
    }

    @Override
    protected UnidadMedida mapRow(ResultSet rs) throws SQLException {
        return UnidadMedida.builder()
                .idUnidad(rs.getLong("id_unidad"))
                .nombreMedida(rs.getString("nombre_medida"))
                .build();
    }
}
