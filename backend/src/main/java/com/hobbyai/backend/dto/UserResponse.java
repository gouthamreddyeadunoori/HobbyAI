
package com.hobbyai.backend.dto;

import java.util.List;

public record UserResponse(
        String id,
        String name,
        List<String> hobbies
) {}
