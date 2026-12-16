package com.corruptiontracker.duplicate.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "complaint-service", path = "/api/complaints")
public interface ComplaintServiceClient {
    @GetMapping("/{id}")
    Map<String, Object> getComplaint(@RequestHeader("Authorization") String auth, @PathVariable("id") UUID id);
}
