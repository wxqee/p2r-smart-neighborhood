package com.community.dao;

import com.community.entity.Repair;
import com.community.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepairDAO {
    
    public List<Repair> findAll(Long userIdFilter, String role) throws SQLException {
        List<Repair> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, u.username FROM sys_repair r JOIN sys_user u ON r.user_id = u.id "
        );
        
        if ("RESIDENT".equals(role)) {
            sql.append("WHERE r.user_id = ? ");
        }
        
        sql.append("ORDER BY r.created_at DESC");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            if ("RESIDENT".equals(role)) {
                ps.setLong(1, userIdFilter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Repair r = new Repair();
                    r.setId(rs.getLong("id"));
                    r.setUserId(rs.getLong("user_id"));
                    r.setUsername(rs.getString("username"));
                    r.setDescription(rs.getString("description"));
                    r.setStatus(rs.getString("status"));
                    r.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public void create(Repair r) throws SQLException {
        String sql = "INSERT INTO sys_repair (user_id, description, status) VALUES (?, ?, 'PENDING')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, r.getUserId());
            ps.setString(2, r.getDescription());
            ps.executeUpdate();
        }
    }

    public void updateStatus(Long id, String status) throws SQLException {
        String sql = "UPDATE sys_repair SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }
}
