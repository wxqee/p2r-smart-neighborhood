package com.community.dao;

import com.community.entity.User;
import com.community.util.DBUtil;
import java.sql.*;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM sys_user WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password_hash"));
                    user.setRole(rs.getString("role"));
                    user.setStatus(rs.getString("status"));
                    return user;
                }
            }
        }
        return null;
    }

    public void register(User user) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Insert into sys_user
            String sqlUser = "INSERT INTO sys_user (username, password_hash, role, status) VALUES (?, ?, ?, 1)";
            try (PreparedStatement psUser = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, user.getUsername());
                psUser.setString(2, user.getPassword()); // Already hashed
                psUser.setString(3, user.getRole());
                psUser.executeUpdate();

                try (ResultSet rs = psUser.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getLong(1));
                    }
                }
            }

            // 2. Insert into extension table
            if ("RESIDENT".equals(user.getRole())) {
                String sqlRes = "INSERT INTO sys_user_resident (user_id, phone, room_number) VALUES (?, ?, ?)";
                try (PreparedStatement psRes = conn.prepareStatement(sqlRes)) {
                    psRes.setLong(1, user.getId());
                    psRes.setString(2, user.getPhone());
                    psRes.setString(3, user.getRoomNumber());
                    psRes.executeUpdate();
                }
            } else if ("ADMIN".equals(user.getRole())) {
                String sqlAdmin = "INSERT INTO sys_user_admin (user_id, employee_id) VALUES (?, ?)";
                try (PreparedStatement psAdmin = conn.prepareStatement(sqlAdmin)) {
                    psAdmin.setLong(1, user.getId());
                    psAdmin.setString(2, user.getEmployeeId());
                    psAdmin.executeUpdate();
                }
            } else if ("PROVIDER".equals(user.getRole())) {
                String sqlProv = "INSERT INTO sys_user_provider (user_id, service_type, license_no) VALUES (?, ?, ?)";
                try (PreparedStatement psProv = conn.prepareStatement(sqlProv)) {
                    psProv.setLong(1, user.getId());
                    psProv.setString(2, user.getServiceType());
                    psProv.setString(3, ""); // Optional license
                    psProv.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.setAutoCommit(true);
            if (conn != null) conn.close();
        }
    }
}
