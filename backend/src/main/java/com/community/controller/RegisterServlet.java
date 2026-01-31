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

            // Invite Code & Field Validation
            if ("ADMIN".equals(regRequest.getRole())) {
                if (regRequest.getEmployeeId() == null || regRequest.getEmployeeId().trim().isEmpty()) {
                     result.put("code", 400);
                     result.put("message", "工号不能为空");
                     JsonUtil.writeJson(resp, result);
                     return;
                }
                if (!ADMIN_INVITE_CODE.equals(regRequest.getInviteCode())) {
                    result.put("code", 403);
                    result.put("message", "管理员邀请码错误");
                    JsonUtil.writeJson(resp, result);
                    return;
                }
            } else if ("PROVIDER".equals(regRequest.getRole())) {
                if (regRequest.getServiceType() == null || regRequest.getServiceType().trim().isEmpty()) {
                     result.put("code", 400);
                     result.put("message", "服务类型不能为空");
                     JsonUtil.writeJson(resp, result);
                     return;
                }
                if (!PROVIDER_INVITE_CODE.equals(regRequest.getInviteCode())) {
                    result.put("code", 403);
                    result.put("message", "服务商邀请码错误");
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
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Duplicate entry")) {
                if (errorMsg.contains("sys_user_admin.employee_id")) {
                     result.put("message", "注册失败: 该工号已被使用");
                } else if (errorMsg.contains("sys_user.username")) { // Should be caught by earlier check, but just in case
                     result.put("message", "注册失败: 用户名已存在");
                } else {
                     result.put("message", "注册失败: 数据重复 " + errorMsg);
                }
            } else {
                result.put("message", "服务器内部错误: " + errorMsg);
            }
        }

        JsonUtil.writeJson(resp, result);
    }
}
