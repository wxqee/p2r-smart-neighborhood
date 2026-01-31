package com.community.dao;

import com.community.entity.Announcement;
import com.community.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {
    
    public List<Announcement> findAll() throws SQLException {
        List<Announcement> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_announcement ORDER BY created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Announcement a = new Announcement();
                a.setId(rs.getLong("id"));
                a.setTitle(rs.getString("title"));
                a.setContent(rs.getString("content"));
                a.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(a);
            }
        }
        return list;
    }

    public void create(Announcement a) throws SQLException {
        String sql = "INSERT INTO sys_announcement (title, content) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getContent());
            ps.executeUpdate();
        }
    }
}
