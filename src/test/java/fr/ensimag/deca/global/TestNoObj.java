package fr.ensimag.deca.global;

import fr.ensimag.deca.DecacCompiler;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestNoObj {
    @TestFactory
    Stream<DynamicTest> testEachDecaFile() throws Exception {
        // Paths to directories
        Path validDir = Paths.get("src/test/deca/milestones/no-obj-lang/valid");
        Path outputDir = Paths.get("src/test/deca/milestones/no-obj-lang/output");

        // Generate dynamic tests for all .deca files in the valid directory
        return Files.list(validDir)
                .filter(file -> file.toString().endsWith(".deca")) // Only .deca files
                .map(decaFile -> DynamicTest.dynamicTest(
                        "Test " + decaFile.getFileName(), // Test name
                        () -> {
                            try {
                                // Compile the .deca file into an .ass file
                                DecacCompiler compiler = new DecacCompiler(null, decaFile.toFile());
                                compiler.compile();
                                Path assFile = validDir.resolve(decaFile.getFileName().toString().replace(".deca", ".ass"));

                                // Run the ima command with the generated .ass file
                                Process process = new ProcessBuilder("ima", assFile.toString())
                                        .redirectErrorStream(true)
                                        .start();

                                // Capture the output of the ima command
                                StringBuilder actualOutput = new StringBuilder();
                                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                                    String line;
                                    while ((line = reader.readLine()) != null) {
                                        actualOutput.append(line).append(System.lineSeparator());
                                    }
                                }

                                // Wait for the process to complete
                                int exitCode = process.waitFor();
                                if (exitCode != 0) {
                                    throw new RuntimeException("ima command failed for file: " + assFile);
                                }

                                // Read the expected output
                                Path expectedFile = outputDir.resolve(decaFile.getFileName().toString().replace(".deca", ".output"));
                                String expectedOutput = new String(Files.readAllBytes(expectedFile), StandardCharsets.UTF_8);

                                // Assert the output matches the expected result
                                assertEquals(expectedOutput.trim(), actualOutput.toString().trim(),
                                        "Mismatch for file: " + decaFile.getFileName());
                            } catch (Exception e) {
                                throw new RuntimeException("Test failed for file: " + decaFile.getFileName(), e);
                            }
                        }
                ));
    }
}


