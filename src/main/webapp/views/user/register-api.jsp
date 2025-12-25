<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <!DOCTYPE html>
    <html>

    <head>
        <%@ include file="/common/taglib.jsp" %>
            <%@ include file="/common/headlink.jsp" %>
                <%@ include file="/common/loginregisterlink.jsp" %>
                    <meta charset="UTF-8">
                    <title>Register - Fruitables</title>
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
                            <!-- Sign up form -->
                            <section class="signup">
                                <div class="container">
                                    <div class="signup-content d-flex">
                                        <div class="signup-form">
                                            <h2 class="form-title">ĐĂNG KÝ TÀI KHOẢN</h2>

                                            <form id="registerForm" class="register-form"
                                                onsubmit="handleRegister(event)">
                                                <div class="form-group">
                                                    <label for="username"><i
                                                            class="zmdi zmdi-account material-icons-name"></i></label>
                                                    <input type="text" name="username" id="username"
                                                        placeholder="Tên Tài Khoản" required />
                                                </div>
                                                <div class="form-group">
                                                    <label for="email"><i class="zmdi zmdi-email"></i></label>
                                                    <input type="email" name="email" id="email"
                                                        placeholder="Email Của Bạn" required />
                                                </div>
                                                <div class="form-group">
                                                    <label for="password"><i class="zmdi zmdi-lock"></i></label>
                                                    <input type="password" name="password" id="password"
                                                        placeholder="Nhập Mật Khẩu" required />
                                                </div>
                                                <div class="form-group">
                                                    <label for="re_pass"><i class="zmdi zmdi-lock-outline"></i></label>
                                                    <input type="password" name="re_pass" id="re_pass"
                                                        placeholder="Xác Nhận Mật Khẩu" required />
                                                </div>
                                                <div class="form-group form-button">
                                                    <button type="submit" id="registerBtn" class="form-submit">Đăng
                                                        Ký</button>
                                                </div>

                                                <!-- Loading indicator -->
                                                <div id="loading"
                                                    style="display: none; text-align: center; margin-top: 10px;">
                                                    <i class="fas fa-spinner fa-spin"></i> Đang đăng ký...
                                                </div>

                                                <!-- Error message -->
                                                <div id="errorMessage" class="alert alert-danger"
                                                    style="display: none; margin-top: 10px;"></div>

                                                <!-- Success message -->
                                                <div id="successMessage" class="alert alert-success"
                                                    style="display: none; margin-top: 10px;"></div>
                                            </form>
                                        </div>
                                        <div class="signup-image">
                                            <figure><img
                                                    src="<c:url value='templates/login_register/images/signup-image.png' />"
                                                    alt="sign up image"></figure>
                                            <a href="<c:url value='login'/>" class="signup-image-link">TÔI ĐÃ CÓ TÀI
                                                KHOẢN ?</a>
                                        </div>
                                    </div>
                                </div>
                            </section>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/common/footer.jsp" %>
                <%@ include file="/common/lastBodyScript.jsp" %>
                    <jsp:include page="/common/chatbot.jsp" />
                    <script src="<c:url value='templates/login_register/vendor/jquery/jquery.min.js' />"></script>

                    <script>
                        /**
                         * Handle register form submission with REST API
                         */
                        async function handleRegister(event) {
                            event.preventDefault();

                            // Get form data
                            const username = document.getElementById('username').value.trim();
                            const email = document.getElementById('email').value.trim();
                            const password = document.getElementById('password').value;
                            const rePassword = document.getElementById('re_pass').value;

                            // Validate
                            if (!validateForm(username, email, password, rePassword)) {
                                return;
                            }

                            // Show loading
                            showLoading('loading');
                            disableForm('registerForm');
                            hideMessages();

                            try {
                                // Call register API
                                const response = await apiPost('/auth/register', {
                                    username: username,
                                    email: email,
                                    password: password
                                });

                                // Hide loading
                                hideLoading('loading');

                                // Check response
                                if (response.success) {
                                    // Registration successful
                                    console.log('Registration successful:', response);
                                    showSuccessMessage('Đăng ký thành công! Đang chuyển đến trang đăng nhập...');

                                    // Clear form
                                    clearForm('registerForm');

                                    // Redirect to login after 2 seconds
                                    setTimeout(() => {
                                        redirectTo('/VegetableStoreManager/login');
                                    }, 2000);
                                } else {
                                    // Registration failed
                                    showErrorMessage(response.error || 'Đăng ký thất bại!');
                                    enableForm('registerForm');
                                }
                            } catch (error) {
                                // Network error
                                hideLoading('loading');
                                showErrorMessage('Lỗi kết nối đến server! Vui lòng thử lại.');
                                enableForm('registerForm');
                                console.error('Register error:', error);
                            }
                        }

                        /**
                         * Validate registration form
                         */
                        function validateForm(username, email, password, rePassword) {
                            // 1. Check username
                            if (!username || username.length < 3) {
                                showErrorMessage('Tên tài khoản phải có ít nhất 3 ký tự!');
                                document.getElementById('username').focus();
                                return false;
                            }

                            // 2. Check email
                            if (!email) {
                                showErrorMessage('Email không được để trống!');
                                document.getElementById('email').focus();
                                return false;
                            }

                            if (!isValidEmail(email)) {
                                showErrorMessage('Email không đúng định dạng! (ví dụ: example@gmail.com)');
                                document.getElementById('email').focus();
                                return false;
                            }

                            // 3. Check password
                            if (!password || password.length < 6) {
                                showErrorMessage('Mật khẩu phải có ít nhất 6 ký tự!');
                                document.getElementById('password').focus();
                                return false;
                            }

                            // 4. Check password confirmation
                            if (!rePassword) {
                                showErrorMessage('Vui lòng xác nhận mật khẩu!');
                                document.getElementById('re_pass').focus();
                                return false;
                            }

                            if (password !== rePassword) {
                                showErrorMessage('Mật khẩu xác nhận không khớp!');
                                document.getElementById('re_pass').focus();
                                return false;
                            }

                            return true;
                        }

                        /**
                         * Show error message
                         */
                        function showErrorMessage(message) {
                            const errorDiv = document.getElementById('errorMessage');
                            if (errorDiv) {
                                errorDiv.innerHTML = '<i class="fas fa-exclamation-circle me-2"></i>' + message;
                                errorDiv.style.display = 'block';
                            }
                        }

                        /**
                         * Show success message
                         */
                        function showSuccessMessage(message) {
                            const successDiv = document.getElementById('successMessage');
                            if (successDiv) {
                                successDiv.innerHTML = '<i class="fas fa-check-circle me-2"></i>' + message;
                                successDiv.style.display = 'block';
                            }
                        }

                        /**
                         * Hide all messages
                         */
                        function hideMessages() {
                            document.getElementById('errorMessage').style.display = 'none';
                            document.getElementById('successMessage').style.display = 'none';
                        }

                        // Real-time validation
                        document.addEventListener('DOMContentLoaded', function () {
                            // Clear messages when typing
                            const inputs = document.querySelectorAll('#registerForm input');
                            inputs.forEach(input => {
                                input.addEventListener('input', hideMessages);
                            });

                            // Email validation on blur
                            document.getElementById('email').addEventListener('blur', function () {
                                const email = this.value.trim();
                                if (email && !isValidEmail(email)) {
                                    this.style.borderColor = 'red';
                                } else {
                                    this.style.borderColor = '';
                                }
                            });

                            // Password matching validation
                            document.getElementById('re_pass').addEventListener('input', function () {
                                const password = document.getElementById('password').value;
                                const rePassword = this.value;
                                if (rePassword && password !== rePassword) {
                                    this.style.borderColor = 'red';
                                } else {
                                    this.style.borderColor = '';
                                }
                            });

                            // Focus on username
                            document.getElementById('username').focus();
                        });
                    </script>
    </body>

    </html>