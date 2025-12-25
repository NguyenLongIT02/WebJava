<!-- Google Font: Roboto -->
<link href="https://fonts.googleapis.com/css2?family=Roboto:wght@300;400;500;700&display=swap" rel="stylesheet">

<!-- https://fontawesome.com/ -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/templates/admin/css/fontawesome.min.css">

<!-- https://getbootstrap.com/ -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/templates/admin/css/bootstrap.min.css">

<!-- Template Stylesheet -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/templates/admin/css/templatemo-style.css">

<!-- --- GLOBAL ADMIN STYLES (ANTIGRAVITY) --- -->
<style>
    /* 1. THỐNG NHẤT FONT CHỮ */
    body,
    h1,
    h2,
    h3,
    h4,
    h5,
    h6,
    p,
    span,
    div,
    a,
    button,
    input,
    select,
    textarea,
    th,
    td {
        font-family: 'Segoe UI', 'Roboto', 'Helvetica Neue', Arial, sans-serif !important;
    }

    /* 2. CHỐNG GIẬT TRANG (LUÔN HIỆN THANH CUỘN) */
    html {
        overflow-y: scroll !important;
    }

    /* 3. STYLE BẢNG CHUNG (ÁP DỤNG MỌI TRANG) */
    .table th,
    .table td {
        vertical-align: middle !important;
    }

    /* Utility Class: Căn giữa */
    .text-center {
        text-align: center !important;
    }

    /* Utility Class: Căn phải */
    .text-right {
        text-align: right !important;
    }

    /* Button Action đẹp */
    .btn-action {
        width: 32px;
        height: 32px;
    }



    /* Hiệu ứng mượt cho các thẻ div chính */
    .tm-block,
    .product-card,
    .stats-card,
    .tm-bg-primary-dark {
        transition: all 0.3s ease-in-out;
    }

    /* Hover hiệu ứng nhẹ */
    .table-hover tbody tr:hover {
        background-color: #f8f9fa;
        transition: background-color 0.2s;
    }
</style>