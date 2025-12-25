<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/admin/headlink.jsp" %>
                <meta charset="utf-8">
                <title>Product List - Admin</title>
                <script src="<c:url value='/js/api-utils.js' />"></script>
                <style>
                    /* === FIX NHÁY CHỮ TRIỆT ĐỂ === */

                    /* 1. Font Rendering */
                    * {
                        -webkit-font-smoothing: antialiased !important;
                        -moz-osx-font-smoothing: grayscale !important;
                        text-rendering: optimizeLegibility !important;
                    }

                    /* 2. Table Layout - CỐ ĐỊNH TUYỆT ĐỐI */
                    .table {
                        table-layout: fixed !important;
                        width: 100% !important;
                        border-collapse: separate !important;
                        border-spacing: 0 !important;
                    }

                    /* 3. Table Header */
                    .table th {
                        vertical-align: middle !important;
                        padding: 12px 8px !important;
                        font-weight: 600 !important;
                        border-bottom: 2px solid #dee2e6 !important;
                        background-color: #f8f9fa !important;
                        white-space: nowrap !important;
                    }

                    /* 4. Table Cells - BASE STYLES */
                    .table td {
                        /* Dimensions - CỐ ĐỊNH */
                        height: 70px !important;
                        min-height: 70px !important;
                        max-height: 70px !important;

                        /* Alignment */
                        vertical-align: middle !important;
                        padding: 12px 8px !important;
                        line-height: 1.5 !important;

                        /* Text - MẶC ĐỊNH KHÔNG WRAP */
                        white-space: nowrap !important;
                        overflow: hidden !important;
                        text-overflow: ellipsis !important;

                        /* Anti-flicker */
                        position: relative !important;
                        will-change: auto !important;
                        transform: translateZ(0) !important;
                        -webkit-transform: translateZ(0) !important;
                        backface-visibility: hidden !important;
                        -webkit-backface-visibility: hidden !important;
                    }

                    /* 5. Cột Tên Sản Phẩm (cột 3) */
                    .table td:nth-child(3) {
                        max-width: 200px !important;
                    }

                    /* 6. Cột Mô Tả (cột 6) - QUAN TRỌNG NHẤT */
                    .table td:nth-child(6) {
                        max-width: 300px !important;
                        font-size: 0.85rem !important;
                        color: #666 !important;
                        /* KHÔNG cho text thay đổi */
                        pointer-events: none !important;
                    }

                    /* 7. Image - Cố Định Size */
                    .table img {
                        display: block !important;
                        margin: 0 auto !important;
                        width: 50px !important;
                        height: 50px !important;
                        min-width: 50px !important;
                        min-height: 50px !important;
                        max-width: 50px !important;
                        max-height: 50px !important;
                    }

                    /* 8. DISABLE HOÀN TOÀN ANIMATIONS & TRANSITIONS */
                    .table,
                    .table *,
                    .table tbody,
                    .table tbody tr,
                    .table tbody tr td,
                    .table tbody tr td * {
                        transition: none !important;
                        animation: none !important;
                        transform: translateZ(0) !important;
                    }

                    /* 9. Hover - CHỈ ĐỔI MÀU NỀN */
                    .table tbody tr:hover {
                        background-color: #f8f9fa !important;
                    }

                    /* 10. Hover Text - GIỮ NGUYÊN */
                    .table tbody tr:hover td {
                        transform: translateZ(0) !important;
                    }

                    /* 11. Button & Badge - Enable Pointer Events */
                    .table .btn,
                    .table .badge {
                        pointer-events: auto !important;
                        margin: 2px !important;
                        vertical-align: middle !important;
                        display: inline-block !important;
                    }
                </style>
    </head>

    <body>
        <%@ include file="/common/admin/header.jsp" %>

            <div class="container-fluid">
                <div class="row">
                    <div class="col-md-12">
                        <div class="card">
                            <div class="card-header d-flex justify-content-between align-items-center">
                                <h4 class="card-title">Danh Sách Sản Phẩm</h4>
                                <a href="addproduct" class="btn btn-primary">
                                    <i class="fa fa-plus"></i> Thêm sản phẩm
                                </a>
                            </div>
                            <div class="card-body">
                                <div class="row mb-3">
                                    <div class="col-md-6">
                                        <div class="input-group">
                                            <input type="text" class="form-control" id="searchInput"
                                                placeholder="Tìm kiếm sản phẩm...">
                                            <button class="btn btn-primary" onclick="searchProducts()">
                                                <i class="fa fa-search"></i> Tìm
                                            </button>
                                        </div>
                                    </div>
                                </div>

                                <div id="loading" style="display:none; text-align:center; padding:50px;">
                                    <i class="fas fa-spinner fa-spin fa-3x"></i>
                                    <p>Đang tải danh sách sản phẩm...</p>
                                </div>

                                <div id="productTableContainer" style="display:none;">
                                    <div class="table-responsive">
                                        <table class="table table-hover">
                                            <thead>
                                                <tr>
                                                    <th style="width: 5%;">ID</th>
                                                    <th style="width: 8%;">Hình ảnh</th>
                                                    <th style="width: 15%;">Tên sản phẩm</th>
                                                    <th style="width: 12%;">Danh mục</th>
                                                    <th style="width: 10%;">Giá</th>
                                                    <th style="width: 30%;">Mô tả</th>
                                                    <th style="width: 10%;">Số lượng</th>
                                                    <th style="width: 10%;">Thao tác</th>
                                                </tr>
                                            </thead>
                                            <tbody id="productTableBody"></tbody>
                                        </table>
                                    </div>

                                    <div class="d-flex justify-content-between align-items-center mt-3">
                                        <div>
                                            <span>Tổng số: <strong id="totalProducts">0</strong> sản phẩm</span>
                                        </div>
                                    </div>
                                </div>

                                <div id="emptyState" style="display:none; text-align:center; padding:50px;">
                                    <i class="fas fa-box-open fa-5x text-muted mb-3"></i>
                                    <h4>Chưa có sản phẩm nào</h4>
                                    <p>Hãy thêm sản phẩm đầu tiên của bạn!</p>
                                    <a href="addproduct" class="btn btn-primary">
                                        <i class="fa fa-plus"></i> Thêm sản phẩm
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/admin/footer.jsp" %>

                <script>
                    let allProducts = [];

                    document.addEventListener('DOMContentLoaded', loadProducts);

                    async function loadProducts() {
                        showLoading('loading');
                        document.getElementById('productTableContainer').style.display = 'none';
                        document.getElementById('emptyState').style.display = 'none';

                        try {
                            const response = await apiGet('/products');

                            if (response.success) {
                                allProducts = response.data;
                                renderProducts(allProducts);
                            } else {
                                showError('Không thể tải danh sách sản phẩm!');
                            }
                        } catch (error) {
                            console.error('Error loading products:', error);
                            showError('Lỗi kết nối!');
                        } finally {
                            hideLoading('loading');
                        }
                    }

                    function renderProducts(products) {
                        if (products.length === 0) {
                            document.getElementById('emptyState').style.display = 'block';
                            return;
                        }

                        // Debug: Xem cấu trúc data
                        console.log('Products data:', products);
                        if (products.length > 0) {
                            console.log('First product:', products[0]);
                            console.log('Price value:', products[0].price);
                        }

                        document.getElementById('productTableContainer').style.display = 'block';
                        document.getElementById('totalProducts').textContent = products.length;

                        const tbody = document.getElementById('productTableBody');
                        tbody.innerHTML = products.map(product => {
                            // Format giá trực tiếp để tránh escape issue
                            const priceValue = product.price ? Number(product.price).toFixed(2) : '0.00';
                            const description = product.des || product.description || 'Chưa có mô tả';

                            return `
        <tr>
            <td>${product.id}</td>
            <td>
                <img src="<c:url value='/templates/user/img/${product.image}' />" 
                     alt="${product.name}" style="width: 50px; height: 50px; object-fit: cover;" 
                     class="img-thumbnail">
            </td>
            <td>${product.name}</td>
            <td>${product.category ? product.category.name : 'N/A'}</td>
            <td>$${priceValue}</td>
            <td>${description}</td>
            <td><span class="badge ${product.quantity > 10 ? 'bg-success' : product.quantity > 0 ? 'bg-warning' : 'bg-danger'}">${product.quantity}</span></td>
            <td>
                <a href="editproduct?id=${product.id}" class="btn btn-sm btn-info" title="Sửa">
                    <i class="fa fa-edit"></i>
                </a>
                <button onclick="deleteProduct(${product.id}, '${product.name}')" 
                        class="btn btn-sm btn-danger" title="Xóa">
                    <i class="fa fa-trash"></i>
                </button>
            </td>
        </tr>
    `;
                        }).join('');
                    }

                    // Format giá tiền $
                    function formatPrice(price) {
                        if (!price || isNaN(price)) {
                            console.error('Invalid price:', price);
                            return '$0.00';
                        }
                        return '$' + Number(price).toFixed(2);
                    }

                    async function searchProducts() {
                        const searchTerm = document.getElementById('searchInput').value.trim();

                        if (!searchTerm) {
                            renderProducts(allProducts);
                            return;
                        }

                        showLoading('loading');
                        document.getElementById('productTableContainer').style.display = 'none';

                        try {
                            const response = await apiGet(`/products/search?name=${encodeURIComponent(searchTerm)}`);

                            if (response.success) {
                                renderProducts(response.data);
                            }
                        } catch (error) {
                            console.error('Error searching:', error);
                            showError('Lỗi tìm kiếm!');
                        } finally {
                            hideLoading('loading');
                        }
                    }

                    async function deleteProduct(productId, productName) {
                        if (!confirm(`Bạn có chắc muốn xóa sản phẩm "${productName}"?`)) {
                            return;
                        }

                        try {
                            const response = await apiDelete(`/products/${productId}`);

                            if (response.success) {
                                showSuccess('Đã xóa sản phẩm!');
                                loadProducts(); // Reload list
                            } else {
                                showError(response.error || 'Không thể xóa sản phẩm!');
                            }
                        } catch (error) {
                            console.error('Error deleting product:', error);
                            showError('Lỗi kết nối!');
                        }
                    }

                    // Enter key for search
                    document.getElementById('searchInput').addEventListener('keypress', function (e) {
                        if (e.key === 'Enter') {
                            searchProducts();
                        }
                    });
                </script>
    </body>

    </html>