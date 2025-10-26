package com.example.demo.service;


import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


public class JudgeService {

    public static class JudgeResult {
        public final String status;
        public final String details;
        public JudgeResult(String status, String details) {
            this.status = status;
            this.details = details;
        }
    }

    /**
     * Judge a Java submission.
     *
     * @param sourceCode      Java source code (should contain public class Main with main())
     * @param inputs          List of test-case inputs (exact strings to be sent to stdin)
     * @param expectedOutputs List of expected outputs corresponding to inputs
     * @param timeoutMillis   Per-test timeout in milliseconds
     * @return JudgeResult
     */
    public JudgeResult judgeJavaSubmission(String sourceCode, List<String> inputs, List<String> expectedOutputs, long timeoutMillis) {
        if (inputs.size() != expectedOutputs.size()) {
            return new JudgeResult("Runtime Error", "Mismatched inputs/expectedOutputs sizes");
        }

        Path workDir = null;
        try {
            workDir = Files.createTempDirectory("judge-work-");
            Path src = workDir.resolve("Main.java");
            Files.writeString(src, sourceCode, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // For each test-case, run a docker container that compiles & runs the program
            for (int i = 0; i < inputs.size(); i++) {
                String input = inputs.get(i);
                String expected = normalize(expectedOutputs.get(i));

                // Build docker command
                // Notes: limiting resources - prototype flags
                ProcessBuilder pb = new ProcessBuilder(
                        "docker", "run", "--rm",
                        "--network", "none",
                        "--memory", "256m",
                        "--cpus", "0.5",
                        "--pids-limit", "64",
                        "-v", workDir.toAbsolutePath().toString() + ":/workspace",
                        "-w", "/workspace",
                        "openjdk:17",
                        "bash", "-lc",
                        // compile then run
                        "javac Main.java 2>compile_err.txt || echo '__COMPILE_FAIL__'; " +
                        "if [ -f compile_err.txt ] && [ -s compile_err.txt ]; then cat compile_err.txt && exit 2; fi; " +
                        "java Main"
                );

                Process p = pb.start();

                // feed stdin
                try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()))) {
                    writer.write(input);
                    writer.flush();
                } catch (IOException e) {
                    
                }

                boolean finished = p.waitFor(timeoutMillis, TimeUnit.MILLISECONDS);
                if (!finished) {
                    
                    p.destroyForcibly();
                    return new JudgeResult("Timed Out", "Test " + (i+1) + " exceeded time limit of " + timeoutMillis + " ms");
                }

                int code = p.exitValue();
                String stdout = streamToString(p.getInputStream());
                String stderr = streamToString(p.getErrorStream());

                
                if (code == 2) {
                    
                    String detail = stderr.isBlank() ? "Compilation failed (no stderr captured)" : stderr;
                    return new JudgeResult("Compile Error", detail);
                }

                if (code != 0) {
                    
                    String detail = !stderr.isBlank() ? stderr : ("Process exited with code " + code);
                    return new JudgeResult("Runtime Error", detail);
                }

                
                String actual = normalize(stdout);
                if (!actual.equals(expected)) {
                    String detail = "Test " + (i+1) + " failed.\nExpected:\n" + expected + "\nActual:\n" + actual;
                    return new JudgeResult("Wrong Answer", detail);
                }

                
            }

            // all tests passed
            return new JudgeResult("Accepted", "All " + inputs.size() + " test(s) passed");

        } catch (IOException e) {
            return new JudgeResult("Runtime Error", "IO Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new JudgeResult("Runtime Error", "Interrupted");
        } finally {
            // cleanup
            if (workDir != null) {
                try {
                    Files.walk(workDir)
                         .sorted((a,b)-> b.compareTo(a)) // delete children first
                         .forEach(p -> {
                             try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                         });
                } catch (IOException ignored) {}
            }
        }
    }

    private static String streamToString(InputStream is) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(is))) {
            return r.lines().collect(Collectors.joining("\n"));
        }
    }

    private static String normalize(String s) {
        if (s == null) return "";
        
        return s.replace("\r\n", "\n").trim();
    }
}
