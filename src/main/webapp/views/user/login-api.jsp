<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/headlink.jsp" %>
                <%@ include file="/common/loginregisterlink.jsp" %>
                    <meta charset="UTF-8">
                    <title>Login - Fruitables</title>
                    <meta content="width=device-width, initial-scale=1.0" name="viewport">
                    <meta content="" name="keywords">
                    <meta content="" name="description">

                    <!-- API Utilities -->
                    <script src="<c:url value='/js/api-utils.js' />"></script>
    </head>

    <body>
        <%@ include file="/common/header.jsp" %>

            <div class="container-fluid py-12 mb-12 hero-header">
                <div class="container py-12">
                    <div class="row g-12 align-items-center">
                        <div class="main">
                            <!-- Sign in form -->
                            <section class="signup">
                                <div class="container">
                                    <div class="signup-content d-flex">
                                        <div class="signup-image">
                                            <figure><img
                                                    src="<c:url value='templates/login_register/images/singin-image.png' />"
                                                    alt="sing in image"></figure>
                                            <a href="<c:url value='register'/>" class="signup-image-link">CHƯA CÓ TÀI
                                                KHOẢN ?</a>
                                        </div>
                                        <div class="signup-form">
                                            <h2 class="form-title">ĐĂNG NHẬP</h2>

                                            <form id="loginForm" class="register-form" onsubmit="handleLogin(event)">
                                                <div class="form-group">
                                                    <label for="username"><i
                                                            class="zmdi material-icons-name zmdi-account"></i></label>
                                                    <input type="text" name="username" id="username"
                                                        placeholder="Tài Khoản Của Bạn" required />
                                                </div>
                                                <div class="form-group">
                                                    <label for="password"><i class="zmdi zmdi-lock"></i></label>
                                                    <input type="password" name="password" id="password"
                                                        placeholder="Nhập Mật Khẩu" required />
                                                </div>
                                                <div class="form-group form-button">
                                                    <button type="submit" id="loginBtn" class="form-submit">Đăng
                                                        Nhập</button>
                                                </div>

                                                <!-- Loading indicator -->
                                                <div id="loading"
                                                    style="display: none; text-align: center; margin-top: 10px;">
                                                    <i class="fas fa-spinner fa-spin"></i> Đang đăng nhập...
                                                </div>

                                                <!-- Error message -->
                                                <div id="errorMessage" class="alert alert-danger"
                                                    style="display: none; margin-top: 10px;"></div>
                                            </form>
                                        </div>
                                    </div>
                                </div>
                            </section>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/footer.jsp" %>
                <script src="<c:url value='templates/login_register/vendor/jquery/jquery.min.js' />"></script>
                <%@ include file="/common/lastBodyScript.jsp" %>

                    <script>
                        /**
                         * Handle login form submission with REST API
                         */
                        async function handleLogin(event) {
                            event.preventDefault(); // Prevent default form submission

                            // Get form data
                            const username = document.getElementById('username').value.trim();
                            const password = document.getElementById('password').value.trim();

                            // Validate
                            if (!username || !password) {
                                showErrorMessage('Vui lòng nhập đầy đủ thông tin!');
                                return;
                            }

                            // Show loading state
                            showLoading('loading');
                            disableForm('loginForm');
                            hideErrorMessage();

                            try {
                                // Call login API
                                const response = await apiPost('/auth/login', {
                                    username: username,
                                    password: password
                                });

                                // Hide loading
                                hideLoading('loading');

                                // Check response
                                if (response.success) {
                                    // Login successful
                                    console.log('Login successful:', response);

                                    // Save user info to localStorage (optional)
                                    saveToStorage('currentUser', response.user);

                                    // Show success message
                                    showSuccess('Đăng nhập thành công!');

                                    // Redirect based on role
                                    setTimeout(() => {
                                        if (response.user.role === 'ADMIN') {
                                            redirectTo('/VegetableStoreManager/admin/statistics');
                                        } else {
                                            redirectTo('/VegetableStoreManager/');
                                        }
                                    }, 500);
                                } else {
                                    // Login failed
                                    showErrorMessage(response.error || 'Tên đăng nhập hoặc mật khẩu không đúng!');
                                    enableForm('loginForm');
                                }
                            } catch (error) {
                                // Network or server error
                                hideLoading('loading');
                                showErrorMessage('Lỗi kết nối đến server! Vui lòng thử lại.');
                                enableForm('loginForm');
                                console.error('Login error:', error);
                            }
                        }

                        /**
                         * Show error message in the form
                         */
                        function showErrorMessage(message) {
                            const errorDiv = document.getElementById('errorMessage');
                            if (errorDiv) {
                                errorDiv.innerHTML = '<i class="fas fa-exclamation-circle me-2"></i>' + message;
                                errorDiv.style.display = 'block';
                            }
                        }

                        /**
                         * Hide error message
                         */
                        function hideErrorMessage() {
                            const errorDiv = document.getElementById('errorMessage');
                            if (errorDiv) {
                                errorDiv.style.display = 'none';
                            }
                        }

                        // Clear error message when user starts typing
                        document.addEventListener('DOMContentLoaded', function () {
                            const inputs = document.querySelectorAll('#loginForm input');
                            inputs.forEach(input => {
                                input.addEventListener('input', hideErrorMessage);
                            });

                            // Focus on username field
                            document.getElementById('username').focus();
                        });
                    </script>
    </body>

    </html>