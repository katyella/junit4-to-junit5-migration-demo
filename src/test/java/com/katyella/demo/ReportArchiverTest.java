package com.katyella.demo;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

/**
 * TemporaryFolder and ExpectedException rules, plus a timeout test.
 */
public class ReportArchiverTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    private ReportArchiver archiver;

    @Before
    public void setUp() {
        archiver = new ReportArchiver(tempFolder.getRoot().toPath());
    }

    @Test
    public void archivedContentRoundTrips() throws IOException {
        archiver.archive("q1-revenue", "total: 42000");
        assertEquals("archived content should round trip unchanged",
                "total: 42000", archiver.readReport("q1-revenue"));
    }

    @Test
    public void archiveWritesATxtFileIntoTheArchiveDirectory() throws IOException {
        assertTrue("archive should create the file on disk",
                Files.exists(archiver.archive("q2-revenue", "total: 51000")));
    }

    @Test
    public void reportNamesAreListedInSortedOrder() throws IOException {
        archiver.archive("bravo", "b");
        archiver.archive("alpha", "a");
        archiver.archive("charlie", "c");
        List<String> names = archiver.listReportNames();
        assertThat(names, hasItem("alpha"));
        assertEquals("names should be sorted alphabetically",
                List.of("alpha", "bravo", "charlie"), names);
    }

    @Test
    public void blankReportNameIsRejectedWithAHelpfulMessage() throws IOException {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("report name must not be blank");
        archiver.archive("   ", "content");
    }

    @Test(timeout = 2000)
    public void archivingTwoHundredSmallReportsFinishesQuickly() throws IOException {
        for (int i = 0; i < 200; i++) {
            archiver.archive("report-" + i, "row " + i);
        }
        assertEquals("every report should be listed", 200, archiver.listReportNames().size());
    }
}
