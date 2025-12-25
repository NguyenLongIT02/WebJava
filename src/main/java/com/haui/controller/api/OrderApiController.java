package com.haui.controller.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haui.dao.OrderDao;
import com.haui.dao.impl.OrderDaoImpl;
import com.haui.dto.CartDetails;
import com.haui.entity.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * REST API Controller for Order Management
 * Endpoints:
 * - GET /api/orders - Get user's orders
 * - GET /api/orders/{id} - Get order details
 * - GET /api/orders/admin/all - Get all orders (Admin)
 * - PUT /api/orders/{id}/status - Update order status (Admin)
 * - DELETE /api/orders/{id} - Delete order (Admin)
 */
@WebServlet(urlPatterns = "/api/orders/*")
public class OrderApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private OrderDao orderDao = new OrderDaoImpl();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/orders - Get user's orders
                handleGetUserOrders(req, resp);
            } else if (pathInfo.equals("/admin/all")) {
                // GET /api/orders/admin/all - Get all orders (Admin)
                handleGetAllOrders(req, resp);
            } else if (pathInfo.matches("/\\d+")) {
                // GET /api/orders/{id} - Get order details
                String orderId = pathInfo.substring(1);
                handleGetOrderDetails(orderId, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Internal server error: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+/status")) {
                // PUT /api/orders/{id}/status - Update order status
                String[] parts = pathInfo.split("/");
                String orderId = parts[1];
                handleUpdateOrderStatus(orderId, req, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error updating order: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // DELETE /api/orders/{id} - Delete order
                String orderId = pathInfo.substring(1);
                handleDeleteOrder(orderId, req, resp);
            } else {
                sendErrorResponse(resp, 400, "Order ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error deleting order: " + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ==================== HANDLER METHODS ====================

    private void handleGetUserOrders(HttpServletRequest req, HttpServletResponse resp) throws IOException {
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

        // Get user's orders (you'll need to implement this in OrderDao)
        List<CartDetails> orders = orderDao.getRecentOrders(100); // Temporary - get all recent

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", orders);
        response.put("total", orders.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleGetAllOrders(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Check admin permission
        HttpSession session = req.getSession(false);

        if (session == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return;
        }

        User user = (User) session.getAttribute("currentUser");

        if (user == null || !user.isAdmin()) {
            sendErrorResponse(resp, 403, "Admin permission required");
            return;
        }

        // Get all orders
        List<CartDetails> orders = orderDao.getRecentOrders(1000); // Get all

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", orders);
        response.put("total", orders.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleGetOrderDetails(String orderId, HttpServletResponse resp) throws IOException {
        // Get order details (you'll need to implement this in OrderDao)
        // For now, return a placeholder

        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("id", orderId);
        orderDetails.put("status", "Pending");
        orderDetails.put("total", 250.00);
        orderDetails.put("message", "Order details endpoint - implement in OrderDao");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", orderDetails);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleUpdateOrderStatus(String orderId, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        // Check admin permission
        HttpSession session = req.getSession(false);

        if (session == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return;
        }

        User user = (User) session.getAttribute("currentUser");

        if (user == null || !user.isAdmin()) {
            sendErrorResponse(resp, 403, "Admin permission required");
            return;
        }

        // Parse JSON request
        Map<String, Object> requestData = objectMapper.readValue(req.getReader(), Map.class);

        int status = (int) requestData.get("status");

        // Update order status
        orderDao.updateStatus(orderId, status);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Order status updated successfully");

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleDeleteOrder(String orderId, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        // Check admin permission
        HttpSession session = req.getSession(false);

        if (session == null) {
            sendErrorResponse(resp, 401, "Not authenticated");
            return;
        }

        User user = (User) session.getAttribute("currentUser");

        if (user == null || !user.isAdmin()) {
            sendErrorResponse(resp, 403, "Admin permission required");
            return;
        }

        // Delete order
        orderDao.delete(orderId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Order deleted successfully");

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
