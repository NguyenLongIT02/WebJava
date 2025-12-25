package com.haui.controller.admin;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.haui.entity.Category;
import com.haui.service.CategoryService;

/**
 * Controller tổng hợp để xử lý CRUD operations cho Category
 * URL: /admin/category
 * 
 * Actions:
 * - create: Thêm danh mục mới
 * - update: Cập nhật danh mục
 * - delete: Xóa danh mục
 * - (default): Hiển thị trang quản lý
 */
// VÔ HIỆU HÓA - DÙNG CategoryController (category.jsp) THAY THẾ
// @WebServlet("/admin/category")
public class CategoryCRUDController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private CategoryService categoryService;

    @Override
    public void init() throws ServletException {
        // CategoryService là interface, cần dùng implementation
        categoryService = new com.haui.service.Impl.CategoryServiceImpl();
    }

    /**
     * GET: Hiển thị trang quản lý danh mục
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Lấy danh sách tất cả categories
            List<Category> categoryList = categoryService.getAll();

            // Set attribute
            request.setAttribute("categoryList", categoryList);

            // Forward to JSP
            request.getRequestDispatcher("/views/admin/category-crud.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Không thể tải danh sách danh mục: " + e.getMessage());
            request.getRequestDispatcher("/views/admin/category-crud.jsp").forward(request, response);
        }
    }

    /**
     * POST: Xử lý Create, Update, Delete
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set encoding
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        // Lấy action
        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                handleCreate(request, response);
            } else if ("update".equals(action)) {
                handleUpdate(request, response);
            } else if ("delete".equals(action)) {
                handleDelete(request, response);
            } else {
                // Default: redirect to GET
                response.sendRedirect(request.getContextPath() + "/admin/category");
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Lỗi: " + e.getMessage());
            doGet(request, response);
        }
    }

    /**
     * Xử lý tạo danh mục mới
     */
    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy parameters
        String categoryName = request.getParameter("categoryName");
        // String icon = request.getParameter("icon"); // TODO: Sử dụng khi database có
        // field này
        // String description = request.getParameter("description"); // TODO: Sử dụng
        // khi database có field này

        // Validation
        if (categoryName == null || categoryName.trim().isEmpty()) {
            request.setAttribute("error", "Tên danh mục không được để trống!");
            doGet(request, response);
            return;
        }

        try {
            // Tạo Category object
            Category category = new Category();
            category.setName(categoryName.trim());
            // Note: Nếu database có field icon, description thì set vào

            // Gọi service để insert (void method)
            categoryService.insert(category);

            // Success: Redirect với message
            response.sendRedirect(request.getContextPath() + "/admin/category?success=create");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Lỗi khi thêm danh mục: " + e.getMessage());
            doGet(request, response);
        }
    }

    /**
     * Xử lý cập nhật danh mục
     */
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy parameters
        String categoryIdStr = request.getParameter("categoryId");
        String categoryName = request.getParameter("categoryName");
        // String icon = request.getParameter("icon"); // TODO: Sử dụng khi database có
        // field này
        // String description = request.getParameter("description"); // TODO: Sử dụng
        // khi database có field này

        // Validation
        if (categoryIdStr == null || categoryIdStr.trim().isEmpty()) {
            request.setAttribute("error", "ID danh mục không hợp lệ!");
            doGet(request, response);
            return;
        }

        if (categoryName == null || categoryName.trim().isEmpty()) {
            request.setAttribute("error", "Tên danh mục không được để trống!");
            doGet(request, response);
            return;
        }

        try {
            int categoryId = Integer.parseInt(categoryIdStr);

            // Lấy category hiện tại
            Category category = categoryService.get(categoryId);

            if (category == null) {
                request.setAttribute("error", "Không tìm thấy danh mục!");
                doGet(request, response);
                return;
            }

            // Update thông tin
            category.setName(categoryName.trim());
            // Note: Nếu có field icon, description thì update

            // Gọi service để update (void method)
            categoryService.edit(category);

            // Success: Redirect với message
            response.sendRedirect(request.getContextPath() + "/admin/category?success=update");

        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID danh mục không hợp lệ!");
            doGet(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Lỗi khi cập nhật danh mục: " + e.getMessage());
            doGet(request, response);
        }
    }

    /**
     * Xử lý xóa danh mục
     */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy parameter
        String categoryIdStr = request.getParameter("categoryId");

        // Validation
        if (categoryIdStr == null || categoryIdStr.trim().isEmpty()) {
            request.setAttribute("error", "ID danh mục không hợp lệ!");
            doGet(request, response);
            return;
        }

        try {
            int categoryId = Integer.parseInt(categoryIdStr);

            // Kiểm tra xem có sản phẩm nào đang dùng category này không
            // Note: Nên thêm method checkProductsInCategory() trong service

            // Gọi service để delete (void method)
            categoryService.delete(categoryId);

            // Success: Redirect với message
            response.sendRedirect(request.getContextPath() + "/admin/category?success=delete");

        } catch (NumberFormatException e) {
            request.setAttribute("error", "ID danh mục không hợp lệ!");
            doGet(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Lỗi khi xóa danh mục: " + e.getMessage());
            doGet(request, response);
        }
    }
}
