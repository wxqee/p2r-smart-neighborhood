package com.community.controller;

import com.community.dao.RepairDAO;
import com.community.entity.Repair;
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

@WebServlet("/api/repairs")
public class RepairServlet extends HttpServlet {
    private RepairDAO repairDAO = new RepairDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String role = req.getParameter("role");
            String userIdStr = req.getParameter("userId");
            Long userId = (userIdStr != null && !userIdStr.isEmpty()) ? Long.parseLong(userIdStr) : null;
            
            List<Repair> list = repairDAO.findAll(userId, role);
            JsonUtil.writeJson(resp, list);
        } catch (Exception e) {
            resp.sendError(500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Repair r = mapper.readValue(req.getInputStream(), Repair.class);
            repairDAO.create(r);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "Repair Requested");
            JsonUtil.writeJson(resp, result);
        } catch (Exception e) {
            resp.sendError(500, e.getMessage());
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> body = mapper.readValue(req.getInputStream(), Map.class);
            Long id = Long.valueOf(body.get("id").toString());
            String status = body.get("status").toString();
            
            repairDAO.updateStatus(id, status);
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "Status Updated");
            JsonUtil.writeJson(resp, result);
        } catch (Exception e) {
            resp.sendError(500, e.getMessage());
        }
    }
}
