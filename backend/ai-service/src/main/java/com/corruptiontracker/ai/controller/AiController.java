package com.corruptiontracker.ai.controller;

import com.corruptiontracker.ai.dto.ClassifyRequest;
import com.corruptiontracker.ai.dto.ClassifyResponse;
import com.corruptiontracker.ai.service.ComplaintClassificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final ComplaintClassificationService classificationService;

    /**
     * AI decision-support only. Does NOT finalize complaint category/priority.
     * Human officers must review and may override.
     */
    @PostMapping("/classify")
    public ResponseEntity<ClassifyResponse> classify(@Valid @RequestBody ClassifyRequest request) {
        return ResponseEntity.ok(classificationService.classify(request));
    }
}
