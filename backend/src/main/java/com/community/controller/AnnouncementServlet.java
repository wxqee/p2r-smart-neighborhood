package com.community.controller;

import com.community.dao.AnnouncementDAO;
import com.community.entity.Announcement;
import com.community.util.JsonUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/announcements")
public class AnnouncementServlet extends HttpServlet {
    private AnnouncementDAO announcementDAO = new AnnouncementDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Announcement> list = announcementDAO.findAll();
            JsonUtil.writeJson(resp, list);
        } catch (Exception e) {
            resp.sendError(500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Authenticate Admin (simplified for demo, assumes header check or similar in real app)
        // Here we just allow it for V2 simplicity or check a header manually
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            Announcement a = mapper.readValue(req.getInputStream(), Announcement.class);
            announcementDAO.create(a);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "Announcement Published");
            JsonUtil.writeJson(resp, result);
        } catch (Exception e) {
            resp.sendError(500, e.getMessage());
        }
    }
}
