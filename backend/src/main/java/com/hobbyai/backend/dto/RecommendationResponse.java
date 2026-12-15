
package com.hobbyai.backend.dto;

import java.util.List;

public record RecommendationResponse(
    List<HobbyRecommendation> recommendations
) {}
