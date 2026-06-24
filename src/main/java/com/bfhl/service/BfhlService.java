package com.bfhl.service;

import com.bfhl.dto.BfhlRequest;
import com.bfhl.dto.BfhlResponse;

/**
 * Contract for the BFHL business-logic layer.
 */
public interface BfhlService {

    /**
     * Processes the incoming data array and returns the fully-populated response.
     *
     * @param request validated request DTO
     * @return populated response DTO
     */
    BfhlResponse process(BfhlRequest request);
}
