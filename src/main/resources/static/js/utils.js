/**
 * utils.js — 工具函数：导航栏渲染、Toast、Modal、日期格式化、分页
 * 使用 IIFE 模式
 */
var Utils = (function() {
    'use strict';

    /** Show toast notification */
    function showToast(message, type) {
        type = type || 'success';
        var container = document.querySelector('.toast-container');
        if (!container) {
            container = document.createElement('div');
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        var toast = document.createElement('div');
        toast.className = 'toast toast-' + type;
        toast.textContent = message;
        container.appendChild(toast);
        setTimeout(function() {
            if (toast.parentNode) toast.parentNode.removeChild(toast);
        }, 3000);
    }

    /** Format date as YYYY-MM-DD */
    function formatDate(dateStr) {
        if (!dateStr) return '';
        var d = new Date(dateStr);
        var year = d.getFullYear();
        var month = String(d.getMonth() + 1).padStart(2, '0');
        var day = String(d.getDate()).padStart(2, '0');
        return year + '-' + month + '-' + day;
    }

    /** Format datetime */
    function formatDateTime(dateStr) {
        if (!dateStr) return '';
        var d = new Date(dateStr);
        var date = formatDate(dateStr);
        var hours = String(d.getHours()).padStart(2, '0');
        var minutes = String(d.getMinutes()).padStart(2, '0');
        return date + ' ' + hours + ':' + minutes;
    }

    /** Get today as YYYY-MM-DD */
    function todayStr() {
        return formatDate(new Date().toISOString());
    }

    /** Render navigation bar */
    function renderNavbar() {
        var navbars = document.querySelectorAll('[data-navbar]');
        if (navbars.length === 0) return;

        var user = Api.getUser();
        var isAdmin = Api.isAdmin();

        var html = '';
        html += '<div class="navbar">';
        html += '  <a href="/index.html" class="navbar-brand">📚 自习室预约系统</a>';
        html += '  <ul class="navbar-nav">';
        html += '    <li><a href="/index.html">🏠 自习室</a></li>';
        if (user) {
            html += '    <li><a href="/pages/my-bookings.html">📋 我的预约</a></li>';
        }
        if (isAdmin) {
            html += '    <li class="dropdown">';
            html += '      <a href="#">⚙️ 管理 ▼</a>';
            html += '      <div class="dropdown-menu">';
            html += '        <a href="/pages/admin/dashboard.html">📊 仪表盘</a>';
            html += '        <a href="/pages/admin/rooms.html">🏢 自习室管理</a>';
            html += '        <a href="/pages/admin/bookings.html">📑 预约管理</a>';
            html += '      </div>';
            html += '    </li>';
        }
        html += '  </ul>';
        html += '  <div class="navbar-user">';
        if (user) {
            html += '    <span class="user-name">👤 ' + Utils.escapeHtml(user.realName || user.username) + '</span>';
            html += '    <button class="btn btn-outline btn-sm" onclick="Api.logout()">退出</button>';
        } else {
            html += '    <a href="/login.html" class="btn btn-primary btn-sm">登录</a>';
        }
        html += '  </div>';
        html += '</div>';

        navbars.forEach(function(el) { el.innerHTML = html; });
    }

    /** Show modal */
    function showModal(title, content, onConfirm, confirmText) {
        // Remove existing modal
        var existing = document.querySelector('.modal-backdrop');
        if (existing) existing.remove();

        confirmText = confirmText || '确认';

        var backdrop = document.createElement('div');
        backdrop.className = 'modal-backdrop';
        backdrop.innerHTML =
            '<div class="modal">' +
            '  <h3>' + Utils.escapeHtml(title) + '</h3>' +
            '  <div class="modal-body">' + content + '</div>' +
            '  <div class="modal-footer">' +
            '    <button class="btn btn-outline btn-cancel">取消</button>' +
            '    <button class="btn btn-primary btn-confirm">' + confirmText + '</button>' +
            '  </div>' +
            '</div>';

        document.body.appendChild(backdrop);

        // Events
        backdrop.querySelector('.btn-cancel').onclick = function() { backdrop.remove(); };
        backdrop.querySelector('.btn-confirm').onclick = function() {
            backdrop.remove();
            if (onConfirm) onConfirm();
        };
        backdrop.onclick = function(e) {
            if (e.target === backdrop) backdrop.remove();
        };
    }

    /** Show confirm dialog (returns Promise) */
    function confirm(title, message) {
        return new Promise(function(resolve) {
            Utils.showModal(title, '<p>' + message + '</p>', function() {
                resolve(true);
            });
        });
    }

    /** Escape HTML to prevent XSS */
    function escapeHtml(str) {
        if (!str) return '';
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(str));
        return div.innerHTML;
    }

    /** Get query parameter from URL */
    function getQueryParam(name) {
        var params = new URLSearchParams(window.location.search);
        return params.get(name);
    }

    /** Render pagination */
    function renderPagination(container, currentPage, totalPages, onPageChange) {
        if (totalPages <= 1) {
            container.innerHTML = '';
            return;
        }
        var html = '<div class="pagination">';
        html += '<button ' + (currentPage <= 1 ? 'disabled' : '') + ' onclick="arguments[0].stopPropagation();(' + onPageChange.toString() + ')(' + (currentPage - 1) + ')">上一页</button>';

        for (var i = 1; i <= totalPages; i++) {
            if (i === currentPage) {
                html += '<button class="active">' + i + '</button>';
            } else if (Math.abs(i - currentPage) <= 2 || i === 1 || i === totalPages) {
                html += '<button onclick="arguments[0].stopPropagation();(' + onPageChange.toString() + ')(' + i + ')">' + i + '</button>';
            } else if (Math.abs(i - currentPage) === 3) {
                html += '<span style="padding:0 4px">...</span>';
            }
        }

        html += '<button ' + (currentPage >= totalPages ? 'disabled' : '') + ' onclick="arguments[0].stopPropagation();(' + onPageChange.toString() + ')(' + (currentPage + 1) + ')">下一页</button>';
        html += '</div>';
        container.innerHTML = html;
    }

    /** Get status badge HTML */
    function statusBadge(status) {
        var map = {
            'CONFIRMED':  '<span class="badge badge-blue">已确认</span>',
            'CHECKED_IN': '<span class="badge badge-green">已签到</span>',
            'COMPLETED':  '<span class="badge badge-gray">已完成</span>',
            'CANCELLED':  '<span class="badge badge-red">已取消</span>'
        };
        return map[status] || '<span class="badge">' + status + '</span>';
    }

    // Expose public API
    return {
        showToast: showToast,
        formatDate: formatDate,
        formatDateTime: formatDateTime,
        todayStr: todayStr,
        renderNavbar: renderNavbar,
        showModal: showModal,
        confirm: confirm,
        escapeHtml: escapeHtml,
        getQueryParam: getQueryParam,
        renderPagination: renderPagination,
        statusBadge: statusBadge
    };
})();

// Auto-render navbar when DOM is ready
document.addEventListener('DOMContentLoaded', function() {
    Utils.renderNavbar();
});
