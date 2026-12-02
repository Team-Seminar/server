package com.example.server.global.error;

import com.example.server.global.error.exception.CustomException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ExceptionHandlerFilter extends OncePerRequestFilter {

    private final FilterExceptionHandler filterExceptionHandler;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            filterChain.doFilter(request, response);

        } catch (CustomException e) {

            System.out.println("ExceptionHandlerFilter 예외 포착");
            System.out.println("ErrorCode: " + e.getCode());

            filterExceptionHandler.handleException(
                    response,
                    e.getCode()
            );

            System.out.println("예외 응답 작성 완료");
        }
    }
}