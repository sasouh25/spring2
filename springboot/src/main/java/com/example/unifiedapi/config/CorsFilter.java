package com.example.unifiedapi.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        HttpServletRequest request = (HttpServletRequest) req;

        // Configure allowed origin(s)
        String requestOrigin = request.getHeader("Origin");
        String allowedOrigin = "http://localhost:3000"; // Frontend dev origin

        // Vary headers to ensure proper caching behavior for different Origins
        response.setHeader("Vary", "Origin");
        response.addHeader("Vary", "Access-Control-Request-Method");
        response.addHeader("Vary", "Access-Control-Request-Headers");

        // Set CORS headers. For local dev we'll echo back the request Origin when present
        // so browsers accept the response and cookies can be used with credentials.
        if (requestOrigin != null && (allowedOrigin.equals(requestOrigin))) {
            response.setHeader("Access-Control-Allow-Origin", requestOrigin);
        }
        // NOTE: If you need multiple allowed origins, replace the simple check above
        // with a whitelist lookup. Avoid using '*' when credentials=true.
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");

        // Methods and headers - prefer the preflight requested values when present
        String requestMethod = request.getHeader("Access-Control-Request-Method");
        String requestHeaders = request.getHeader("Access-Control-Request-Headers");
        response.setHeader("Access-Control-Allow-Methods", requestMethod != null ? requestMethod : "GET, POST, PUT, DELETE, OPTIONS, HEAD, PATCH");
        response.setHeader("Access-Control-Allow-Headers", requestHeaders != null ? requestHeaders : "Authorization, Content-Type, X-Requested-With, Accept, Origin, Cache-Control");
        response.setHeader("Access-Control-Expose-Headers", "Location,Content-Disposition");

        // Handle preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(req, res);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void destroy() {
        // No cleanup needed
    }
}
