package com.smartreservation.server.service;

import com.smartreservation.common.dto.AmenityDto;
import com.smartreservation.common.exception.ResourceNotFoundException;
import com.smartreservation.common.exception.SrmsException;
import com.smartreservation.server.db.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Amenities and their links to workspaces. Each write runs in one transaction. */
public class AmenityService {

    public List<AmenityDto> list() throws SrmsException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT id, name, price, icon FROM amenities ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            return map(rs);
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public List<AmenityDto> forResource(long resourceId) throws SrmsException {
        String sql = "SELECT a.id, a.name, a.price, a.icon FROM amenities a"
                + " JOIN resource_amenities ra ON ra.amenity_id = a.id"
                + " WHERE ra.resource_id = ? ORDER BY a.name";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, resourceId);
            try (ResultSet rs = ps.executeQuery()) {
                return map(rs);
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public void setForResource(long resourceId, List<Long> ids) throws SrmsException {
        List<Long> wanted = ids == null ? List.of() : ids.stream().distinct().toList();
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement check = c.prepareStatement("SELECT 1 FROM resources WHERE id = ?")) {
                    check.setLong(1, resourceId);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) {
                            throw new ResourceNotFoundException("Resource " + resourceId + " does not exist");
                        }
                    }
                }
                try (PreparedStatement del = c.prepareStatement(
                        "DELETE FROM resource_amenities WHERE resource_id = ?")) {
                    del.setLong(1, resourceId);
                    del.executeUpdate();
                }
                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO resource_amenities (resource_id, amenity_id) VALUES (?, ?)")) {
                    for (Long id : wanted) {
                        ins.setLong(1, resourceId);
                        ins.setLong(2, id);
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
                c.commit();
            } catch (SrmsException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    private static List<AmenityDto> map(ResultSet rs) throws SQLException {
        List<AmenityDto> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new AmenityDto(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getBigDecimal("price"),
                    rs.getString("icon")));
        }
        return result;
    }

    private static SrmsException dbError(SQLException e) {
        return new SrmsException("Database error: " + e.getMessage());
    }
}