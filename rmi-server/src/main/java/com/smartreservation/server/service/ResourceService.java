package com.smartreservation.server.service;

import com.smartreservation.common.dto.ResourceDto;
import com.smartreservation.common.dto.ResourceSearchCriteria;
import com.smartreservation.common.dto.ResourceUpsertCommand;
import com.smartreservation.common.enums.ResourceStatus;
import com.smartreservation.common.enums.ResourceType;
import com.smartreservation.common.exception.InvalidRequestException;
import com.smartreservation.common.exception.ResourceNotFoundException;
import com.smartreservation.common.exception.ResourceUnavailableException;
import com.smartreservation.common.exception.SrmsException;
import com.smartreservation.server.db.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Workspace catalogue. Filters are added to the SQL only when they are set, using bound parameters. */
public class ResourceService {

    private static final String SELECT_RESOURCE =
            "SELECT id, name, type, description, location, capacity, status, price_per_hour FROM resources";

    public List<ResourceDto> search(ResourceSearchCriteria c) throws SrmsException {
        StringBuilder sql = new StringBuilder(SELECT_RESOURCE).append(" WHERE TRUE");
        List<Object> params = new ArrayList<>();
        if (c != null) {
            if (c.type() != null) {
                sql.append(" AND type = ?");
                params.add(c.type().name());
            }
            if (c.minCapacity() != null) {
                sql.append(" AND capacity >= ?");
                params.add(c.minCapacity());
            }
            if (hasText(c.location())) {
                sql.append(" AND location ILIKE ?");
                params.add("%" + c.location().trim() + "%");
            }
            if (hasText(c.text())) {
                sql.append(" AND (name ILIKE ? OR description ILIKE ?)");
                String like = "%" + c.text().trim() + "%";
                params.add(like);
                params.add(like);
            }
            if (c.status() != null) {
                sql.append(" AND status = ?");
                params.add(c.status().name());
            }
        }
        sql.append(" ORDER BY name, id");
        try (Connection conn = Database.connect()) {
            return list(conn, sql.toString(), params);
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public ResourceDto getById(long id) throws SrmsException {
        try (Connection conn = Database.connect()) {
            List<ResourceDto> found = list(conn, SELECT_RESOURCE + " WHERE id = ?", List.of(id));
            if (found.isEmpty()) {
                throw new ResourceNotFoundException("Resource " + id + " does not exist");
            }
            return found.get(0);
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    public ResourceDto create(ResourceUpsertCommand cmd) throws SrmsException {
        validate(cmd);
        long id;
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)"
                             + " VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id")) {
            bind(ps, cmd);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                id = rs.getLong(1);
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        return getById(id);
    }

    public ResourceDto update(long id, ResourceUpsertCommand cmd) throws SrmsException {
        validate(cmd);
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE resources SET name = ?, type = ?, description = ?, location = ?,"
                             + " capacity = ?, status = ?, price_per_hour = ? WHERE id = ?")) {
            bind(ps, cmd);
            ps.setLong(8, id);
            if (ps.executeUpdate() == 0) {
                throw new ResourceNotFoundException("Resource " + id + " does not exist");
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        return getById(id);
    }

    public ResourceDto setStatus(long id, ResourceStatus status) throws SrmsException {
        if (status == null) {
            throw new InvalidRequestException("Status is required");
        }
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement("UPDATE resources SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            if (ps.executeUpdate() == 0) {
                throw new ResourceNotFoundException("Resource " + id + " does not exist");
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
        return getById(id);
    }

    /** Deletes a workspace that has no bookings. A workspace with bookings must be retired instead. */
    public void delete(long id) throws SrmsException {
        try (Connection conn = Database.connect()) {
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT count(*) FROM reservations WHERE resource_id = ?")) {
                check.setLong(1, id);
                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    if (rs.getLong(1) > 0) {
                        throw new ResourceUnavailableException("Workspace " + id
                                + " has bookings and cannot be deleted; retire it instead");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM resources WHERE id = ?")) {
                ps.setLong(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new ResourceNotFoundException("Resource " + id + " does not exist");
                }
            }
        } catch (SQLException e) {
            throw dbError(e);
        }
    }

    private static void validate(ResourceUpsertCommand cmd) throws InvalidRequestException {
        if (cmd == null || !hasText(cmd.name()) || cmd.type() == null) {
            throw new InvalidRequestException("Name and type are required");
        }
        if (cmd.capacity() < 1) {
            throw new InvalidRequestException("Capacity must be at least 1");
        }
        if (cmd.pricePerHour() != null && cmd.pricePerHour().signum() < 0) {
            throw new InvalidRequestException("Price per hour cannot be negative");
        }
    }

    private static void bind(PreparedStatement ps, ResourceUpsertCommand cmd) throws SQLException {
        ResourceStatus status = cmd.status() == null ? ResourceStatus.ACTIVE : cmd.status();
        BigDecimal price = cmd.pricePerHour() == null ? BigDecimal.ZERO : cmd.pricePerHour();
        ps.setString(1, cmd.name().trim());
        ps.setString(2, cmd.type().name());
        ps.setString(3, cmd.description());
        ps.setString(4, cmd.location());
        ps.setInt(5, cmd.capacity());
        ps.setString(6, status.name());
        ps.setBigDecimal(7, price);
    }

    private static List<ResourceDto> list(Connection conn, String sql, List<?> params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<ResourceDto> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        }
    }

    private static ResourceDto map(ResultSet rs) throws SQLException {
        return new ResourceDto(
                rs.getLong("id"),
                rs.getString("name"),
                ResourceType.valueOf(rs.getString("type")),
                rs.getString("description"),
                rs.getString("location"),
                rs.getInt("capacity"),
                ResourceStatus.valueOf(rs.getString("status")),
                rs.getBigDecimal("price_per_hour"));
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static SrmsException dbError(SQLException e) {
        return new SrmsException("Database error: " + e.getMessage());
    }
}