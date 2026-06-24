package com.bfhl.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Request DTO for POST /bfhl.
 * The "data" field is a mixed array of strings (numbers, letters, special chars).
 */
public class BfhlRequest {

    @NotNull(message = "data field must not be null")
    private List<String> data;

    public BfhlRequest() {
    }

    public List<String> getData() {
        return data;
    }

    public void setData(List<String> data) {
        this.data = data;
    }
}
