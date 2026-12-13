package com.isil.pe.repository;

import com.isil.pe.controller.dto.PedidoRevisionDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
/**/
@Repository
public class PedidoRevisionJdbcRepository {
    private static final String SELECT_BASE = """
      SELECT p.id, p.cliente, p.producto_codigo, p.total, p.revisado,
             r.observacion, r.fecha_revision
      FROM pedido p
      LEFT JOIN pedido_revision r ON r.pedido_id = p.id
      """;

    private static final RowMapper<PedidoRevisionDto> MAPPER = (rs, fila) -> {
        Timestamp fecha = rs.getTimestamp("fecha_revision");
        return new PedidoRevisionDto(
                rs.getLong("id"),
                rs.getString("cliente"),
                rs.getString("producto_codigo"),
                rs.getBigDecimal("total"),
                rs.getBoolean("revisado"),
                rs.getString("observacion"),
                fecha == null ? null : fecha.toLocalDateTime());
    };

    private final JdbcTemplate jdbcTemplate;

    public PedidoRevisionJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int marcarRevisado(long pedidoId) {
        return jdbcTemplate.update(
                "UPDATE pedido SET revisado = TRUE WHERE id = ? AND revisado = FALSE", pedidoId);
    }

    public boolean existePedido(long pedidoId) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pedido WHERE id = ?", Integer.class, pedidoId);
        return total != null && total > 0;
    }

    public void insertarRevision(long pedidoId, String observacion, LocalDateTime fecha) {
        jdbcTemplate.update(
                "INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision) VALUES (?, ?, ?)",
                pedidoId, observacion, Timestamp.valueOf(fecha));
    }
    public List<PedidoRevisionDto> listar(Boolean revisado) {
        if (revisado == null) {
            return jdbcTemplate.query(SELECT_BASE + " ORDER BY p.id DESC", MAPPER);
        }
        return jdbcTemplate.query(
                SELECT_BASE + " WHERE p.revisado = ? ORDER BY p.id DESC", MAPPER, revisado);
    }
}
