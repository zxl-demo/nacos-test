package com.argesone.test.agent.service;

import com.argesone.test.agent.dto.CodeGenerationRequest;
import com.argesone.test.agent.model.CodeGenerationResult;
import org.springframework.stereotype.Service;

@Service
public class CodeGenerationAgentService {

    public CodeGenerationResult generate(CodeGenerationRequest request) {
        String packageName = (request.packageName() == null || request.packageName().isBlank())
            ? "com.example.generated"
            : request.packageName();
        String className = (request.className() == null || request.className().isBlank())
            ? "GeneratedAgentTask"
            : request.className();

        String code = "package " + packageName + ";\n\n"
            + "public class " + className + " {\n"
            + "    public String execute() {\n"
            + "        return \"Task executed for: " + sanitize(request.prompt()) + "\";\n"
            + "    }\n"
            + "}\n";

        return new CodeGenerationResult("Generated Java scaffold for prompt.", code);
    }

    private String sanitize(String input) {
        if (input == null || input.isBlank()) {
            return "unspecified prompt";
        }
        return input.replace("\"", "'")
            .replace("\n", " ")
            .replace("\r", " ");
    }
}
