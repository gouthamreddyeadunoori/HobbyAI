
package com.hobbyai.backend;

import com.hobbyai.backend.ai.GeminiService;
import com.hobbyai.backend.dto.RecommendationRequest;
import com.hobbyai.backend.dto.RecommendationResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final GeminiService geminiService;

    public RecommendationController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping
    public RecommendationResponse recommend(
            @Valid @RequestBody RecommendationRequest request) {

        return geminiService.recommend(request.hobbies());
    }
}
