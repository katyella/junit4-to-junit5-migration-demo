package com.katyella.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TempDir and assertThrows replacing the TemporaryFolder and ExpectedException rules,
 * plus an assertTimeout test.
 */
class ReportArchiverTest {

    @TempDir
    Path tempDir;

    private ReportArchiver archiver;

    @BeforeEach
    void setUp() {
        archiver = new ReportArchiver(tempDir);
    }

    @Test
    void archivedContentRoundTrips() throws IOException {
        archiver.archive("q1-revenue", "total: 42000");
        assertEquals("total: 42000", archiver.readReport("q1-revenue"),
                "archived content should round trip unchanged");
    }

    @Test
    void archiveWritesATxtFileIntoTheArchiveDirectory() throws IOException {
        assertTrue(Files.exists(archiver.archive("q2-revenue", "total: 51000")),
                "archive should create the file on disk");
    }

    @Test
    void reportNamesAreListedInSortedOrder() throws IOException {
        archiver.archive("bravo", "b");
        archiver.archive("alpha", "a");
        archiver.archive("charlie", "c");
        List<String> names = archiver.listReportNames();
        assertThat(names, hasItem("alpha"));
        assertEquals(List.of("alpha", "bravo", "charlie"), names,
                "names should be sorted alphabetically");
    }

    @Test
    void blankReportNameIsRejectedWithAHelpfulMessage() {
        IllegalArgumentException rejected = assertThrows(IllegalArgumentException.class,
                () -> archiver.archive("   ", "content"));
        assertEquals("report name must not be blank", rejected.getMessage());
    }

    @Test
    void archivingTwoHundredSmallReportsFinishesQuickly() {
        assertTimeout(Duration.ofMillis(2000), () -> {
            for (int i = 0; i < 200; i++) {
                archiver.archive("report-" + i, "row " + i);
            }
            assertEquals(200, archiver.listReportNames().size(),
                    "every report should be listed");
        });
    }
}
