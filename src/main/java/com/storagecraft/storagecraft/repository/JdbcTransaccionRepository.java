package com.storagecraft.storagecraft.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.storagecraft.storagecraft.model.TransaccionInventario;

@Repository
public class JdbcTransaccionRepository implements TransaccionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<TransaccionInventario> transaccionRowMapper = (rs, rowNum) -> {
        Timestamp fecha = rs.getTimestamp("fecha_hora");
        LocalDateTime fechaHora = fecha != null ? fecha.toLocalDateTime() : LocalDateTime.now();
        return new TransaccionInventario(
                rs.getInt("id_transaccion"),
                rs.getString("nombre_usuario"),
                rs.getString("nombre_item"),
                rs.getString("tipo_operacion"),
                rs.getInt("cantidad"),
                fechaHora
        );
    };

    public JdbcTransaccionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TransaccionInventario> findAll() {
        String sql = "SELECT id_transaccion, nombre_usuario, nombre_item, "
                + "tipo_operacion, cantidad, fecha_hora "
                + "FROM vw_transacciones_inventario";
        return jdbcTemplate.query(sql, transaccionRowMapper);
    }

    @Override
    public TransaccionInventario save(TransaccionInventario transaccion) {
        List<Integer> jugadores = jdbcTemplate.queryForList(
                "SELECT id_jugador FROM JUGADORES WHERE nombre_usuario = ? LIMIT 1",
                Integer.class,
                transaccion.getJugador()
        );
        if (jugadores.isEmpty()) {
            jugadores = jdbcTemplate.queryForList(
                    "SELECT id_jugador FROM JUGADORES WHERE nombre_usuario = 'admin' LIMIT 1",
                    Integer.class
            );
        }

        List<Integer> items = jdbcTemplate.queryForList(
                "SELECT id_item FROM ITEMS WHERE nombre_item = ? LIMIT 1",
                Integer.class,
                transaccion.getItemNombre()
        );

        if (!jugadores.isEmpty() && !items.isEmpty()) {
            String sql = "INSERT INTO TRANSACCIONES_INVENTARIO "
                    + "(id_jugador, id_item, tipo_operacion, cantidad) VALUES (?, ?, ?, ?)";
            jdbcTemplate.update(sql, jugadores.get(0), items.get(0),
                    transaccion.getTipoOperacion(), transaccion.getCantidad());
        }
        return transaccion;
    }
}