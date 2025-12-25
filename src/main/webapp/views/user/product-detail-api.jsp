<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/headlink.jsp" %>
                <meta charset="utf-8">
                <title>Product Detail - Fruitables</title>
                <meta content="width=device-width, initial-scale=1.0" name="viewport">
                <script src="<c:url value='/js/api-utils.js' />"></script>
    </head>

    <body>
        <%@ include file="/common/header.jsp" %>

            <div class="container-fluid page-header py-5">
                <h1 class="text-center text-white display-6">Chi tiết sản phẩm</h1>
            </div>

            <div class="container-fluid py-5 mt-5">
                <div class="container py-5">
                    <div id="loading" style="display:none; text-align:center; padding:50px;">
                        <i class="fas fa-spinner fa-spin fa-3x"></i>
                        <p>Đang tải sản phẩm...</p>
                    </div>

                    <div id="productDetail" style="display:none;">
                        <div class="row g-4 mb-5">
                            <div class="col-lg-8 col-xl-9">
                                <div class="row g-4">
                                    <div class="col-lg-6">
                                        <div class="border rounded">
                                            <img id="productImage" src="" class="img-fluid rounded" alt="">
                                        </div>
                                    </div>
                                    <div class="col-lg-6">
                                        <h4 class="fw-bold mb-3" id="productName"></h4>
                                        <p class="mb-3" id="productCategory"></p>
                                        <h5 class="fw-bold mb-3" id="productPrice"></h5>
                                        <div class="d-flex mb-4">
                                            <i class="fa fa-star text-secondary"></i>
                                            <i class="fa fa-star text-secondary"></i>
                                            <i class="fa fa-star text-secondary"></i>
                                            <i class="fa fa-star text-secondary"></i>
                                            <i class="fa fa-star"></i>
                                        </div>
                                        <p class="mb-4" id="productDescription"></p>
                                        <p class="mb-4">Số lượng còn: <span id="productStock" class="fw-bold"></span>
                                        </p>

                                        <div class="input-group quantity mb-5" style="width: 100px;">
                                            <div class="input-group-btn">
                                                <button class="btn btn-sm btn-minus rounded-circle bg-light border"
                                                    onclick="changeQuantity(-1)">
                                                    <i class="fa fa-minus"></i>
                                                </button>
                                            </div>
                                            <input type="text" id="quantity"
                                                class="form-control form-control-sm text-center border-0" value="1"
                                                readonly>
                                            <div class="input-group-btn">
                                                <button class="btn btn-sm btn-plus rounded-circle bg-light border"
                                                    onclick="changeQuantity(1)">
                                                    <i class="fa fa-plus"></i>
                                                </button>
                                            </div>
                                        </div>

                                        <button onclick="addToCartWithQuantity()"
                                            class="btn border border-secondary rounded-pill px-4 py-2 mb-4 text-primary">
                                            <i class="fa fa-shopping-bag me-2 text-primary"></i> Thêm vào giỏ
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/footer.jsp" %>
                <%@ include file="/common/lastBodyScript.jsp" %>

                    <script>
                        let currentProduct = null;
                        let currentQuantity = 1;

                        document.addEventListener('DOMContentLoaded', function () {
                            const urlParams = new URLSearchParams(window.location.search);
                            const productId = urlParams.get('id');

                            if (productId) {
                                loadProductDetail(productId);
                            } else {
                                showError('Không tìm thấy sản phẩm!');
                                setTimeout(() => window.location.href = 'shop', 2000);
                            }
                        });

                        async function loadProductDetail(productId) {
                            showLoading('loading');
                            document.getElementById('productDetail').style.display = 'none';

                            try {
                                const response = await apiGet(`/products/${productId}`);

                                if (response.success) {
                                    currentProduct = response.data;
                                    renderProductDetail(currentProduct);
                                } else {
                                    showError('Không tìm thấy sản phẩm!');
                                    setTimeout(() => window.location.href = 'shop', 2000);
                                }
                            } catch (error) {
                                console.error('Error loading product:', error);
                                showError('Lỗi kết nối!');
                            } finally {
                                hideLoading('loading');
                            }
                        }

                        function renderProductDetail(product) {
                            document.getElementById('productImage').src = `<c:url value='/templates/user/img/${product.image}' />`;
                            document.getElementById('productName').textContent = product.name;
                            document.getElementById('productCategory').textContent = product.category.name;
                            document.getElementById('productPrice').textContent = '$' + product.price;
                            document.getElementById('productDescription').textContent = product.des || 'Không có mô tả';
                            document.getElementById('productStock').textContent = product.quantity;

                            document.getElementById('productDetail').style.display = 'block';
                        }

                        function changeQuantity(delta) {
                            const newQuantity = currentQuantity + delta;

                            if (newQuantity < 1) return;
                            if (currentProduct && newQuantity > currentProduct.quantity) {
                                showError('Số lượng vượt quá tồn kho!');
                                return;
                            }

                            currentQuantity = newQuantity;
                            document.getElementById('quantity').value = currentQuantity;
                        }

                        async function addToCartWithQuantity() {
                            if (!currentProduct) return;

                            try {
                                const response = await apiPost('/cart/add', {
                                    productId: currentProduct.id,
                                    quantity: currentQuantity
                                });

                                if (response.success) {
                                    showSuccess(`Đã thêm ${currentQuantity} sản phẩm vào giỏ hàng!`);

                                    if (response.totalItems) {
                                        updateCartBadge(response.totalItems);
                                    }

                                    // Reset quantity
                                    currentQuantity = 1;
                                    document.getElementById('quantity').value = 1;
                                } else {
                                    showError(response.error || 'Không thể thêm vào giỏ!');
                                }
                            } catch (error) {
                                console.error('Error adding to cart:', error);
                                showError('Lỗi kết nối!');
                            }
                        }
                    </script>
    </body>

    </html>