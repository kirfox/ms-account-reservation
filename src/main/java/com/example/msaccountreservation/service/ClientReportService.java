package com.example.msaccountreservation.service;

import com.example.msaccountreservation.dto.ClientSummaryResponse;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface ClientReportService {

    CompletableFuture<ClientSummaryResponse> getClientSummary(UUID clientId);
}
