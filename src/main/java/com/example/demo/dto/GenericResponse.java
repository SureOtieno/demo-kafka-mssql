package com.example.demo.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GenericResponse<T> implements Serializable {

    private String status;
    private String userMessage;
    private String msgDeveloper;

    private Object data;


    public static ResponseEntity<Object> noRecordsFound() {
        return null;
    }



    public static ResponseEntity<Object> notFoundError(String s) {
        return null;
    }


    @Getter
    @Builder
    public static class GenericResponseData {
        private int status;
        private String message;
        private String msgDeveloper;

        private Object data;


//        public GenericResponseData {
//            super();
//        }

        public GenericResponseData(int status, String message, String msgDeveloper, Object data) {
            super();
            this.status = status;
            this.message = message;
            this.msgDeveloper = msgDeveloper;
            this.data = data;

        }
    }
    
}
