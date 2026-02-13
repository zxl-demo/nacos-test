package com.argesone.test.agent.dto;

public record CodeGenerationRequest(
    String prompt,
    String className,
    String packageName,
    String language
) {
}
