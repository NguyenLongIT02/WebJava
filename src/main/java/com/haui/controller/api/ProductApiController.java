package com.haui.controller.api;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.core.FileItem;
import org.apache.commons.fileupload2.jakarta.servlet6.JakartaServletFileUpload;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haui.entity.Category;
import com.haui.entity.Product;
import com.haui.service.CategoryService;
import com.haui.service.ProductService;
import com.haui.service.Impl.CategoryServiceImpl;
import com.haui.service.Impl.ProductServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST API Controller for Product Management
 * Endpoints:
 * - GET /api/products - Get all products
 * - GET /api/products/{id} - Get product by ID
 * - POST /api/products - Create new product
 * - PUT /api/products/{id} - Update product
 * - DELETE /api/products/{id} - Delete product
 * - GET /api/products/search - Search products
 */
@WebServlet(urlPatterns = "/api/products/*")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, maxFileSize = 1024 * 1024 * 10, maxRequestSize = 1024 * 1024 * 50)
public class ProductApiController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private ProductService productService = new ProductServiceImpl();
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
                // GET /api/products - Get all products
                handleGetAllProducts(req, resp);
            } else if (pathInfo.matches("/\\d+")) {
                // GET /api/products/{id} - Get product by ID
                int productId = Integer.parseInt(pathInfo.substring(1));
                handleGetProductById(productId, resp);
            } else if (pathInfo.equals("/search")) {
                // GET /api/products/search?name=xxx - Search products
                handleSearchProducts(req, resp);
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
            // POST /api/products - Create new product
            handleCreateProduct(req, resp);
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error creating product: " + e.getMessage());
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
                // PUT /api/products/{id} - Update product
                int productId = Integer.parseInt(pathInfo.substring(1));
                handleUpdateProduct(productId, req, resp);
            } else {
                sendErrorResponse(resp, 400, "Product ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error updating product: " + e.getMessage());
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
                // DELETE /api/products/{id} - Delete product
                int productId = Integer.parseInt(pathInfo.substring(1));
                handleDeleteProduct(productId, resp);
            } else {
                sendErrorResponse(resp, 400, "Product ID is required");
            }
        } catch (Exception e) {
            sendErrorResponse(resp, 500, "Error deleting product: " + e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // ==================== HANDLER METHODS ====================

    private void handleGetAllProducts(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Product> products = productService.getAll();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", products);
        response.put("total", products.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleGetProductById(int productId, HttpServletResponse resp) throws IOException {
        Product product = productService.get(productId);

        if (product != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", product);

            resp.getWriter().write(objectMapper.writeValueAsString(response));
        } else {
            sendErrorResponse(resp, 404, "Product not found");
        }
    }

    private void handleSearchProducts(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = req.getParameter("name");
        String categoryId = req.getParameter("categoryId");

        List<Product> products;

        if (name != null && !name.isEmpty()) {
            products = productService.seachByName(name);
        } else if (categoryId != null && !categoryId.isEmpty()) {
            products = productService.seachByCategory(Integer.parseInt(categoryId));
        } else {
            products = productService.getAll();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", products);
        response.put("total", products.size());

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleCreateProduct(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Product product = new Product();
        DiskFileItemFactory factory = DiskFileItemFactory.builder().get();
        JakartaServletFileUpload upload = new JakartaServletFileUpload(factory);

        List<FileItem> items = upload.parseRequest(req);

        for (FileItem item : items) {
            if (item.getFieldName().equals("name")) {
                product.setName(item.getString(StandardCharsets.UTF_8));
            } else if (item.getFieldName().equals("category")) {
                Category category = categoryService.get(Integer.parseInt(item.getString()));
                product.setCategory(category);
            } else if (item.getFieldName().equals("description")) {
                product.setDes(item.getString(StandardCharsets.UTF_8));
            } else if (item.getFieldName().equals("price")) {
                product.setPrice(Long.parseLong(item.getString()));
            } else if (item.getFieldName().equals("quantity")) {
                product.setQuantity(Integer.parseInt(item.getString()));
            } else if (item.getFieldName().equals("image")) {
                if (item.getSize() > 0) {
                    String uploadDir = getServletContext().getRealPath("/templates/user/img");
                    String originalFileName = item.getName();

                    Path uploadPath = Paths.get(uploadDir);
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }

                    Path filePath = Paths.get(uploadDir, originalFileName);

                    try (InputStream input = item.getInputStream()) {
                        Files.copy(input, filePath, StandardCopyOption.REPLACE_EXISTING);
                    }

                    product.setImage(originalFileName);
                } else {
                    product.setImage(null);
                }
            }
        }

        // Validate
        if (product.getName() == null || product.getName().isEmpty()) {
            sendErrorResponse(resp, 400, "Product name is required");
            return;
        }

        if (product.getPrice() <= 0) {
            sendErrorResponse(resp, 400, "Price must be greater than 0");
            return;
        }

        productService.insert(product);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Product created successfully");
        response.put("data", product);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleUpdateProduct(int productId, HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Product existingProduct = productService.get(productId);

        if (existingProduct == null) {
            sendErrorResponse(resp, 404, "Product not found");
            return;
        }

        DiskFileItemFactory factory = DiskFileItemFactory.builder().get();
        JakartaServletFileUpload upload = new JakartaServletFileUpload(factory);

        List<FileItem> items = upload.parseRequest(req);

        for (FileItem item : items) {
            if (item.getFieldName().equals("name")) {
                existingProduct.setName(item.getString(StandardCharsets.UTF_8));
            } else if (item.getFieldName().equals("category")) {
                Category category = categoryService.get(Integer.parseInt(item.getString()));
                existingProduct.setCategory(category);
            } else if (item.getFieldName().equals("description")) {
                existingProduct.setDes(item.getString(StandardCharsets.UTF_8));
            } else if (item.getFieldName().equals("price")) {
                existingProduct.setPrice(Long.parseLong(item.getString()));
            } else if (item.getFieldName().equals("quantity")) {
                existingProduct.setQuantity(Integer.parseInt(item.getString()));
            } else if (item.getFieldName().equals("image")) {
                if (item.getSize() > 0) {
                    String uploadDir = getServletContext().getRealPath("/templates/user/img");
                    String originalFileName = item.getName();

                    Path uploadPath = Paths.get(uploadDir);
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }

                    Path filePath = Paths.get(uploadDir, originalFileName);

                    try (InputStream input = item.getInputStream()) {
                        Files.copy(input, filePath, StandardCopyOption.REPLACE_EXISTING);
                    }

                    existingProduct.setImage(originalFileName);
                }
            }
        }

        productService.edit(existingProduct);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Product updated successfully");
        response.put("data", existingProduct);

        resp.getWriter().write(objectMapper.writeValueAsString(response));
    }

    private void handleDeleteProduct(int productId, HttpServletResponse resp) throws IOException {
        Product product = productService.get(productId);

        if (product == null) {
            sendErrorResponse(resp, 404, "Product not found");
            return;
        }

        productService.delete(productId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Product deleted successfully");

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
