package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidLocationError extends AppError {

    public InvalidLocationError(String message) {
        super(message);
    }
}
