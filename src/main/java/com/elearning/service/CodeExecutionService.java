package com.elearning.service;

import com.elearning.dto.request.CodeExecutionRequest;
import com.elearning.dto.response.ApiResponse;
import com.elearning.entity.CodeExecution;
import com.elearning.entity.User;
import com.elearning.repository.CodeExecutionRepository;
import com.elearning.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeExecutionService {

    private final CodeExecutionRepository codeExecutionRepository;
    private final UserRepository userRepository;

    private static final int TIMEOUT_SECONDS = 10;
    private static final Set<String> FORBIDDEN_IMPORTS = Set.of(
        "java.io.File", "java.nio", "Runtime", "ProcessBuilder",
        "System.exit", "os.system", "subprocess", "eval(", "exec(",
        "require('fs')", "require(\"fs\")", "__import__"
    );

    public ApiResponse<Map<String, Object>> executeCode(CodeExecutionRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        boolean multiFile = request.getFiles() != null && !request.getFiles().isEmpty();
        String combinedSource = multiFile
            ? request.getFiles().stream().map(CodeExecutionRequest.JavaFile::getContent).reduce("", (a, b) -> a + "\n" + b)
            : request.getCode();

        // Security check
        for (String forbidden : FORBIDDEN_IMPORTS) {
            if (combinedSource != null && combinedSource.contains(forbidden)) {
                return ApiResponse.error("Code interdit: opérations système non autorisées");
            }
        }

        long startTime = System.currentTimeMillis();
        CodeExecution execution = CodeExecution.builder()
            .user(user)
            .code(combinedSource)
            .language(request.getLanguage())
            .build();

        try {
            Map<String, String> result = multiFile
                ? runJavaProject(request.getFiles(), request.getMainClass())
                : runCode(request.getCode(), request.getLanguage());
            int execTime = (int)(System.currentTimeMillis() - startTime);

            execution.setOutput(result.get("output"));
            execution.setErrorOutput(result.get("error"));
            execution.setSuccess(result.get("error") == null || result.get("error").isEmpty());
            execution.setExecutionTimeMs(execTime);
            codeExecutionRepository.save(execution);

            Map<String, Object> response = new HashMap<>();
            response.put("output", result.get("output"));
            response.put("error", result.get("error"));
            response.put("executionTimeMs", execTime);
            response.put("success", execution.isSuccess());

            return ApiResponse.success("Exécution terminée", response);
        } catch (Exception e) {
            execution.setErrorOutput(e.getMessage());
            execution.setSuccess(false);
            codeExecutionRepository.save(execution);
            return ApiResponse.error("Erreur d'exécution: " + e.getMessage());
        }
    }

    private Map<String, String> runCode(String code, String language) throws Exception {
        Path tempDir = Files.createTempDirectory("elearning_exec_");
        Map<String, String> result = new HashMap<>();

        try {
            ProcessBuilder pb;
            switch (language.toLowerCase()) {
                case "python" -> {
                    Path file = tempDir.resolve("main.py");
                    Files.writeString(file, code);
                    pb = new ProcessBuilder("python3", file.toString());
                }
                case "javascript" -> {
                    Path file = tempDir.resolve("main.js");
                    Files.writeString(file, code);
                    pb = new ProcessBuilder("node", file.toString());
                }
                case "java" -> {
                    Path file = tempDir.resolve("Main.java");
                    Files.writeString(file, code);
                    // Compile first
                    ProcessBuilder compileBuilder = new ProcessBuilder("javac", file.toString());
                    compileBuilder.directory(tempDir.toFile());
                    Process compileProcess = compileBuilder.start();
                    compileProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    String compileError = new String(compileProcess.getErrorStream().readAllBytes());
                    if (compileProcess.exitValue() != 0) {
                        result.put("output", "");
                        result.put("error", "Erreur de compilation:\n" + compileError);
                        return result;
                    }
                    pb = new ProcessBuilder("java", "-cp", tempDir.toString(), "Main");
                }
                default -> {
                    result.put("output", "");
                    result.put("error", "Langage non supporté: " + language);
                    return result;
                }
            }

            pb.directory(tempDir.toFile());
            Process process = pb.start();
            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                result.put("output", "");
                result.put("error", "Timeout: l'exécution a dépassé " + TIMEOUT_SECONDS + " secondes");
                return result;
            }

            result.put("output", new String(process.getInputStream().readAllBytes()));
            result.put("error", new String(process.getErrorStream().readAllBytes()));

        } finally {
            deleteDir(tempDir.toFile());
        }
        return result;
    }

    /** Compile et exécute un mini-projet Java multi-fichiers organisé en packages (classes et interfaces). */
    private Map<String, String> runJavaProject(List<CodeExecutionRequest.JavaFile> files, String mainClass) throws Exception {
        Path tempDir = Files.createTempDirectory("elearning_exec_");
        Map<String, String> result = new HashMap<>();

        try {
            List<Path> sourceFiles = new ArrayList<>();
            for (CodeExecutionRequest.JavaFile file : files) {
                String pkg = file.getPackageName() == null ? "" : file.getPackageName().trim();
                Path dir = pkg.isEmpty() ? tempDir : tempDir.resolve(pkg.replace('.', '/'));
                Files.createDirectories(dir);
                Path javaFile = dir.resolve(file.getClassName() + ".java");
                Files.writeString(javaFile, file.getContent());
                sourceFiles.add(javaFile);
            }

            if (mainClass == null || mainClass.isBlank()) {
                result.put("output", "");
                result.put("error", "Aucune classe principale (main) détectée. Ajoutez une méthode main(String[] args) dans une de vos classes.");
                return result;
            }

            List<String> compileArgs = new ArrayList<>();
            compileArgs.add("javac");
            compileArgs.add("-d");
            compileArgs.add(tempDir.toString());
            sourceFiles.forEach(p -> compileArgs.add(p.toString()));

            ProcessBuilder compileBuilder = new ProcessBuilder(compileArgs);
            compileBuilder.directory(tempDir.toFile());
            Process compileProcess = compileBuilder.start();
            compileProcess.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            String compileError = new String(compileProcess.getErrorStream().readAllBytes());
            if (compileProcess.exitValue() != 0) {
                result.put("output", "");
                result.put("error", "Erreur de compilation:\n" + compileError);
                return result;
            }

            ProcessBuilder pb = new ProcessBuilder("java", "-cp", tempDir.toString(), mainClass);
            pb.directory(tempDir.toFile());
            Process process = pb.start();
            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                result.put("output", "");
                result.put("error", "Timeout: l'exécution a dépassé " + TIMEOUT_SECONDS + " secondes");
                return result;
            }

            result.put("output", new String(process.getInputStream().readAllBytes()));
            result.put("error", new String(process.getErrorStream().readAllBytes()));
        } finally {
            deleteDir(tempDir.toFile());
        }
        return result;
    }

    private void deleteDir(File dir) {
        if (dir.isDirectory()) {
            for (File f : Objects.requireNonNull(dir.listFiles())) deleteDir(f);
        }
        dir.delete();
    }
}
