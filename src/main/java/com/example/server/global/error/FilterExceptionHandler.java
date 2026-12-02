package com.example.server.global.error;

import com.example.server.global.common.dto.ResponseDTO;
import com.example.server.global.error.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class FilterExceptionHandler {

    private final ObjectMapper objectMapper;

    public void handleException(
            HttpServletResponse response,
            ErrorCode errorCode
    ) throws IOException {

        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ResponseDTO<?> responseDTO = ResponseDTO.error(
                errorCode.getMessage(),
                errorCode.getStatus()
        ).getBody();

        objectMapper.writeValue(
                response.getWriter(),
                responseDTO
        );
    }
}