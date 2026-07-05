package com.elearning.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CodeExecutionRequest {
    private String code;
    @NotBlank private String language; // java, python, javascript, sql

    /** Projet Java multi-fichiers (packages, classes, interfaces). Si fourni, prime sur "code". */
    private List<JavaFile> files;
    /** Nom pleinement qualifié de la classe contenant main(), ex: com.example.Main */
    private String mainClass;

    @Data
    public static class JavaFile {
        private String packageName;
        private String className;
        private String content;
    }
}
