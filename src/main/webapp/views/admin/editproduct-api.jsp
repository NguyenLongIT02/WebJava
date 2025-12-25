<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/admin/headlink.jsp" %>
                <meta charset="utf-8">
                <title>Edit Product - Admin</title>
                <script src="<c:url value='/js/api-utils.js' />"></script>
    </head>

    <body>
        <%@ include file="/common/admin/header.jsp" %>

            <div class="container-fluid">
                <div class="row">
                    <div class="col-md-12">
                        <div class="card">
                            <div class="card-header">
                                <h4 class="card-title">Sửa Sản Phẩm</h4>
                            </div>
                            <div class="card-body">
                                <div id="loading" style="display:block; text-align:center; padding:50px;">
                                    <i class="fas fa-spinner fa-spin fa-3x"></i>
                                    <p>Đang tải thông tin sản phẩm...</p>
                                </div>

                                <form id="editProductForm" style="display:none;" enctype="multipart/form-data"
                                    onsubmit="handleUpdateProduct(event)">
                                    <input type="hidden" id="productId" name="productId">

                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="form-group">
                                                <label>Tên sản phẩm <span class="text-danger">*</span></label>
                                                <input type="text" class="form-control" id="name" name="name" required>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="form-group">
                                                <label>Danh mục <span class="text-danger">*</span></label>
                                                <select class="form-control" id="category" name="category" required>
                                                    <option value="">-- Chọn danh mục --</option>
                                                </select>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="form-group">
                                                <label>Giá <span class="text-danger">*</span></label>
                                                <input type="number" class="form-control" id="price" name="price"
                                                    min="0" step="0.01" required>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="form-group">
                                                <label>Số lượng <span class="text-danger">*</span></label>
                                                <input type="number" class="form-control" id="quantity" name="quantity"
                                                    min="0" required>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="form-group">
                                        <label>Mô tả</label>
                                        <textarea class="form-control" id="description" name="description"
                                            rows="3"></textarea>
                                    </div>

                                    <div class="form-group">
                                        <label>Hình ảnh hiện tại</label>
                                        <div>
                                            <img id="currentImage" src="" alt="Current" style="max-width: 200px;"
                                                class="img-thumbnail">
                                        </div>
                                    </div>

                                    <div class="form-group">
                                        <label>Thay đổi hình ảnh (để trống nếu không đổi)</label>
                                        <input type="file" class="form-control" id="image" name="image" accept="image/*"
                                            onchange="previewImage(event)">
                                    </div>

                                    <div class="form-group">
                                        <img id="imagePreview" src="" alt="Preview"
                                            style="max-width: 200px; display: none;" class="img-thumbnail">
                                    </div>

                                    <div id="updateLoading" style="display:none; text-align:center; margin: 20px 0;">
                                        <i class="fas fa-spinner fa-spin fa-2x"></i>
                                        <p>Đang cập nhật sản phẩm...</p>
                                    </div>

                                    <div id="errorMessage" class="alert alert-danger" style="display:none;"></div>

                                    <div class="form-group text-right">
                                        <button type="submit" class="btn btn-primary" id="submitBtn">
                                            <i class="fa fa-save"></i> Cập nhật
                                        </button>
                                        <a href="product-list" class="btn btn-secondary">
                                            <i class="fa fa-times"></i> Hủy
                                        </a>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/admin/footer.jsp" %>

                <script>
                    let currentProduct = null;

                    document.addEventListener('DOMContentLoaded', function () {
                        const urlParams = new URLSearchParams(window.location.search);
                        const productId = urlParams.get('id');

                        if (productId) {
                            loadProduct(productId);
                            loadCategories();
                        } else {
                            showError('Không tìm thấy sản phẩm!');
                            setTimeout(() => window.location.href = 'product-list', 2000);
                        }
                    });

                    async function loadProduct(productId) {
                        try {
                            const response = await apiGet(`/products/${productId}`);

                            if (response.success) {
                                currentProduct = response.data;
                                populateForm(currentProduct);
                            } else {
                                showError('Không tìm thấy sản phẩm!');
                                setTimeout(() => window.location.href = 'product-list', 2000);
                            }
                        } catch (error) {
                            console.error('Error loading product:', error);
                            showError('Lỗi kết nối!');
                        } finally {
                            hideLoading('loading');
                            document.getElementById('editProductForm').style.display = 'block';
                        }
                    }

                    async function loadCategories() {
                        try {
                            const response = await apiGet('/categories');

                            if (response.success) {
                                const select = document.getElementById('category');
                                response.data.forEach(cat => {
                                    const option = document.createElement('option');
                                    option.value = cat.id;
                                    option.textContent = cat.name;
                                    select.appendChild(option);
                                });

                                // Set current category
                                if (currentProduct) {
                                    select.value = currentProduct.category.id;
                                }
                            }
                        } catch (error) {
                            console.error('Error loading categories:', error);
                        }
                    }

                    function populateForm(product) {
                        document.getElementById('productId').value = product.id;
                        document.getElementById('name').value = product.name;
                        document.getElementById('price').value = product.price;
                        document.getElementById('quantity').value = product.quantity;
                        document.getElementById('description').value = product.des || '';
                        document.getElementById('currentImage').src = `<c:url value='/templates/user/img/${product.image}' />`;
                    }

                    function previewImage(event) {
                        const file = event.target.files[0];
                        if (file) {
                            const reader = new FileReader();
                            reader.onload = function (e) {
                                const preview = document.getElementById('imagePreview');
                                preview.src = e.target.result;
                                preview.style.display = 'block';
                            };
                            reader.readAsDataURL(file);
                        }
                    }

                    async function handleUpdateProduct(event) {
                        event.preventDefault();

                        const productId = document.getElementById('productId').value;
                        const formData = new FormData();

                        formData.append('name', document.getElementById('name').value);
                        formData.append('category', document.getElementById('category').value);
                        formData.append('price', document.getElementById('price').value);
                        formData.append('quantity', document.getElementById('quantity').value);
                        formData.append('description', document.getElementById('description').value);

                        const imageFile = document.getElementById('image').files[0];
                        if (imageFile) {
                            formData.append('image', imageFile);
                        }

                        showLoading('updateLoading');
                        disableForm('editProductForm');
                        hideErrorMessage();

                        try {
                            const response = await apiPutFormData(`/products/${productId}`, formData);

                            if (response.success) {
                                showSuccess('Cập nhật sản phẩm thành công!');
                                setTimeout(() => {
                                    window.location.href = 'product-list';
                                }, 1500);
                            } else {
                                showErrorMessage(response.error || 'Không thể cập nhật!');
                                enableForm('editProductForm');
                            }
                        } catch (error) {
                            console.error('Error updating product:', error);
                            showErrorMessage('Lỗi kết nối!');
                            enableForm('editProductForm');
                        } finally {
                            hideLoading('updateLoading');
                        }
                    }

                    function showErrorMessage(message) {
                        const errorDiv = document.getElementById('errorMessage');
                        errorDiv.textContent = message;
                        errorDiv.style.display = 'block';
                    }

                    function hideErrorMessage() {
                        document.getElementById('errorMessage').style.display = 'none';
                    }
                </script>
    </body>

    </html>