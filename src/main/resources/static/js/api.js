/**
 * api.js — HTTP 客户端 + JWT 管理 + 认证守卫
 * 使用 IIFE 模式避免全局命名空间污染
 */
var Api = (function() {
    'use strict';

    var BASE_URL = '';

    /** Get stored token */
    function getToken() {
        return localStorage.getItem('jwt_token');
    }

    /** Get stored user info */
    function getUser() {
        var user = localStorage.getItem('user_info');
        return user ? JSON.parse(user) : null;
    }

    /** Check if logged in */
    function isLoggedIn() {
        return !!getToken();
    }

    /** Check if admin */
    function isAdmin() {
        var user = getUser();
        return user && user.role === 'ADMIN';
    }

    /** Save auth data */
    function saveAuth(token, userInfo) {
        localStorage.setItem('jwt_token', token);
        localStorage.setItem('user_info', JSON.stringify(userInfo));
    }

    /** Clear auth (logout) */
    function logout() {
        localStorage.removeItem('jwt_token');
        localStorage.removeItem('user_info');
        window.location.href = '/login.html';
    }

    /** Require authentication — redirect if not logged in */
    function requireAuth() {
        if (!isLoggedIn()) {
            window.location.href = '/login.html?redirect=' + encodeURIComponent(window.location.pathname + window.location.search);
        }
    }

    /** Require admin role — redirect if not admin */
    function requireAdmin() {
        requireAuth();
        if (!isAdmin()) {
            Utils.showToast('Access denied: Admin only', 'error');
            setTimeout(function() { window.location.href = '/index.html'; }, 1000);
        }
    }

    /** Core HTTP request */
    function request(method, url, data) {
        var headers = { 'Content-Type': 'application/json' };

        var token = getToken();
        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }

        var config = {
            method: method,
            headers: headers
        };

        if (data && (method === 'POST' || method === 'PUT')) {
            config.body = JSON.stringify(data);
        }

        return fetch(BASE_URL + url, config)
            .then(function(response) {
                // If 401, token expired or invalid
                if (response.status === 401) {
                    logout();
                    return Promise.reject(new Error('Authentication expired'));
                }
                return response.json().then(function(body) {
                    if (body.code && body.code !== 200) {
                        throw new Error(body.message || 'Request failed');
                    }
                    return body;
                });
            });
    }

    /** HTTP GET */
    function get(url) {
        return request('GET', url);
    }

    /** HTTP POST */
    function post(url, data) {
        return request('POST', url, data);
    }

    /** HTTP PUT */
    function put(url, data) {
        return request('PUT', url, data);
    }

    /** HTTP DELETE */
    function del(url) {
        return request('DELETE', url);
    }

    // Expose public API
    return {
        getToken: getToken,
        getUser: getUser,
        isLoggedIn: isLoggedIn,
        isAdmin: isAdmin,
        saveAuth: saveAuth,
        logout: logout,
        requireAuth: requireAuth,
        requireAdmin: requireAdmin,
        get: get,
        post: post,
        put: put,
        del: del
    };
})();
