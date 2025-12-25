package com.haui.controller.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haui.entity.User;
import com.haui.service.UserService;
import com.haui.service.Impl.UserServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * REST API Controller for User Management
 * Endpoints:
 * - GET /api/users - Get all users (Admin)
 * - GET /api/users/{id} - Get user by ID (Admin)
 * - GET /api/users/search - Search users (Admin)
 * - POST /api/users - Create new user (Admin)
 * - PUT /api/users/{id} - Update user (Admin)
 * - DELETE /api/users/{id} - Delete user (Admin)
 */
@WebServlet(urlPatterns = "/api/users/*")
public class UserApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private UserService userService = new UserServiceImpl();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Check admin permission
        if (!isAdmin(req, resp)) {
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/users - Get all users
                handleGetAllUsers(resp);
            } else if (pathInfo.equals("/search")) {
                // GET /api/users/search?keyword=xxx - Search users
                handleSearchUsers(req, resp);
            } else if (pathInfo.matches("/\\d+")) {
                // GET /api/users/{id} - Get user by ID
                int userId = Integer.parseInt(pathInfo.substring(1));
                handleGetUserById(userId, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Internal server error: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Check admin permission
        if (!isAdmin(req, resp)) {
            return;
        }

        try {
            // POST /api/users - Create new user
            handleCreateUser(req, resp);
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error creating user: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Check admin permission
        if (!isAdmin(req, resp)) {
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // PUT /api/users/{id} - Update user
                int userId = Integer.parseInt(pathInfo.substring(1));
                handleUpdateUser(userId, req, resp);
            } else {
                sendErrorResponse(resp, 400, "User ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error updating user: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Check admin permission
        if (!isAdmin(req, resp)) {
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // DELETE /api/users/{id} - Delete user
                int userId = Integer.parseInt(pathInfo.substring(1));
                handleDeleteUser(userId, resp);
            } else {
                sendErrorResponse(resp, 400, "User ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error deleting user: " + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ==================== HANDLER METHODS ====================

    private void handleGetAllUsers(HttpServletResponse resp) throws IOException {
        List<User> users = userService.getAll();

        // Remove passwords from response
        users.forEach(user -> user.setPassword(null));

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("total", users.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleGetUserById(int userId, HttpServletResponse resp) throws IOException {
        User user = userService.get(userId);

        if (user != null) {
            // Remove password from response
            user.setPassword(null);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", user);

            resp.getWriter().write(objectMapper.writeValueAsString(response));
        } else {
            sendErrorResponse(resp, 404, "User not found");
        }
    }

    private void handleSearchUsers(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String keyword = req.getParameter("keyword");

        if (keyword == null || keyword.isEmpty()) {
            sendErrorResponse(resp, 400, "Keyword is required");
            return;
        }

        List<User> users = userService.search(keyword);

        // Remove passwords from response
        users.forEach(user -> user.setPassword(null));

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", users);
        response.put("total", users.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleCreateUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Parse JSON request
        Map<String, Object> requestData = objectMapper.readValue(req.getReader(), Map.class);

        String username = (String) requestData.get("username");
        String email = (String) requestData.get("email");
        String password = (String) requestData.get("password");
        Integer role = (Integer) requestData.getOrDefault("role", 0);

        // Validate
        if (username == null || username.isEmpty()) {
            sendErrorResponse(resp, 400, "Username is required");
            return;
        }

        if (email == null || email.isEmpty()) {
            sendErrorResponse(resp, 400, "Email is required");
            return;
        }

        if (password == null || password.isEmpty()) {
            sendErrorResponse(resp, 400, "Password is required");
            return;
        }

        // Check if username already exists
        if (userService.checkExistUsername(username)) {
            sendErrorResponse(resp, 400, "Username already exists");
            return;
        }

        // Check if email already exists
        if (userService.checkExistEmail(email)) {
            sendErrorResponse(resp, 400, "Email already exists");
            return;
        }

        // Create user
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setAdmin(role == 1); // Convert role to boolean

        userService.insert(user);

        // Remove password from response
        user.setPassword(null);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User created successfully");
        response.put("data", user);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleUpdateUser(int userId, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User existingUser = userService.get(userId);

        if (existingUser == null) {
            sendErrorResponse(resp, 404, "User not found");
            return;
        }

        // Parse JSON request
        Map<String, Object> requestData = objectMapper.readValue(req.getReader(), Map.class);

        String username = (String) requestData.get("username");
        String email = (String) requestData.get("email");
        String password = (String) requestData.get("password");
        Integer role = (Integer) requestData.get("role");

        // Update fields if provided
        if (username != null && !username.isEmpty()) {
            // Check if new username already exists (for other users)
            if (!username.equals(existingUser.getUsername()) && userService.checkExistUsername(username)) {
                sendErrorResponse(resp, 400, "Username already exists");
                return;
            }
            existingUser.setUsername(username);
        }

        if (email != null && !email.isEmpty()) {
            // Check if new email already exists (for other users)
            if (!email.equals(existingUser.getEmail()) && userService.checkExistEmail(email)) {
                sendErrorResponse(resp, 400, "Email already exists");
                return;
            }
            existingUser.setEmail(email);
        }

        if (password != null && !password.isEmpty()) {
            existingUser.setPassword(password);
        }

        if (role != null) {
            existingUser.setAdmin(role == 1); // Convert role to boolean
        }

        userService.edit(existingUser);

        // Remove password from response
        existingUser.setPassword(null);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User updated successfully");
        response.put("data", existingUser);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleDeleteUser(int userId, HttpServletResponse resp) throws IOException {
        User user = userService.get(userId);

        if (user == null) {
            sendErrorResponse(resp, 404, "User not found");
            return;
        }

        userService.delete(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User deleted successfully");

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    // ==================== UTILITY METHODS ====================

    private boolean isAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);

        if (session == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return false;
        }

        User user = (User) session.getAttribute("currentUser");

        if (user == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return false;
        }

        if (!user.isAdmin()) {
            sendErrorResponse(resp, 403, "Admin permission required");
            return false;
        }

        return true;
    }

    private void setCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private void sendErrorResponse(HttpServletResponse resp, int statusCode, String message) throws IOException {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("error", message);

        resp.setStatus(statusCode);
        resp.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
