package com.koda.kodamovie.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.koda.kodamovie.common.filter.CorrelationIdFilter;
import com.koda.kodamovie.common.interceptor.HandlerLoggingInterceptor;

import lombok.RequiredArgsConstructor;

@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
public class WebMvcConfiguration implements WebMvcConfigurer {

    private final CorrelationIdFilter correlationIdFilter;

    private final HandlerLoggingInterceptor interceptor;

    private final CorsProperties corsProperties;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(interceptor).addPathPatterns("/api/**").order(0);

    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        String[] allowedOrigins = corsProperties.allowedOrigins().toArray(String[]::new);

        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "HEAD", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders(HttpHeaders.ACCEPT, HttpHeaders.CONTENT_TYPE)
                .exposedHeaders(HttpHeaders.CONTENT_DISPOSITION, HttpHeaders.LOCATION, correlationIdFilter.HEADER_NAME)
                .allowCredentials(false)
                .maxAge(600);

    }

}
