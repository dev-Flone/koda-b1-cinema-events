package com.koda.kodamovie.common.filter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.nanoTime();

        String httpMethod = request.getMethod();

        boolean completed = false;

        log.debug("[Filter] Request started: method={}", httpMethod);

        try {

            filterChain.doFilter(request, response);
            completed = true;

        } finally {

            long durationsMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);

            Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATH_PATTERN_ATTRIBUTE);

            String routeName = route == null ? "unmapped" : route.toString();

            if (!completed) {
                log.warn("[Filter] Request failed: method={}, route={}, durationMs={}", httpMethod, routeName,
                        durationsMs);
            } else if (request.isAsyncStarted()) {
                log.debug("[Filter] Async processing started: method={}, route={}, dispatchDurationMs={}", httpMethod,
                        routeName, durationsMs);
            } else {
                int status = response.getStatus();

                if (status >= 500) {
                    log.warn("[Filter] Request Finished: method={}, route={}, status={}, durationMs={}", httpMethod,
                            routeName, status, durationsMs);
                } else {
                    log.debug("[Filter] Request finished: method={}, route={}, status={}, durationMs={}", httpMethod,
                            routeName, status, durationsMs);
                }

            }

        }
    }

}
