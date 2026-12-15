
package com.hobbyai.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_MS = 60_000;
    private static final int MAX_CLIENTS = 10_000;

    private final Map<String, ClientWindow> clients =
            new LinkedHashMap<>();

    private static class ClientWindow {
        long startTime;
        int requestCount;

        ClientWindow(long startTime) {
            this.startTime = startTime;
            this.requestCount = 1;
        }
    }

    private synchronized boolean isAllowed(String ip) {

        long now = System.currentTimeMillis();

        Iterator<Map.Entry<String, ClientWindow>> iterator =
                clients.entrySet().iterator();

        while (iterator.hasNext()) {
            ClientWindow window = iterator.next().getValue();

            if (now - window.startTime >= WINDOW_MS) {
                iterator.remove();
            }
        }

        ClientWindow window = clients.get(ip);

        if (window == null) {
            if (clients.size() >= MAX_CLIENTS) {
                return false;
            }

            clients.put(ip, new ClientWindow(now));
            return true;
        }

        if (window.requestCount >= MAX_REQUESTS) {
            return false;
        }

        window.requestCount++;
        return true;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {

        String ip = request.getRemoteAddr();

        if (!isAllowed(ip)) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After", "60");

            response.getWriter().write(
                    "{\"error\":\"Too many requests. Please try again later.\"}"
            );

            return false;
        }

        return true;
    }
}
