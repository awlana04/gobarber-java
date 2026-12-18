
package com.gobarber.domain.shared.errors;

import com.gobarber.domain.shared.AppError;

public class InvalidLocationError extends AppError {

  public enum Reason {
    EMPTY_OR_BLANK, TOO_LONG
  }

  public InvalidLocationError(Reason reason, String message) {
    super(reason, message);
  }

  public static InvalidLocationError empty() {
    return new InvalidLocationError(Reason.EMPTY_OR_BLANK, "Location cannot be empty or blank.");
  }

  public static InvalidLocationError tooLong(int maxLength) {
    return new InvalidLocationError(Reason.TOO_LONG, "Location cannot exceed " + maxLength + " characters.");
  }
}
