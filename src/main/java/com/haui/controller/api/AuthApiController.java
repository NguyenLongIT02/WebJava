package com.haui.controller.api;

import java.io.IOException;
import java.util.HashMap;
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
 * REST API Controller for Authentication
 * Endpoints:
 * - POST /api/auth/login - User login
 * - POST /api/auth/register - User registration
 * - POST /api/auth/logout - User logout
 * - GET /api/auth/me - Get current user info
 */
@WebServlet(urlPatterns = "/api/auth/*")
public class AuthApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private UserService userService = new UserServiceImpl();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.equals("/me")) {
                // GET /api/auth/me - Get current user
                handleGetCurrentUser(req, resp);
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

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.equals("/login")) {
                // POST /api/auth/login
                handleLogin(req, resp);
            } else if (pathInfo != null && pathInfo.equals("/register")) {
                // POST /api/auth/register
                handleRegister(req, resp);
            } else if (pathInfo != null && pathInfo.equals("/logout")) {
                // POST /api/auth/logout
                handleLogout(req, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Internal server error: " + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ==================== HANDLER METHODS ====================

    @SuppressWarnings("unchecked")
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Parse JSON request
        Map<String, String> requestData = objectMapper.readValue(req.getReader(), Map.class);

        String username = requestData.get("username");
        String password = requestData.get("password");

        // Validate input
        if (username == null || username.isEmpty()) {
            sendErrorResponse(resp, 400, "Username is required");
            return;
        }

        if (password == null || password.isEmpty()) {
            sendErrorResponse(resp, 400, "Password is required");
            return;
        }

        // Authenticate user
        User user = userService.login(username, password);

        if (user == null) {
            sendErrorResponse(resp, 401, "Invalid username or password");
            return;
        }

        // Create session
        HttpSession session = req.getSession();
        session.setAttribute("currentUser", user);

        // Prepare response
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("username", user.getUsername());
        userData.put("email", user.getEmail());
        userData.put("role", user.isAdmin() ? "ADMIN" : "USER");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("user", userData);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Parse JSON request
        Map<String, String> requestData = objectMapper.readValue(req.getReader(), Map.class);

        String username = requestData.get("username");
        String email = requestData.get("email");
        String password = requestData.get("password");

        // Validate input
        if (username == null || username.isEmpty()) {
            sendErrorResponse(resp, 400, "Username is required");
            return;
        }

        if (email == null || email.isEmpty()) {
            sendErrorResponse(resp, 400, "Email is required");
            return;
        }

        // Validate email format: must be @gmail.com
        if (!email.contains("@")) {
            sendErrorResponse(resp, 400, "Email must contain @ character");
            return;
        }

        if (!email.toLowerCase().contains("@gmail.com")) {
            sendErrorResponse(resp, 400, "Email must be a Gmail address (@gmail.com)");
            return;
        }

        // Check if there's text before @gmail.com
        String emailLower = email.toLowerCase();
        int atIndex = emailLower.indexOf("@gmail.com");
        if (atIndex == 0) {
            sendErrorResponse(resp, 400, "Email must have a username before @gmail.com");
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

        // Create new user
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setAdmin(false); // Default role: USER

        userService.insert(newUser);

        // Get the created user
        User createdUser = userService.login(username, password);

        // Prepare response
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", createdUser.getId());
        userData.put("username", createdUser.getUsername());
        userData.put("email", createdUser.getEmail());
        userData.put("role", "USER");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Registration successful");
        response.put("user", userData);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);

        if (session != null) {
            session.removeAttribute("currentUser");
            session.invalidate();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logout successful");

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleGetCurrentUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);

        if (session == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return;
        }

        User user = (User) session.getAttribute("currentUser");

        if (user == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return;
        }

        // Prepare response
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("username", user.getUsername());
        userData.put("email", user.getEmail());
        userData.put("role", user.isAdmin() ? "ADMIN" : "USER");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("user", userData);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    // ==================== UTILITY METHODS ====================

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
