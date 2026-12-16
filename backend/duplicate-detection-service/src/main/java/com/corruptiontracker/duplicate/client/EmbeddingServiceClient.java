package com.corruptiontracker.duplicate.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "embedding-service", path = "/api/embeddings")
public interface EmbeddingServiceClient {
    @PostMapping("/search")
    List<Map<String, Object>> search(@RequestHeader("Authorization") String auth, @RequestBody Map<String, Object> body);

    @PostMapping("/complaints/{id}")
    Map<String, Object> generate(@RequestHeader("Authorization") String auth, @PathVariable("id") UUID id);

    @GetMapping("/complaints/{id}/status")
    Map<String, Object> status(@RequestHeader("Authorization") String auth, @PathVariable("id") UUID id);
}
