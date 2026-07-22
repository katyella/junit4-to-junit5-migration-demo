package com.katyella.demo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores plain-text reports as .txt files under a single archive directory.
 */
public class ReportArchiver {

    private static final String EXTENSION = ".txt";

    private final Path archiveDirectory;

    public ReportArchiver(Path archiveDirectory) {
        if (archiveDirectory == null) {
            throw new IllegalArgumentException("archive directory must not be null");
        }
        this.archiveDirectory = archiveDirectory;
    }

    public Path archive(String reportName, String content) throws IOException {
        requireValidName(reportName);
        if (content == null) {
            throw new IllegalArgumentException("report content must not be null");
        }
        Files.createDirectories(archiveDirectory);
        Path target = archiveDirectory.resolve(reportName.trim() + EXTENSION);
        Files.writeString(target, content, StandardCharsets.UTF_8);
        return target;
    }

    public String readReport(String reportName) throws IOException {
        requireValidName(reportName);
        Path source = archiveDirectory.resolve(reportName.trim() + EXTENSION);
        return Files.readString(source, StandardCharsets.UTF_8);
    }

    public List<String> listReportNames() throws IOException {
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(archiveDirectory)) {
            return names;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(archiveDirectory, "*" + EXTENSION)) {
            for (Path path : stream) {
                String fileName = path.getFileName().toString();
                names.add(fileName.substring(0, fileName.length() - EXTENSION.length()));
            }
        }
        Collections.sort(names);
        return names;
    }

    private void requireValidName(String reportName) {
        if (reportName == null || reportName.isBlank()) {
            throw new IllegalArgumentException("report name must not be blank");
        }
    }
}
