package com.haui.controller.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haui.entity.Category;
import com.haui.service.CategoryService;
import com.haui.service.Impl.CategoryServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST API Controller for Category Management
 * Endpoints:
 * - GET /api/categories - Get all categories
 * - GET /api/categories/{id} - Get category by ID
 * - POST /api/categories - Create new category
 * - PUT /api/categories/{id} - Update category
 * - DELETE /api/categories/{id} - Delete category
 */
@WebServlet(urlPatterns = "/api/categories/*")
public class CategoryApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private CategoryService categoryService = new CategoryServiceImpl();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // GET /api/categories - Get all categories
                handleGetAllCategories(resp);
            } else if (pathInfo.matches("/\\d+")) {
                // GET /api/categories/{id} - Get category by ID
                int categoryId = Integer.parseInt(pathInfo.substring(1));
                handleGetCategoryById(categoryId, resp);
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

        try {
            // POST /api/categories - Create new category
            handleCreateCategory(req, resp);
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error creating category: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo != null && pathInfo.matches("/\\d+")) {
                // PUT /api/categories/{id} - Update category
                int categoryId = Integer.parseInt(pathInfo.substring(1));
                handleUpdateCategory(categoryId, req, resp);
            } else {
                sendErrorResponse(resp, 400, "Category ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error updating category: " + e.getMessage());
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
                // DELETE /api/categories/{id} - Delete category
                int categoryId = Integer.parseInt(pathInfo.substring(1));
                handleDeleteCategory(categoryId, resp);
            } else {
                sendErrorResponse(resp, 400, "Category ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error deleting category: " + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ==================== HANDLER METHODS ====================

    private void handleGetAllCategories(HttpServletResponse resp) throws IOException {
        List<Category> categories = categoryService.getAll();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", categories);
        response.put("total", categories.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleGetCategoryById(int categoryId, HttpServletResponse resp) throws IOException {
        Category category = categoryService.get(categoryId);

        if (category != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", category);

            resp.getWriter().write(objectMapper.writeValueAsString(response));
        } else {
            sendErrorResponse(resp, 404, "Category not found");
        }
    }

    @SuppressWarnings("unchecked")
    private void handleCreateCategory(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // Parse JSON request
        Map<String, String> requestData = objectMapper.readValue(req.getReader(), Map.class);

        String name = requestData.get("name");

        // Validate
        if (name == null || name.isEmpty()) {
            sendErrorResponse(resp, 400, "Category name is required");
            return;
        }

        // Create category
        Category category = new Category();
        category.setName(name);

        categoryService.insert(category);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Category created successfully");
        response.put("data", category);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    @SuppressWarnings("unchecked")
    private void handleUpdateCategory(int categoryId, HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        Category existingCategory = categoryService.get(categoryId);

        if (existingCategory == null) {
            sendErrorResponse(resp, 404, "Category not found");
            return;
        }

        // Parse JSON request
        Map<String, String> requestData = objectMapper.readValue(req.getReader(), Map.class);

        String name = requestData.get("name");

        // Validate
        if (name == null || name.isEmpty()) {
            sendErrorResponse(resp, 400, "Category name is required");
            return;
        }

        // Update category
        existingCategory.setName(name);
        categoryService.edit(existingCategory);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Category updated successfully");
        response.put("data", existingCategory);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleDeleteCategory(int categoryId, HttpServletResponse resp) throws IOException {
        Category category = categoryService.get(categoryId);

        if (category == null) {
            sendErrorResponse(resp, 404, "Category not found");
            return;
        }

        categoryService.delete(categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Category deleted successfully");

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
