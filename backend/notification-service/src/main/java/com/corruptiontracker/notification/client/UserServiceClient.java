package com.corruptiontracker.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "user-service", path = "/api/users")
public interface UserServiceClient {

    @GetMapping("/internal/{authUserId}")
    Map<String, Object> getProfileByAuthUserId(
            @RequestHeader("X-Internal-Secret") String secret,
            @PathVariable("authUserId") UUID authUserId);
}
