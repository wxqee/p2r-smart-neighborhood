package com.community.controller;

import com.community.dao.UserDAO;
import com.community.entity.User;
import com.community.util.JsonUtil;
import com.community.util.PasswordUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/register")
public class RegisterServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    // In production, move to config or database
    private static final String ADMIN_INVITE_CODE = "ADMIN2026";
    private static final String PROVIDER_INVITE_CODE = "SERVICE2026";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ObjectMapper mapper = new ObjectMapper();
        User regRequest = mapper.readValue(req.getInputStream(), User.class);
        Map<String, Object> result = new HashMap<>();

        try {
            // Validation
            if (userDAO.findByUsername(regRequest.getUsername()) != null) {
                result.put("code", 400);
                result.put("message", "用户名已存在");
                JsonUtil.writeJson(resp, result);
                return;
            }

            // Invite Code Check
            if ("ADMIN".equals(regRequest.getRole())) {
                if (!ADMIN_INVITE_CODE.equals(regRequest.getInviteCode())) {
                    result.put("code", 403);
                    result.put("message", "Invalid Admin Invite Code");
                    JsonUtil.writeJson(resp, result);
                    return;
                }
            } else if ("PROVIDER".equals(regRequest.getRole())) {
                if (!PROVIDER_INVITE_CODE.equals(regRequest.getInviteCode())) {
                    result.put("code", 403);
                    result.put("message", "Invalid Provider Invite Code");
                    JsonUtil.writeJson(resp, result);
                    return;
                }
            }

            // Hash Password
            regRequest.setPassword(PasswordUtil.hash(regRequest.getPassword()));

            // Register
            userDAO.register(regRequest);

            result.put("code", 200);
            result.put("message", "注册成功，请登录");

        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "Server Error: " + e.getMessage());
        }

        JsonUtil.writeJson(resp, result);
    }
}
