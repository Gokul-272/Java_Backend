package com.practice.employee_management.dto;

import java.util.Map;

public class ErrorResponse {

    private boolean success = false;
    private Map<String, String> errors;

    public ErrorResponse() {
    }

    public ErrorResponse(boolean success, Map<String, String> errors) {
        this.success = success;
        this.errors = errors;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}
