package com.storagecraft.storagecraft.repository;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.storagecraft.storagecraft.model.ItemInventario;

@Repository
public class JdbcItemRepository implements ItemRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ItemInventario> itemRowMapper = (rs, rowNum) -> new ItemInventario(
            rs.getInt("id_inventario"),
            rs.getString("nombre_item"),
            rs.getString("nombre_categoria"),
            rs.getString("nombre_almacen"),
            rs.getString("nombre_seccion"),
            rs.getString("tipo_cofre"),
            rs.getInt("cantidad_actual")
    );

    public JdbcItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ItemInventario> findAll() {
        String sql = "SELECT id_inventario, nombre_item, nombre_categoria, nombre_almacen, "
                + "nombre_seccion, tipo_cofre, cantidad_actual "
                + "FROM vw_items_inventario ORDER BY id_inventario ASC";
        return jdbcTemplate.query(sql, itemRowMapper);
    }

    @Override
    public Optional<ItemInventario> findById(Integer id) {
        String sql = "SELECT id_inventario, nombre_item, nombre_categoria, nombre_almacen, "
                + "nombre_seccion, tipo_cofre, cantidad_actual "
                + "FROM vw_items_inventario WHERE id_inventario = ?";
        List<ItemInventario> lista = jdbcTemplate.query(sql, itemRowMapper, id);
        return lista.stream().findFirst();
    }

    @Override
    public String adicionar(ItemInventario item, String usuario) {
        return jdbcTemplate.execute(
                (Connection connection) -> {
                    CallableStatement callableStatement = connection.prepareCall(
                            "{CALL sp_adicionar_item(?, ?, ?, ?, ?, ?, ?, ?, ?)}"
                    );
                    callableStatement.setString(1, item.getNombre().trim());
                    callableStatement.setString(2, item.getCategoria().trim());
                    callableStatement.setString(3, item.getAlmacen().trim());
                    callableStatement.setString(4, item.getSeccion().trim());
                    callableStatement.setString(5, item.getCofre().trim());
                    callableStatement.setInt(6, item.getCantidad());
                    callableStatement.setString(7, usuario);
                    callableStatement.registerOutParameter(8, Types.INTEGER);
                    callableStatement.registerOutParameter(9, Types.VARCHAR);
                    return callableStatement;
                },
                (CallableStatement callableStatement) -> {
                    callableStatement.execute();
                    int codigo = callableStatement.getInt(8);
                    String mensaje = callableStatement.getString(9);
                    return codigo == 1 ? null : mensaje;
                }
        );
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM INVENTARIO_ALMACEN WHERE id_inventario = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}