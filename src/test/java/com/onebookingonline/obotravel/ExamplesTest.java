package com.onebookingonline.obotravel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.onebookingonline.obotravel.examples.Quickstart;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Runs Quickstart against the mock. LiveSearch is compiled by the build and never run. */
class ExamplesTest {
    private static final String EXPECTED = String.join("\n",
            "Lisbon d_example_lisbon",
            "2027-05-14 to 2027-05-16 180 USD",
            "2027-05-21 to 2027-05-23 200 USD") + "\n";

    @Test
    void quickstartPrintsWhatTheReadmeSays() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (MockServer mock = MockServer.start(); PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            Quickstart.run(new String[] {"--base-url", mock.url()}, out);
            assertEquals(2, mock.requests().size(), "one request per catalogue call");
            List<String> tools = mock.requests().stream()
                    .map(r -> r.body().path("params").path("name").asText()).toList();
            assertEquals(List.of("search_destinations", "find_cheapest_weekends"), tools);
        }
        String printed = bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals(EXPECTED, printed);
        String readme = Files.readString(Path.of("README.md"));
        assertTrue(readme.contains("```text\n" + EXPECTED + "```"), "the README shows what Quickstart prints");
    }

    @Test
    void liveSearchSaysItRunsByHandOnly() throws IOException {
        List<String> lines = Files.readAllLines(
                Path.of("src/examples/java/com/onebookingonline/obotravel/examples/LiveSearch.java"));
        assertEquals("// Run this by hand only: it is a live price search and counts against the live limits",
                lines.get(0));
    }
}
