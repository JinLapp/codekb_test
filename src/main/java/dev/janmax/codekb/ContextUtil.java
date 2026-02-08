package dev.janmax.codekb;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ContextUtil {

    public static String readContext(Path file, int centerLine1Based, int radius) {
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

            int center = Math.max(1, centerLine1Based);
            int start = Math.max(1, center - radius);
            int end = Math.min(lines.size(), center + radius);

            StringBuilder sb = new StringBuilder();
            sb.append("FILE: ").append(file).append("\n");
            sb.append("LINES ").append(start).append("-").append(end).append("\n");

            for (int i = start; i <= end; i++) {
                sb.append(String.format("%5d | %s%n", i, lines.get(i - 1)));
            }

            return sb.toString();
        } catch (Exception e) {
            return "FILE: " + file + "\n(Unable to read context: " + e.getMessage() + ")\n";
        }
    }
}
