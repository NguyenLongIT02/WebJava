package com.haui.controller.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haui.entity.CartItem;
import com.haui.entity.Product;
import com.haui.service.ProductService;
import com.haui.service.Impl.ProductServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * REST API Controller for Shopping Cart
 * Endpoints:
 * - GET /api/cart - Get cart items
 * - POST /api/cart/add - Add item to cart
 * - PUT /api/cart/update - Update cart item quantity
 * - DELETE /api/cart/remove/{id} - Remove item from cart
 * - DELETE /api/cart/clear - Clear entire cart
 */
@WebServlet(urlPatterns = "/api/cart/*")
public class CartApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private ProductService productService = new ProductServiceImpl();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // GET /api/cart - Get all cart items
            handleGetCart(req, resp);
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error retrieving cart: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/add")) {
                // POST /api/cart/add - Add item to cart
                handleAddToCart(req, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error adding to cart: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.equals("/update")) {
                // PUT /api/cart/update - Update cart item
                handleUpdateCart(req, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error updating cart: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/remove/\\d+")) {
                // DELETE /api/cart/remove/{id} - Remove item
                String[] parts = pathInfo.split("/");
                int productId = Integer.parseInt(parts[2]);
                handleRemoveFromCart(productId, req, resp);
            } else if (pathInfo != null && pathInfo.equals("/clear")) {
                // DELETE /api/cart/clear - Clear cart
                handleClearCart(req, resp);
            } else {
                sendErrorResponse(resp, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error removing from cart: " + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ==================== HANDLER METHODS ====================

    @SuppressWarnings("unchecked")
    private void handleGetCart(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        // Calculate totals
        double subtotal = 0;
        int totalItems = 0;

        for (CartItem item : cart.values()) {
            subtotal += item.getUnitPrice() * item.getQuantity();
            totalItems += item.getQuantity();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("items", cart.values());
        response.put("subtotal", subtotal);
        response.put("totalItems", totalItems);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleAddToCart(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Parse JSON request body
        Map<String, Object> requestData = objectMapper.readValue(req.getReader(), Map.class);

        int productId = (int) requestData.get("productId");
        int quantity = (int) requestData.getOrDefault("quantity", 1);

        // Get product from database
        Product product = productService.get(productId);

        if (product == null) {
            sendErrorResponse(resp, 404, "Product not found");
            return;
        }

        // Check stock
        if (product.getQuantity() < quantity) {
            sendErrorResponse(resp, 400, "Insufficient stock. Available: " + product.getQuantity());
            return;
        }

        // Get or create cart
        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        // Add or update item
        if (cart.containsKey(productId)) {
            CartItem existingItem = cart.get(productId);
            int newQuantity = existingItem.getQuantity() + quantity;

            if (product.getQuantity() < newQuantity) {
                sendErrorResponse(resp, 400, "Insufficient stock. Available: " + product.getQuantity());
                return;
            }

            existingItem.setQuantity(newQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(product.getPrice());
            cart.put(productId, newItem);
        }

        session.setAttribute("cart", cart);

        // Calculate totals
        double subtotal = 0;
        int totalItems = 0;

        for (CartItem item : cart.values()) {
            subtotal += item.getUnitPrice() * item.getQuantity();
            totalItems += item.getQuantity();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Product added to cart successfully");
        response.put("items", cart.values());
        response.put("subtotal", subtotal);
        response.put("totalItems", totalItems);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleUpdateCart(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Parse JSON request body
        Map<String, Object> requestData = objectMapper.readValue(req.getReader(), Map.class);

        int productId = (int) requestData.get("productId");
        int quantity = (int) requestData.get("quantity");

        if (quantity < 0) {
            sendErrorResponse(resp, 400, "Quantity must be greater than or equal to 0");
            return;
        }

        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null || !cart.containsKey(productId)) {
            sendErrorResponse(resp, 404, "Item not found in cart");
            return;
        }

        if (quantity == 0) {
            // Remove item if quantity is 0
            cart.remove(productId);
        } else {
            // Update quantity
            CartItem item = cart.get(productId);
            Product product = item.getProduct();

            if (product.getQuantity() < quantity) {
                sendErrorResponse(resp, 400, "Insufficient stock. Available: " + product.getQuantity());
                return;
            }

            item.setQuantity(quantity);
        }

        session.setAttribute("cart", cart);

        // Calculate totals
        double subtotal = 0;
        int totalItems = 0;

        for (CartItem item : cart.values()) {
            subtotal += item.getUnitPrice() * item.getQuantity();
            totalItems += item.getQuantity();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cart updated successfully");
        response.put("items", cart.values());
        response.put("subtotal", subtotal);
        response.put("totalItems", totalItems);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleRemoveFromCart(int productId, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession();
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null || !cart.containsKey(productId)) {
            sendErrorResponse(resp, 404, "Item not found in cart");
            return;
        }

        cart.remove(productId);
        session.setAttribute("cart", cart);

        // Calculate totals
        double subtotal = 0;
        int totalItems = 0;

        for (CartItem item : cart.values()) {
            subtotal += item.getUnitPrice() * item.getQuantity();
            totalItems += item.getQuantity();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Item removed from cart successfully");
        response.put("items", cart.values());
        response.put("subtotal", subtotal);
        response.put("totalItems", totalItems);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleClearCart(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        session.removeAttribute("cart");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cart cleared successfully");
        response.put("items", new HashMap<>());
        response.put("subtotal", 0);
        response.put("totalItems", 0);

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
