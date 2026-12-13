package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidEmailError extends AppError {

    public InvalidEmailError(String email) {
        super("Invalid email: " + email);
    }
}
