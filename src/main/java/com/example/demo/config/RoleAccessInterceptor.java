package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleAccessInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("ROLE") == null) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Please sign in first.");
            return false;
        }

        String role = (String) session.getAttribute("ROLE");
        String path = request.getRequestURI();
        String method = request.getMethod();

        // Tab 1 (Main Search) & shared dropdowns -> ALL signed-in staff
        if (path.startsWith("/api/medicines")
                || path.startsWith("/api/batches")
                || path.startsWith("/api/warehouses")
                || path.startsWith("/api/suppliers")) {
            return true;
        }

        // Tab 2 (Purchasing Plan) -> SUPPLY_STAFF or STORAGE_STAFF
        if (path.startsWith("/api/purchase-plans")) {
            if ("SUPPLY_STAFF".equals(role) || "STORAGE_STAFF".equals(role)) {
                return true;
            }
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "Access denied: Purchasing Plan requires SUPPLY_STAFF or STORAGE_STAFF.");
            return false;
        }

        // Tab 3 (Purchase Request) & Tab 4 (Request Approvement)
        if (path.startsWith("/api/purchase-requests")) {
            if ("GET".equalsIgnoreCase(method)) {
                if ("SUPPLY_STAFF".equals(role) || "STORAGE_STAFF".equals(role) || "INSPECTOR".equals(role)) {
                    return true;
                }
            } else if ("POST".equalsIgnoreCase(method)) {
                if ("SUPPLY_STAFF".equals(role) || "STORAGE_STAFF".equals(role)) {
                    return true;
                }
            } else if ("PATCH".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
                if ("INSPECTOR".equals(role)) {
                    return true;
                }
            }
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "Access denied for your working position (" + role + ").");
            return false;
        }

        // Tab 5 (Receiving & Inspection) -> STORAGE_STAFF only
        if (path.startsWith("/api/inspections") || path.startsWith("/api/receipts")) {
            if ("STORAGE_STAFF".equals(role)) {
                return true;
            }
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "Access denied: Receiving & Inspection requires STORAGE_STAFF.");
            return false;
        }

        return true;
    }

    private void sendError(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}