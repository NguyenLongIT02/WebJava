<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/headlink.jsp" %>
                <meta charset="utf-8">
                <title>Cart - Fruitables</title>
                <meta content="width=device-width, initial-scale=1.0" name="viewport">
                <script src="<c:url value='/js/api-utils.js' />"></script>
    </head>

    <body>
        <%@ include file="/common/header.jsp" %>

            <div class="container-fluid page-header py-5">
                <h1 class="text-center text-white display-6">Giỏ Hàng</h1>
                <ol class="breadcrumb justify-content-center mb-0">
                    <li class="breadcrumb-item"><a href="index">Trang chủ</a></li>
                    <li class="breadcrumb-item active text-white">Giỏ hàng</li>
                </ol>
            </div>

            <div class="container-fluid py-5">
                <div class="container py-5">
                    <div id="loading" style="display:none; text-align:center; padding:50px;">
                        <i class="fas fa-spinner fa-spin fa-3x"></i>
                        <p>Đang tải giỏ hàng...</p>
                    </div>

                    <div id="emptyCart" style="display:none; text-align:center; padding:50px;">
                        <i class="fas fa-shopping-cart fa-5x text-muted mb-4"></i>
                        <h3>Giỏ hàng trống!</h3>
                        <p>Hãy thêm sản phẩm vào giỏ hàng của bạn</p>
                        <a href="shop" class="btn btn-primary">Tiếp tục mua sắm</a>
                    </div>

                    <div id="cartContent" style="display:none;">
                        <div class="table-responsive">
                            <table class="table">
                                <thead>
                                    <tr>
                                        <th>Sản phẩm</th>
                                        <th>Tên</th>
                                        <th>Giá</th>
                                        <th>Số lượng</th>
                                        <th>Tổng</th>
                                        <th>Xóa</th>
                                    </tr>
                                </thead>
                                <tbody id="cartItems"></tbody>
                            </table>
                        </div>

                        <div class="row g-4 justify-content-end">
                            <div class="col-8"></div>
                            <div class="col-sm-8 col-md-7 col-lg-6 col-xl-4">
                                <div class="bg-light rounded">
                                    <div class="p-4">
                                        <h1 class="display-6 mb-4">Tổng <span class="fw-normal">giỏ hàng</span></h1>
                                        <div class="d-flex justify-content-between mb-4">
                                            <h5 class="mb-0 me-4">Tạm tính:</h5>
                                            <p class="mb-0" id="subtotal">$0.00</p>
                                        </div>
                                        <div class="d-flex justify-content-between">
                                            <h5 class="mb-0 me-4">Phí vận chuyển</h5>
                                            <div>
                                                <p class="mb-0">Miễn phí</p>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="py-4 mb-4 border-top border-bottom d-flex justify-content-between">
                                        <h5 class="mb-0 ps-4 me-4">Tổng cộng</h5>
                                        <p class="mb-0 pe-4" id="total">$0.00</p>
                                    </div>
                                    <button onclick="proceedToCheckout()"
                                        class="btn border-secondary rounded-pill px-4 py-3 text-primary text-uppercase mb-4 ms-4">
                                        Thanh toán
                                    </button>
                                    <button onclick="clearCart()"
                                        class="btn btn-danger rounded-pill px-4 py-3 text-white text-uppercase mb-4 ms-2">
                                        Xóa giỏ hàng
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/footer.jsp" %>
                <%@ include file="/common/lastBodyScript.jsp" %>

                    <script>
                        let cart = {};

                        document.addEventListener('DOMContentLoaded', loadCart);

                        async function loadCart() {
                            showLoading('loading');
                            document.getElementById('cartContent').style.display = 'none';
                            document.getElementById('emptyCart').style.display = 'none';

                            try {
                                const response = await apiGet('/cart');

                                if (response.success) {
                                    cart = response.cart || {};
                                    renderCart();
                                }
                            } catch (error) {
                                console.error('Error loading cart:', error);
                                showError('Không thể tải giỏ hàng!');
                            } finally {
                                hideLoading('loading');
                            }
                        }

                        function renderCart() {
                            const cartItems = Object.values(cart);

                            if (cartItems.length === 0) {
                                document.getElementById('emptyCart').style.display = 'block';
                                return;
                            }

                            document.getElementById('cartContent').style.display = 'block';

                            const tbody = document.getElementById('cartItems');
                            tbody.innerHTML = cartItems.map(item => `
        <tr>
            <td>
                <img src="<c:url value='/templates/user/img/${item.product.image}' />" 
                     class="img-fluid rounded" style="width: 80px; height: 80px;" alt="${item.product.name}">
            </td>
            <td>
                <p class="mb-0 mt-4">${item.product.name}</p>
            </td>
            <td>
                <p class="mb-0 mt-4">$${item.product.price}</p>
            </td>
            <td>
                <div class="input-group quantity mt-4" style="width: 100px;">
                    <div class="input-group-btn">
                        <button class="btn btn-sm btn-minus rounded-circle bg-light border" 
                                onclick="updateQuantity(${item.product.id}, ${item.quantity - 1})">
                            <i class="fa fa-minus"></i>
                        </button>
                    </div>
                    <input type="text" class="form-control form-control-sm text-center border-0" 
                           value="${item.quantity}" readonly>
                    <div class="input-group-btn">
                        <button class="btn btn-sm btn-plus rounded-circle bg-light border" 
                                onclick="updateQuantity(${item.product.id}, ${item.quantity + 1})">
                            <i class="fa fa-plus"></i>
                        </button>
                    </div>
                </div>
            </td>
            <td>
                <p class="mb-0 mt-4">$${(item.product.price * item.quantity).toFixed(2)}</p>
            </td>
            <td>
                <button class="btn btn-md rounded-circle bg-light border mt-4" 
                        onclick="removeItem(${item.product.id})">
                    <i class="fa fa-times text-danger"></i>
                </button>
            </td>
        </tr>
    `).join('');

                            calculateTotal();
                        }

                        function calculateTotal() {
                            const cartItems = Object.values(cart);
                            const subtotal = cartItems.reduce((sum, item) => sum + (item.product.price * item.quantity), 0);

                            document.getElementById('subtotal').textContent = '$' + subtotal.toFixed(2);
                            document.getElementById('total').textContent = '$' + subtotal.toFixed(2);
                        }

                        async function updateQuantity(productId, newQuantity) {
                            if (newQuantity < 1) return;

                            try {
                                const response = await apiPut('/cart/update', {
                                    productId: productId,
                                    quantity: newQuantity
                                });

                                if (response.success) {
                                    loadCart();
                                } else {
                                    showError(response.error || 'Không thể cập nhật!');
                                }
                            } catch (error) {
                                console.error('Error updating quantity:', error);
                                showError('Lỗi kết nối!');
                            }
                        }

                        async function removeItem(productId) {
                            if (!confirm('Bạn có chắc muốn xóa sản phẩm này?')) return;

                            try {
                                const response = await apiDelete(`/cart/remove/${productId}`);

                                if (response.success) {
                                    showSuccess('Đã xóa sản phẩm!');
                                    loadCart();
                                } else {
                                    showError(response.error || 'Không thể xóa!');
                                }
                            } catch (error) {
                                console.error('Error removing item:', error);
                                showError('Lỗi kết nối!');
                            }
                        }

                        async function clearCart() {
                            if (!confirm('Bạn có chắc muốn xóa toàn bộ giỏ hàng?')) return;

                            try {
                                const response = await apiDelete('/cart/clear');

                                if (response.success) {
                                    showSuccess('Đã xóa giỏ hàng!');
                                    loadCart();
                                } else {
                                    showError(response.error || 'Không thể xóa!');
                                }
                            } catch (error) {
                                console.error('Error clearing cart:', error);
                                showError('Lỗi kết nối!');
                            }
                        }

                        function proceedToCheckout() {
                            window.location.href = 'checkout';
                        }
                    </script>
    </body>

    </html>