package com.tasks.hotelapp.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@NoArgsConstructor
public class ResponseError {
    private Integer httpStatusCode;
    private HttpStatus status;
    private String message;

    public ResponseError(Integer httpStatusCode, HttpStatus status, String message) {
        this.httpStatusCode = httpStatusCode;
        this.status = status;
        this.message = message;
    }
}
