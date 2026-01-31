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

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ObjectMapper mapper = new ObjectMapper();
        User loginRequest = mapper.readValue(req.getInputStream(), User.class);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            User user = userDAO.findByUsername(loginRequest.getUsername());
            if (user != null && PasswordUtil.check(loginRequest.getPassword(), user.getPassword())) {
                // Login Success
                result.put("code", 200);
                result.put("message", "登录成功");
                result.put("token", "fake-jwt-token-" + user.getId()); // In real world use JWT lib
                result.put("role", user.getRole());
                result.put("userId", user.getId());
                result.put("username", user.getUsername());
            } else {
                result.put("code", 401);
                result.put("message", "用户名或密码错误");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("message", "Server Error: " + e.getMessage());
        }
        
        JsonUtil.writeJson(resp, result);
    }
}
