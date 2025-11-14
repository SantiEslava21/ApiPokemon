package sena.adso.dao;

import sena.adso.model.PokemonRecord;
import sena.adso.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PokemonRecordDAO {
    
    public List<PokemonRecord> getAll() {
        List<PokemonRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM pokemon_records ORDER BY fecha_registro DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                records.add(mapResultSetToPokemonRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }
    
    public PokemonRecord getById(int id) {
        String sql = "SELECT * FROM pokemon_records WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPokemonRecord(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean create(PokemonRecord record) {
        String sql = "INSERT INTO pokemon_records (codigo_registro, pokemon_id, nombre, nombre_japones, " +
                    "tipo1, tipo2, altura, peso, habilidad1, habilidad2, habilidad_oculta, " +
                    "hp, ataque, defensa, ataque_especial, defensa_especial, velocidad, " +
                    "sprite_url, nombre_entrenador, email_entrenador, apodo, nivel, " +
                    "es_capturado, fecha_captura, observaciones, fecha_registro) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            setPokemonRecordParametersForCreate(stmt, record);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean update(PokemonRecord record) {
    System.out.println("🔧 UPDATE SIMPLIFICADO - Solo campos editables");
    
    String sql = "UPDATE pokemon_records SET " +
                "nombre_entrenador=?, email_entrenador=?, apodo=?, nivel=?, " +
                "es_capturado=?, fecha_captura=?, observaciones=? " +
                "WHERE id=?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, record.getNombreEntrenador());
        stmt.setString(2, record.getEmailEntrenador());
        stmt.setString(3, record.getApodo());
        stmt.setInt(4, record.getNivel() != null ? record.getNivel() : 1);
        stmt.setBoolean(5, record.getEsCapturado() != null ? record.getEsCapturado() : false);
        
        if (record.getFechaCaptura() != null) {
            stmt.setDate(6, Date.valueOf(record.getFechaCaptura()));
        } else {
            stmt.setNull(6, Types.DATE);
        }
        
        stmt.setString(7, record.getObservaciones());
        stmt.setInt(8, record.getId());
        
        int rowsAffected = stmt.executeUpdate();
        System.out.println("✅ UPDATE EXITOSO - Filas afectadas: " + rowsAffected);
        return rowsAffected > 0;
        
    } catch (SQLException e) {
        System.out.println("❌ ERROR en UPDATE: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}
    
    public boolean delete(int id) {
        String sql = "DELETE FROM pokemon_records WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<PokemonRecord> search(String query) {
        List<PokemonRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM pokemon_records WHERE nombre LIKE ? OR nombre_entrenador LIKE ? OR apodo LIKE ? ORDER BY fecha_registro DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchTerm = "%" + query + "%";
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setString(3, searchTerm);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToPokemonRecord(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }
    
    private PokemonRecord mapResultSetToPokemonRecord(ResultSet rs) throws SQLException {
        PokemonRecord record = new PokemonRecord();
        record.setId(rs.getInt("id"));
        record.setCodigoRegistro(rs.getString("codigo_registro"));
        record.setPokemonId(rs.getInt("pokemon_id"));
        record.setNombre(rs.getString("nombre"));
        record.setNombreJapones(rs.getString("nombre_japones"));
        record.setTipo1(rs.getString("tipo1"));
        record.setTipo2(rs.getString("tipo2"));
        record.setAltura(rs.getDouble("altura"));
        record.setPeso(rs.getDouble("peso"));
        record.setHabilidad1(rs.getString("habilidad1"));
        record.setHabilidad2(rs.getString("habilidad2"));
        record.setHabilidadOculta(rs.getString("habilidad_oculta"));
        record.setHp(rs.getInt("hp"));
        record.setAtaque(rs.getInt("ataque"));
        record.setDefensa(rs.getInt("defensa"));
        record.setAtaqueEspecial(rs.getInt("ataque_especial"));
        record.setDefensaEspecial(rs.getInt("defensa_especial"));
        record.setVelocidad(rs.getInt("velocidad"));
        record.setSpriteUrl(rs.getString("sprite_url"));
        record.setNombreEntrenador(rs.getString("nombre_entrenador"));
        record.setEmailEntrenador(rs.getString("email_entrenador"));
        record.setApodo(rs.getString("apodo"));
        record.setNivel(rs.getInt("nivel"));
        record.setEsCapturado(rs.getBoolean("es_capturado"));
        
        Date fechaCaptura = rs.getDate("fecha_captura");
        if (fechaCaptura != null) {
            record.setFechaCaptura(fechaCaptura.toLocalDate());
        }
        
        record.setObservaciones(rs.getString("observaciones"));
        
        Timestamp fechaRegistro = rs.getTimestamp("fecha_registro");
        if (fechaRegistro != null) {
            record.setFechaRegistro(fechaRegistro.toLocalDateTime());
        }
        
        return record;
    }
    
    // NUEVO MÉTODO PARA CREATE (26 parámetros)
    private void setPokemonRecordParametersForCreate(PreparedStatement stmt, PokemonRecord record) throws SQLException {
        stmt.setString(1, record.getCodigoRegistro());
        stmt.setInt(2, record.getPokemonId());
        stmt.setString(3, record.getNombre());
        stmt.setString(4, record.getNombreJapones());
        stmt.setString(5, record.getTipo1());
        stmt.setString(6, record.getTipo2());
        stmt.setDouble(7, record.getAltura());
        stmt.setDouble(8, record.getPeso());
        stmt.setString(9, record.getHabilidad1());
        stmt.setString(10, record.getHabilidad2());
        stmt.setString(11, record.getHabilidadOculta());
        stmt.setInt(12, record.getHp());
        stmt.setInt(13, record.getAtaque());
        stmt.setInt(14, record.getDefensa());
        stmt.setInt(15, record.getAtaqueEspecial());
        stmt.setInt(16, record.getDefensaEspecial());
        stmt.setInt(17, record.getVelocidad());
        stmt.setString(18, record.getSpriteUrl());
        stmt.setString(19, record.getNombreEntrenador());
        stmt.setString(20, record.getEmailEntrenador());
        stmt.setString(21, record.getApodo());
        stmt.setInt(22, record.getNivel());
        stmt.setBoolean(23, record.getEsCapturado());
        
        if (record.getFechaCaptura() != null) {
            stmt.setDate(24, Date.valueOf(record.getFechaCaptura()));
        } else {
            stmt.setNull(24, Types.DATE);
        }
        
        stmt.setString(25, record.getObservaciones());
        
        if (record.getFechaRegistro() != null) {
            stmt.setTimestamp(26, Timestamp.valueOf(record.getFechaRegistro()));
        } else {
            stmt.setTimestamp(26, Timestamp.valueOf(LocalDateTime.now()));
        }
    }
    
    // NUEVO MÉTODO PARA UPDATE (25 parámetros - SIN fecha_registro)
    private void setPokemonRecordParametersForUpdate(PreparedStatement stmt, PokemonRecord record) throws SQLException {
        stmt.setString(1, record.getCodigoRegistro());
        stmt.setInt(2, record.getPokemonId());
        stmt.setString(3, record.getNombre());
        stmt.setString(4, record.getNombreJapones());
        stmt.setString(5, record.getTipo1());
        stmt.setString(6, record.getTipo2());
        stmt.setDouble(7, record.getAltura());
        stmt.setDouble(8, record.getPeso());
        stmt.setString(9, record.getHabilidad1());
        stmt.setString(10, record.getHabilidad2());
        stmt.setString(11, record.getHabilidadOculta());
        stmt.setInt(12, record.getHp());
        stmt.setInt(13, record.getAtaque());
        stmt.setInt(14, record.getDefensa());
        stmt.setInt(15, record.getAtaqueEspecial());
        stmt.setInt(16, record.getDefensaEspecial());
        stmt.setInt(17, record.getVelocidad());
        stmt.setString(18, record.getSpriteUrl());
        stmt.setString(19, record.getNombreEntrenador());
        stmt.setString(20, record.getEmailEntrenador());
        stmt.setString(21, record.getApodo());
        stmt.setInt(22, record.getNivel());
        stmt.setBoolean(23, record.getEsCapturado());
        
        if (record.getFechaCaptura() != null) {
            stmt.setDate(24, Date.valueOf(record.getFechaCaptura()));
        } else {
            stmt.setNull(24, Types.DATE);
        }
        
        stmt.setString(25, record.getObservaciones());
        // NOTA: No incluimos fecha_registro en UPDATE
    }
}