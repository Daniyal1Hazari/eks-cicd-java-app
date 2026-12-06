package com.daniyal.eksapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.filter.OncePerRequestFilter;

@SpringBootApplication
public class EksCicdJavaAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(EksCicdJavaAppApplication.class, args);
    }

    @Bean
    public OncePerRequestFilter backendIdentityFilter() {
        return new OncePerRequestFilter() {

            @Override
            protected void doFilterInternal(
                    jakarta.servlet.http.HttpServletRequest request,
                    jakarta.servlet.http.HttpServletResponse response,
                    jakarta.servlet.FilterChain filterChain)
                    throws jakarta.servlet.ServletException, java.io.IOException {

                response.setHeader("X-Backend-Pod",
                        System.getenv().getOrDefault("POD_NAME", "unknown"));

                response.setHeader("X-Backend-IP",
                        System.getenv().getOrDefault("POD_IP", "unknown"));

                response.setHeader("X-Backend-Node",
                        System.getenv().getOrDefault("NODE_NAME", "unknown"));

                filterChain.doFilter(request, response);
            }
        };
    }
}