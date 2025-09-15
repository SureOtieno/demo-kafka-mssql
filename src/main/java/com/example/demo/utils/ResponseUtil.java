package com.example.demo.utils;

import com.example.demo.dto.AuthenticationResponse;
import com.example.demo.dto.GenericResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ResponseUtil {

    private ResponseUtil() {
        // utility class, no instantiation
    }

    public static <T> ResponseEntity<GenericResponse<T>> buildResponse(
            HttpStatus httpStatus,
            String userMessage,
            String devMessage,
            T data
    ) {
        String status = httpStatus.is2xxSuccessful() ? "success" : "error";

        return ResponseEntity.status(httpStatus).body(
                GenericResponse.<T>builder()
                        .status(status)
                        .userMessage(userMessage)
                        .msgDeveloper(devMessage)
                        .data(data)
                        .build()
        );
    }

    public static <T> ResponseEntity<GenericResponse<T>> buildMailResponse(
            HttpStatus httpStatus,
            String userMessage,
            String devMessage,
            T data
    ) {
        String status = httpStatus.is2xxSuccessful() ? "success" : "error";

        return ResponseEntity.status(httpStatus).body(
                GenericResponse.<T>builder()
                        .status(status)
                        .userMessage(userMessage)
                        .msgDeveloper(devMessage)
                        .data(data)
                        .build()
        );
    }


        public static <T> ResponseEntity<AuthenticationResponse<T>> buildAuthResponse(
                HttpStatus httpStatus,
                String userMessage,
                String devMessage,
                String token,
                T data
        ) {
            String status = httpStatus.is2xxSuccessful() ? "success" : "error";

            return ResponseEntity.status(httpStatus).body(
                    AuthenticationResponse.<T>builder()
                            .status(status)
                            .userMessage(userMessage)
                            .msgDeveloper(devMessage)
                            .data(data)
                            .token(token)
                            .build()
            );
        }


}
