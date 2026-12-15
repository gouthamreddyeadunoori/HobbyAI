
package com.hobbyai.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecommendationRequest(

        @NotEmpty(message = "Add at least one hobby")
        @Size(max = 10, message = "Maximum 10 hobbies allowed")
        List<
                @NotBlank(message = "Hobby cannot be blank")
                @Size(max = 50, message = "Hobby cannot exceed 50 characters")
                String
        > hobbies

) {}
