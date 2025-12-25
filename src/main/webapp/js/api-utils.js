/**
 * REST API Utilities for Fruitables
 * Compatible with ES5 - No warnings in Eclipse
 */

// Base API URL
var API_BASE = '/VegetableStoreManager/api';

/**
 * Generic API call function
 */
function apiCall(endpoint, options) {
    options = options || {};
    var url = API_BASE + endpoint;

    var defaultHeaders = {
        'Content-Type': 'application/json'
    };

    if (options.headers) {
        for (var key in options.headers) {
            defaultHeaders[key] = options.headers[key];
        }
    }

    var fetchOptions = {
        method: options.method || 'GET',
        headers: defaultHeaders
    };

    if (options.body) {
        fetchOptions.body = options.body;
    }

    return fetch(url, fetchOptions)
        .then(function (response) {
            return response.json();
        })
        .catch(function (error) {
            console.error('API Error:', error);
            throw error;
        });
}

/**
 * GET request
 */
function apiGet(endpoint) {
    return apiCall(endpoint, { method: 'GET' });
}

/**
 * POST request
 */
function apiPost(endpoint, data) {
    return apiCall(endpoint, {
        method: 'POST',
        body: JSON.stringify(data)
    });
}

/**
 * PUT request
 */
function apiPut(endpoint, data) {
    return apiCall(endpoint, {
        method: 'PUT',
        body: JSON.stringify(data)
    });
}

/**
 * DELETE request
 */
function apiDelete(endpoint) {
    return apiCall(endpoint, { method: 'DELETE' });
}

/**
 * POST with FormData (for file uploads)
 */
function apiPostFormData(endpoint, formData) {
    var url = API_BASE + endpoint;

    return fetch(url, {
        method: 'POST',
        body: formData
    })
        .then(function (response) {
            return response.json();
        })
        .catch(function (error) {
            console.error('API Error:', error);
            throw error;
        });
}

/**
 * PUT with FormData (for file uploads)
 */
function apiPutFormData(endpoint, formData) {
    var url = API_BASE + endpoint;

    return fetch(url, {
        method: 'PUT',
        body: formData
    })
        .then(function (response) {
            return response.json();
        })
        .catch(function (error) {
            console.error('API Error:', error);
            throw error;
        });
}

// ==================== UI HELPERS ====================

/**
 * Show loading indicator
 */
function showLoading(elementId) {
    elementId = elementId || 'loading';
    var loadingEl = document.getElementById(elementId);
    if (loadingEl) {
        loadingEl.style.display = 'block';
    }
}

/**
 * Hide loading indicator
 */
function hideLoading(elementId) {
    elementId = elementId || 'loading';
    var loadingEl = document.getElementById(elementId);
    if (loadingEl) {
        loadingEl.style.display = 'none';
    }
}

/**
 * Show success message
 */
function showSuccess(message) {
    alert('✅ ' + message);
}

/**
 * Show error message
 */
function showError(message) {
    alert('❌ ' + message);
}

/**
 * Show info message
 */
function showInfo(message) {
    alert('ℹ️ ' + message);
}

/**
 * Redirect to page
 */
function redirectTo(url) {
    window.location.href = url;
}

/**
 * Reload current page
 */
function reloadPage() {
    window.location.reload();
}

// ==================== VALIDATION HELPERS ====================

/**
 * Validate email format
 */
function isValidEmail(email) {
    var emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

/**
 * Validate required field
 */
function isRequired(value) {
    return value !== null && value !== undefined && value.trim() !== '';
}

/**
 * Validate minimum length
 */
function minLength(value, min) {
    return value && value.length >= min;
}

/**
 * Validate maximum length
 */
function maxLength(value, max) {
    return value && value.length <= max;
}

// ==================== FORM HELPERS ====================

/**
 * Get form data as object
 */
function getFormData(formId) {
    var form = document.getElementById(formId);
    var formData = new FormData(form);
    var data = {};

    var entries = formData.entries();
    var entry = entries.next();
    while (!entry.done) {
        data[entry.value[0]] = entry.value[1];
        entry = entries.next();
    }

    return data;
}

/**
 * Clear form
 */
function clearForm(formId) {
    var form = document.getElementById(formId);
    if (form) {
        form.reset();
    }
}

/**
 * Disable form
 */
function disableForm(formId) {
    var form = document.getElementById(formId);
    if (form) {
        var inputs = form.querySelectorAll('input, button, select, textarea');
        for (var i = 0; i < inputs.length; i++) {
            inputs[i].disabled = true;
        }
    }
}

/**
 * Enable form
 */
function enableForm(formId) {
    var form = document.getElementById(formId);
    if (form) {
        var inputs = form.querySelectorAll('input, button, select, textarea');
        for (var i = 0; i < inputs.length; i++) {
            inputs[i].disabled = false;
        }
    }
}

// ==================== LOCAL STORAGE HELPERS ====================

/**
 * Save to local storage
 */
function saveToStorage(key, value) {
    localStorage.setItem(key, JSON.stringify(value));
}

/**
 * Get from local storage
 */
function getFromStorage(key) {
    var value = localStorage.getItem(key);
    return value ? JSON.parse(value) : null;
}

/**
 * Remove from local storage
 */
function removeFromStorage(key) {
    localStorage.removeItem(key);
}

/**
 * Clear all local storage
 */
function clearStorage() {
    localStorage.clear();
}

// ==================== CART HELPERS ====================

/**
 * Update cart badge
 */
function updateCartBadge(count) {
    var badge = document.getElementById('cart-badge');
    if (badge) {
        badge.textContent = count;
        badge.style.display = count > 0 ? 'inline-block' : 'none';
    }
}

/**
 * Format currency
 */
function formatCurrency(amount) {
    return '$' + parseFloat(amount).toFixed(2);
}

/**
 * Format number
 */
function formatNumber(num) {
    return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}
