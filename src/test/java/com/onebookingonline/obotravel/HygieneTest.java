package com.onebookingonline.obotravel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class HygieneTest {
    private static final Path ROOT = Path.of("").toAbsolutePath();
    private static final char EN_DASH = (char) 0x2013;
    private static final char EM_DASH = (char) 0x2014;
    private static final Pattern EMOJI = Pattern.compile("[\\x{1F000}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{FE0F}]");

    private static List<Path> repoFiles() throws IOException {
        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(ROOT)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> {
                        Path rel = ROOT.relativize(p);
                        String first = rel.getName(0).toString();
                        return !first.equals(".git") && !first.equals("target");
                    })
                    .forEach(files::add);
        }
        return files;
    }

    private static String read(Path p) throws IOException {
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    @Test
    void requiredFiles() throws IOException {
        for (String name : List.of("README.md", "LICENSE", "SECURITY.md", "CHANGELOG.md", ".gitignore", "pom.xml",
                ".github/workflows/tests.yml")) {
            assertTrue(Files.isRegularFile(ROOT.resolve(name)), "missing " + name);
        }
        String license = read(ROOT.resolve("LICENSE"));
        assertTrue(license.startsWith("MIT License"));
        assertTrue(license.contains("Copyright (c) 2026 OneBookingOnline.com"));
    }

    @Test
    void noLongDashesOrEmoji() throws IOException {
        List<Path> files = repoFiles();
        assertTrue(files.size() > 40, "the walk found the repository");
        for (Path file : files) {
            String text = read(file);
            assertFalse(text.indexOf(EN_DASH) >= 0 || text.indexOf(EM_DASH) >= 0,
                    () -> file + " contains an en or em dash");
            assertFalse(EMOJI.matcher(text).find(), () -> file + " contains an emoji");
        }
    }

    @Test
    void nothingSleepsInTheLibraryOrTheExamples() throws IOException {
        int checked = 0;
        for (Path file : repoFiles()) {
            String rel = ROOT.relativize(file).toString().replace('\\', '/');
            if (!rel.endsWith(".java") || !(rel.startsWith("src/main/") || rel.startsWith("src/examples/"))) {
                continue;
            }
            checked++;
            assertFalse(read(file).contains("Thread.sleep"), () -> rel + " sleeps");
        }
        assertTrue(checked > 30, "only " + checked + " files checked");
    }

    @Test
    void readmeLinksTheSiteAtMostThreeTimes() throws IOException {
        String readme = read(ROOT.resolve("README.md"));
        int count = readme.split("onebookingonline\\.com", -1).length - 1;
        assertTrue(count <= 3, "README names the site " + count + " times, at most 3");
    }

    @Test
    void theWorkflowRunsOnPushAndPullRequestOnly() throws IOException {
        String wf = read(ROOT.resolve(".github/workflows/tests.yml"));
        assertFalse(wf.contains("schedule"), "the workflow has a schedule");
        assertFalse(wf.contains("cron"), "the workflow has a cron line");
        for (String want : List.of("push:", "pull_request:", "contents: read", "actions/checkout@v5",
                "maven:3.9-eclipse-temurin-17", "maven:3.9-eclipse-temurin-21", "mvn -B -ntp verify")) {
            assertTrue(wf.contains(want), "the workflow lacks " + want);
        }
    }

    @Test
    void oneRuntimeDependency() throws IOException {
        String pom = read(ROOT.resolve("pom.xml"));
        int dependencies = pom.split("<dependency>", -1).length - 1;
        assertEquals(2, dependencies, "jackson-databind and, for tests, junit-jupiter");
        assertFalse(pom.contains("distributionManagement"));
    }
}
