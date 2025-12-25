<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
                <%@ include file="/common/headlink.jsp" %>
                    <meta charset="utf-8">
                    <title>Shop - Fruitables</title>
                    <meta content="width=device-width, initial-scale=1.0" name="viewport">
                    <!-- API Utilities -->
                    <script src="<c:url value='/js/api-utils.js' />"></script>
    </head>

    <body>
        <%@ include file="/common/header.jsp" %>

            <!-- Single Page Header -->
            <div class="container-fluid page-header py-5">
                <h1 class="text-center text-white display-6">Shop</h1>
                <ol class="breadcrumb justify-content-center mb-0">
                    <li class="breadcrumb-item"><a href="index">Trang chủ</a></li>
                    <li class="breadcrumb-item active text-white">Shop</li>
                </ol>
            </div>

            <!-- Fruits Shop Start -->
            <div class="container-fluid fruite py-5">
                <div class="container py-5">
                    <h1 class="mb-4">Fresh fruits shop</h1>
                    <div class="row g-4">
                        <div class="col-lg-12">
                            <div class="row g-4">
                                <div class="col-xl-3">
                                    <div class="input-group w-100 mx-auto d-flex">
                                        <input type="text" class="form-control p-3" id="searchInput"
                                            placeholder="Nhập từ cần tìm">
                                        <button type="button" onclick="searchProducts()" class="input-group-text p-3">
                                            <i class="fa fa-search"></i>
                                        </button>
                                    </div>
                                </div>
                                <div class="col-6"></div>
                                <div class="col-xl-3">
                                    <div class="bg-light ps-3 py-3 rounded d-flex justify-content-between mb-4">
                                        <label for="sortSelect">Sắp xếp:</label>
                                        <select id="sortSelect" class="border-0 form-select-sm bg-light me-3"
                                            onchange="sortProducts()">
                                            <option value="">Mặc định</option>
                                            <option value="name">Tên A-Z</option>
                                            <option value="price-asc">Giá tăng dần</option>
                                            <option value="price-desc">Giá giảm dần</option>
                                        </select>
                                    </div>
                                </div>
                            </div>
                            <div class="row g-4">
                                <div class="col-lg-3">
                                    <div class="row g-4">
                                        <div class="col-lg-12">
                                            <div class="mb-3">
                                                <h4>DANH MỤC</h4>
                                                <ul class="list-unstyled fruite-categorie" id="categoryList">
                                                    <li><a href="#" onclick="filterByCategory(null); return false;">Tất
                                                            cả</a></li>
                                                </ul>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                                <div class="col-lg-9">
                                    <!-- Loading -->
                                    <div id="loading" style="display:none; text-align:center; padding:50px;">
                                        <i class="fas fa-spinner fa-spin fa-3x"></i>
                                        <p>Đang tải sản phẩm...</p>
                                    </div>

                                    <!-- Products Grid -->
                                    <div class="row g-4 justify-content-center" id="productsGrid"></div>

                                    <!-- Pagination -->
                                    <div class="col-12">
                                        <div class="pagination d-flex justify-content-center mt-5" id="pagination">
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/footer.jsp" %>
                <%@ include file="/common/lastBodyScript.jsp" %>
                    <jsp:include page="/common/chatbot.jsp" />

                    <script>
                        let allProducts = [];
                        let filteredProducts = [];
                        let currentCategory = null;

                        // Load products on page load
                        document.addEventListener('DOMContentLoaded', function () {
                            loadProducts();
                            loadCategories();
                        });

                        // Load all products
                        async function loadProducts() {
                            showLoading('loading');

                            try {
                                const response = await apiGet('/products');

                                if (response.success) {
                                    allProducts = response.data;
                                    filteredProducts = allProducts;
                                    renderProducts(filteredProducts);
                                } else {
                                    showError('Không thể tải sản phẩm!');
                                }
                            } catch (error) {
                                console.error('Error loading products:', error);
                                showError('Lỗi kết nối!');
                            } finally {
                                hideLoading('loading');
                            }
                        }

                        // Load categories
                        async function loadCategories() {
                            try {
                                const response = await apiGet('/categories');

                                if (response.success) {
                                    renderCategories(response.data);
                                }
                            } catch (error) {
                                console.error('Error loading categories:', error);
                            }
                        }

                        // Render categories
                        function renderCategories(categories) {
                            const categoryList = document.getElementById('categoryList');
                            const html = '<li><a href="#" onclick="filterByCategory(null); return false;" style="text-transform: uppercase;">TẤT CẢ</a></li>' +
                                categories.map(cat => `
            <li>
                <div class="d-flex justify-content-between fruite-name">
                    <a href="#" onclick="filterByCategory(${cat.id}); return false;" style="text-transform: uppercase;">
                        ${cat.name}
                    </a>
                </div>
            </li>
        `).join('');
                            categoryList.innerHTML = html;
                        }

                        // Render products
                        function renderProducts(products) {
                            const grid = document.getElementById('productsGrid');

                            if (products.length === 0) {
                                grid.innerHTML = '<div class="col-12"><p class="text-center">Không tìm thấy sản phẩm nào!</p></div>';
                                return;
                            }

                            const html = products.map(product => `
        <div class="col-md-6 col-lg-6 col-xl-4">
            <div class="rounded position-relative fruite-item">
                <div class="fruite-img">
                    <a href="product?action=detail&id=${product.id}">
                        <img src="<c:url value='/templates/user/img/${product.image}' />" 
                             class="img-fluid w-100 rounded-top" alt="${product.name}">
                    </a>
                </div>
                <div class="text-white bg-secondary px-3 py-1 rounded position-absolute" 
                     style="top: 10px; left: 10px;">${product.category.name}</div>
                <div class="p-4 border border-secondary border-top-0 rounded-bottom">
                    <a href="product?action=detail&id=${product.id}">
                        <h4>${product.name}</h4>
                    </a>
                    <p style="color: #747D88;">${product.des || ''}</p>
                    <div class="d-flex justify-content-between flex-lg-wrap">
                        <p class="text-dark fs-5 fw-bold mb-0">$${product.price}</p>
                        <button onclick="addToCart(${product.id})" 
                                class="btn border border-secondary rounded-pill px-3 text-primary">
                            <i class="fa fa-shopping-bag me-2 text-primary"></i> Thêm hàng
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `).join('');

                            grid.innerHTML = html;
                        }

                        // Search products
                        async function searchProducts() {
                            const searchTerm = document.getElementById('searchInput').value.trim();

                            if (!searchTerm) {
                                filteredProducts = allProducts;
                                renderProducts(filteredProducts);
                                return;
                            }

                            showLoading('loading');

                            try {
                                const response = await apiGet(`/products/search?name=${encodeURIComponent(searchTerm)}`);

                                if (response.success) {
                                    filteredProducts = response.data;
                                    renderProducts(filteredProducts);
                                }
                            } catch (error) {
                                console.error('Error searching:', error);
                            } finally {
                                hideLoading('loading');
                            }
                        }

                        // Filter by category
                        async function filterByCategory(categoryId) {
                            currentCategory = categoryId;

                            if (!categoryId) {
                                filteredProducts = allProducts;
                                renderProducts(filteredProducts);
                                return;
                            }

                            showLoading('loading');

                            try {
                                const response = await apiGet(`/products/search?categoryId=${categoryId}`);

                                if (response.success) {
                                    filteredProducts = response.data;
                                    renderProducts(filteredProducts);
                                }
                            } catch (error) {
                                console.error('Error filtering:', error);
                            } finally {
                                hideLoading('loading');
                            }
                        }

                        // Sort products
                        function sortProducts() {
                            const sortValue = document.getElementById('sortSelect').value;
                            let sorted = [...filteredProducts];

                            switch (sortValue) {
                                case 'name':
                                    sorted.sort((a, b) => a.name.localeCompare(b.name));
                                    break;
                                case 'price-asc':
                                    sorted.sort((a, b) => a.price - b.price);
                                    break;
                                case 'price-desc':
                                    sorted.sort((a, b) => b.price - a.price);
                                    break;
                            }

                            renderProducts(sorted);
                        }

                        // Add to cart
                        async function addToCart(productId) {
                            try {
                                const response = await apiPost('/cart/add', {
                                    productId: productId,
                                    quantity: 1
                                });

                                if (response.success) {
                                    showSuccess('Đã thêm vào giỏ hàng!');
                                    // Update cart badge if exists
                                    if (response.totalItems) {
                                        updateCartBadge(response.totalItems);
                                    }
                                } else {
                                    showError(response.error || 'Không thể thêm vào giỏ!');
                                }
                            } catch (error) {
                                console.error('Error adding to cart:', error);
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