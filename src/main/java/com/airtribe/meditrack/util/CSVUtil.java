package com.airtribe.meditrack.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Minimal CSV I/O. Validator forbids commas inside fields. */
public final class CSVUtil {
    private CSVUtil() { }

    public static void write(Path file, List<String[]> rows) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            for (String[] row : rows) {
                out.write(String.join(",", row));
                out.newLine();
            }
        }
    }

    public static List<String[]> read(Path file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) return rows;
        try (BufferedReader in = Files.newBufferedReader(file)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.isBlank()) rows.add(line.split(",", -1));
            }
        }
        return rows;
    }
}
