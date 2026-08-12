package com.university.dao.impl;

import com.university.dao.CampusDAO;
import com.university.database.DBConnection;
import com.university.model.Campus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link CampusDAO}.
 */
public class CampusDAOImpl implements CampusDAO {

    private static final Logger logger = LoggerFactory.getLogger(CampusDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO campuses (name, address, phone, is_active, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())";

    private static final String SELECT_BY_ID =
        "SELECT id, name, address, phone, is_active, created_at, updated_at, deleted, deleted_at, deleted_by FROM campuses WHERE id = ? AND deleted = false";

    private static final String SELECT_ALL =
        "SELECT ... FROM campuses WHERE deleted = false ORDER BY name LIMIT ? OFFSET ?";

    private static final String COUNT_ALL =
        "SELECT COUNT(*) FROM campuses WHERE deleted = false";

    private static final String UPDATE =
        "UPDATE campuses SET name = ?, address = ?, phone = ?, is_active = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE campuses SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM campuses WHERE id = ?";

    private static final String SEARCH =
        "SELECT ... FROM campuses WHERE (name ILIKE ? OR address ILIKE ?) AND deleted = false LIMIT ? OFFSET ?";

    private static final String SET_ACTIVE =
        "UPDATE campuses SET is_active = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String CAMPUS_COLUMNS =
        "id, name, address, phone, is_active, created_at, updated_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(Campus campus) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, campus.getName());
            ps.setString(2, campus.getAddress());
            ps.setString(3, campus.getPhone());
            ps.setBoolean(4, campus.isActive());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating campus failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting campus: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Campus> findById(Long id) {
        String sql = "SELECT " + CAMPUS_COLUMNS + " FROM campuses WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<Campus> findAll(int page, int pageSize) {
        List<Campus> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + CAMPUS_COLUMNS + " FROM campuses WHERE deleted = false ORDER BY name LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all campuses: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public int countAll() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_ALL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting campuses: {}", e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean update(Campus campus) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, campus.getName());
            ps.setString(2, campus.getAddress());
            ps.setString(3, campus.getPhone());
            ps.setBoolean(4, campus.isActive());
            ps.setLong(5, campus.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating campus: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long campusId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, campusId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting campus: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long campusId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, campusId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting campus: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public List<Campus> search(String keyword, int page, int pageSize) {
        List<Campus> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + CAMPUS_COLUMNS + " FROM campuses WHERE (name ILIKE ? OR address ILIKE ?) AND deleted = false LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, pageSize);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error searching campuses: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean setActiveStatus(Long campusId, boolean active) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SET_ACTIVE)) {
            ps.setBoolean(1, active);
            ps.setLong(2, campusId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error setting campus active status: {}", e.getMessage(), e);
            return false;
        }
    }

    private Optional<Campus> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single campus: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Campus mapRow(ResultSet rs) throws SQLException {
        Campus c = new Campus();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setAddress(rs.getString("address"));
        c.setPhone(rs.getString("phone"));
        c.setActive(rs.getBoolean("is_active"));
        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        c.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        c.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) c.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) c.setDeletedBy(deletedBy);
        return c;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
    @Override
public List<Campus> findAll() {
    List<Campus> list = new ArrayList<>();
    String sql = "SELECT id, name, address, active, created_at, updated_at " +
                 "FROM campuses WHERE deleted = false ORDER BY name";
    try (Connection conn = DBConnection.getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(sql)) {
        while (rs.next()) {
            Campus c = new Campus();
            c.setId(rs.getLong("id"));
            c.setName(rs.getString("name"));
            // set other fields as needed
            list.add(c);
        }
    } catch (SQLException e) {
        logger.error("Error fetching all campuses", e);
    }
    return list;
}
    
    
}