package com.loanapproval.interfaces.rest.dto;

import java.time.Instant;
import java.util.List;

/**
 * Error envelope returned for any non-success response. Keeps a consistent shape
 * across validation, domain, and unexpected errors.
 */
public record ApiError(Instant timestamp, int status, String error, String message,
                       List<String> details) {
}
