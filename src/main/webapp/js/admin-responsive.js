// ============================================
// ADMIN RESPONSIVE JAVASCRIPT
// Xử lý sidebar toggle trên mobile
// ============================================

document.addEventListener('DOMContentLoaded', function () {
    // Create mobile menu toggle button
    createMobileMenuToggle();

    // Handle sidebar toggle
    handleSidebarToggle();

    // Handle window resize
    handleWindowResize();
});

// Create mobile menu toggle button
function createMobileMenuToggle() {
    // Check if button already exists
    if (document.querySelector('.mobile-menu-toggle')) {
        return;
    }

    // Create button
    const toggleBtn = document.createElement('button');
    toggleBtn.className = 'mobile-menu-toggle';
    toggleBtn.innerHTML = '<i class="fas fa-bars"></i>';
    toggleBtn.setAttribute('aria-label', 'Toggle Menu');

    // Create overlay
    const overlay = document.createElement('div');
    overlay.className = 'sidebar-overlay';

    // Add to body
    document.body.appendChild(toggleBtn);
    document.body.appendChild(overlay);

    // Add event listeners
    toggleBtn.addEventListener('click', toggleSidebar);
    overlay.addEventListener('click', closeSidebar);
}

// Handle sidebar toggle
function handleSidebarToggle() {
    const sidebar = document.querySelector('.sidebar');
    if (!sidebar) return;

    // Add close button to sidebar on mobile
    if (window.innerWidth < 768) {
        addSidebarCloseButton();
    }
}

// Add close button to sidebar
function addSidebarCloseButton() {
    const sidebar = document.querySelector('.sidebar');
    if (!sidebar || sidebar.querySelector('.sidebar-close')) return;

    const closeBtn = document.createElement('button');
    closeBtn.className = 'sidebar-close';
    closeBtn.innerHTML = '<i class="fas fa-times"></i>';
    closeBtn.style.cssText = `
        position: absolute;
        top: 10px;
        right: 10px;
        background: transparent;
        border: none;
        color: white;
        font-size: 1.5rem;
        cursor: pointer;
        padding: 5px;
        display: none;
    `;

    sidebar.insertBefore(closeBtn, sidebar.firstChild);
    closeBtn.addEventListener('click', closeSidebar);

    // Show close button on mobile
    if (window.innerWidth < 768) {
        closeBtn.style.display = 'block';
    }
}

// Toggle sidebar
function toggleSidebar() {
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.querySelector('.sidebar-overlay');

    if (sidebar && overlay) {
        sidebar.classList.toggle('active');
        overlay.classList.toggle('active');
        document.body.style.overflow = sidebar.classList.contains('active') ? 'hidden' : '';
    }
}

// Close sidebar
function closeSidebar() {
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.querySelector('.sidebar-overlay');

    if (sidebar && overlay) {
        sidebar.classList.remove('active');
        overlay.classList.remove('active');
        document.body.style.overflow = '';
    }
}

// Handle window resize
function handleWindowResize() {
    let resizeTimer;
    window.addEventListener('resize', function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () {
            const sidebar = document.querySelector('.sidebar');
            const closeBtn = document.querySelector('.sidebar-close');

            if (window.innerWidth >= 768) {
                // Desktop: Close sidebar if open
                closeSidebar();
                if (closeBtn) closeBtn.style.display = 'none';
            } else {
                // Mobile: Show close button
                if (closeBtn) closeBtn.style.display = 'block';
            }
        }, 250);
    });
}

// Make tables responsive
function makeTablesResponsive() {
    const tables = document.querySelectorAll('table:not(.table-responsive table)');

    tables.forEach(table => {
        if (!table.parentElement.classList.contains('table-responsive')) {
            const wrapper = document.createElement('div');
            wrapper.className = 'table-responsive';
            table.parentNode.insertBefore(wrapper, table);
            wrapper.appendChild(table);
        }
    });
}

// Call on load
makeTablesResponsive();
