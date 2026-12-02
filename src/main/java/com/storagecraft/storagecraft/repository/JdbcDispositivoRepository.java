package com.storagecraft.storagecraft.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.storagecraft.storagecraft.model.DispositivoRedstone;

@Repository
public class JdbcDispositivoRepository implements DispositivoRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<DispositivoRedstone> dispositivoRowMapper = (rs, rowNum) -> new DispositivoRedstone(
            rs.getInt("id_dispositivo"),
            rs.getString("nombre_dispositivo"),
            rs.getString("tipo_dispositivo"),
            rs.getString("nombre_seccion"),
            rs.getString("estado_operativo")
    );

    public JdbcDispositivoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<DispositivoRedstone> findAll() {
        String sql = "SELECT id_dispositivo, nombre_dispositivo, tipo_dispositivo, "
                + "nombre_seccion, estado_operativo "
                + "FROM vw_dispositivos_redstone ORDER BY id_dispositivo ASC";
        return jdbcTemplate.query(sql, dispositivoRowMapper);
    }

    @Override
    public Optional<DispositivoRedstone> findById(Integer id) {
        String sql = "SELECT id_dispositivo, nombre_dispositivo, tipo_dispositivo, "
                + "nombre_seccion, estado_operativo "
                + "FROM vw_dispositivos_redstone WHERE id_dispositivo = ?";
        List<DispositivoRedstone> lista = jdbcTemplate.query(sql, dispositivoRowMapper, id);
        return lista.stream().findFirst();
    }

    @Override
    public DispositivoRedstone save(DispositivoRedstone dispositivo) {
        if (dispositivo.getId() == null) {
            Integer idSeccion = resolverOCrearSeccion(dispositivo.getSeccion().trim());
            KeyHolder keyHolder = new GeneratedKeyHolder();
            String sqlInsert = "INSERT INTO DISPOSITIVOS_REDSTONE "
                    + "(id_seccion, nombre_dispositivo, tipo_dispositivo, estado_operativo) "
                    + "VALUES (?, ?, ?, ?)";

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, idSeccion);
                ps.setString(2, dispositivo.getNombre().trim());
                ps.setString(3, dispositivo.getTipo().trim());
                ps.setString(4, dispositivo.getEstado());
                return ps;
            }, keyHolder);

            Number llave = keyHolder.getKey();
            if (llave != null) {
                dispositivo.setId(llave.intValue());
                registrarLog(dispositivo.getId(), "Registro", "Dispositivo agregado desde el sistema");
            }
        } else {
            String sqlUpdate = "UPDATE DISPOSITIVOS_REDSTONE SET estado_operativo = ? WHERE id_dispositivo = ?";
            jdbcTemplate.update(sqlUpdate, dispositivo.getEstado(), dispositivo.getId());
            registrarLog(dispositivo.getId(), "Cambio de Señal", "Estado cambiado a " + dispositivo.getEstado());
        }
        return dispositivo;
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM DISPOSITIVOS_REDSTONE WHERE id_dispositivo = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    private Integer resolverOCrearSeccion(String nombreSeccion) {
        List<Integer> existentes = jdbcTemplate.queryForList(
                "SELECT id_seccion FROM SECCIONES_ALMACEN WHERE nombre_seccion = ? LIMIT 1",
                Integer.class,
                nombreSeccion
        );
        if (!existentes.isEmpty()) {
            return existentes.get(0);
        }

        List<Integer> almacenes = jdbcTemplate.queryForList(
                "SELECT id_almacen FROM ALMACENES ORDER BY id_almacen ASC LIMIT 1",
                Integer.class
        );
        Integer idAlmacen;
        if (!almacenes.isEmpty()) {
            idAlmacen = almacenes.get(0);
        } else {
            KeyHolder khAlmacen = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO ALMACENES (nombre_almacen, coordenada_x, coordenada_y) VALUES ('Almacén Central', 0, 64)",
                        Statement.RETURN_GENERATED_KEYS
                );
                return ps;
            }, khAlmacen);
            idAlmacen = khAlmacen.getKey().intValue();
        }

        KeyHolder khSeccion = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO SECCIONES_ALMACEN (id_almacen, nombre_seccion) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setInt(1, idAlmacen);
            ps.setString(2, nombreSeccion);
            return ps;
        }, khSeccion);
        return khSeccion.getKey().intValue();
    }

    private void registrarLog(Integer idDispositivo, String tipoEvento, String detalle) {
        String sql = "INSERT INTO CONTENEDOR_DATO_LOG (id_dispositivo, tipo_evento, mensaje_detalle) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, idDispositivo, tipoEvento, detalle);
    }
}