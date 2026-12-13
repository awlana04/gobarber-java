package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidPasswordError extends AppError {

    public InvalidPasswordError(String message) {
        super(message);
    }
}
