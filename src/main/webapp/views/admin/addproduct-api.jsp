<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/admin/headlink.jsp" %>
                <meta charset="utf-8">
                <title>Add Product - Admin</title>
                <script src="<c:url value='/js/api-utils.js' />"></script>
    </head>

    <body>
        <%@ include file="/common/admin/header.jsp" %>

            <div class="container-fluid">
                <div class="row">
                    <div class="col-md-12">
                        <div class="card">
                            <div class="card-header">
                                <h4 class="card-title">Thêm Sản Phẩm Mới</h4>
                            </div>
                            <div class="card-body">
                                <form id="addProductForm" enctype="multipart/form-data"
                                    onsubmit="handleAddProduct(event)">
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
                                        <label>Hình ảnh <span class="text-danger">*</span></label>
                                        <input type="file" class="form-control" id="image" name="image" accept="image/*"
                                            required onchange="previewImage(event)">
                                    </div>

                                    <div class="form-group">
                                        <img id="imagePreview" src="" alt="Preview"
                                            style="max-width: 200px; display: none;" class="img-thumbnail">
                                    </div>

                                    <div id="loading" style="display:none; text-align:center; margin: 20px 0;">
                                        <i class="fas fa-spinner fa-spin fa-2x"></i>
                                        <p>Đang thêm sản phẩm...</p>
                                    </div>

                                    <div id="errorMessage" class="alert alert-danger" style="display:none;"></div>

                                    <div class="form-group text-right">
                                        <button type="submit" class="btn btn-primary" id="submitBtn">
                                            <i class="fa fa-save"></i> Thêm sản phẩm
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
                    document.addEventListener('DOMContentLoaded', loadCategories);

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
                            }
                        } catch (error) {
                            console.error('Error loading categories:', error);
                        }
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

                    async function handleAddProduct(event) {
                        event.preventDefault();

                        // Validate
                        const name = document.getElementById('name').value.trim();
                        const category = document.getElementById('category').value;
                        const price = document.getElementById('price').value;
                        const quantity = document.getElementById('quantity').value;
                        const image = document.getElementById('image').files[0];

                        if (!name || !category || !price || !quantity || !image) {
                            showErrorMessage('Vui lòng điền đầy đủ thông tin!');
                            return;
                        }

                        if (parseFloat(price) <= 0) {
                            showErrorMessage('Giá phải lớn hơn 0!');
                            return;
                        }

                        if (parseInt(quantity) < 0) {
                            showErrorMessage('Số lượng không hợp lệ!');
                            return;
                        }

                        // Create FormData
                        const formData = new FormData();
                        formData.append('name', name);
                        formData.append('category', category);
                        formData.append('price', price);
                        formData.append('quantity', quantity);
                        formData.append('description', document.getElementById('description').value);
                        formData.append('image', image);

                        // Show loading
                        showLoading('loading');
                        disableForm('addProductForm');
                        hideErrorMessage();

                        try {
                            const response = await apiPostFormData('/products', formData);

                            if (response.success) {
                                showSuccess('Thêm sản phẩm thành công!');
                                setTimeout(() => {
                                    window.location.href = 'product-list';
                                }, 1500);
                            } else {
                                showErrorMessage(response.error || 'Không thể thêm sản phẩm!');
                                enableForm('addProductForm');
                            }
                        } catch (error) {
                            console.error('Error adding product:', error);
                            showErrorMessage('Lỗi kết nối đến server!');
                            enableForm('addProductForm');
                        } finally {
                            hideLoading('loading');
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