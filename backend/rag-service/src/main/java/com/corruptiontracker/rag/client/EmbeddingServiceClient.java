package com.corruptiontracker.rag.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

@FeignClient(name = "embedding-service", path = "/api/embeddings")
public interface EmbeddingServiceClient {

    @PostMapping("/search")
    List<Map<String, Object>> search(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Object> body);
}
