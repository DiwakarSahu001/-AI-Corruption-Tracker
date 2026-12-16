package com.corruptiontracker.embedding.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "complaint-service", path = "/api/complaints")
public interface ComplaintServiceClient {

    @GetMapping("/{id}")
    Map<String, Object> getComplaint(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") UUID id);
}
