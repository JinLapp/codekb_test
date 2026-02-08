package dev.janmax.codekb;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

@RestController
public class ScanController {

    private final ObjectMapper om = new ObjectMapper();

    @GetMapping("/scan")
    public String scanRepo(@RequestParam String repo) throws Exception {
        String baseRepos = System.getenv().getOrDefault("CODEKB_REPOS",
                System.getProperty("user.home") + "/codekb_test/repos");
        String dbDir = System.getenv().getOrDefault("CODEKB_DB",
                System.getProperty("user.home") + "/codekb_test/db");

        Path repoPath = Path.of(baseRepos, repo).normalize();
        if (!Files.exists(repoPath) || !Files.isDirectory(repoPath)) {
            return "Repo not found: " + repoPath;
        }

        List<FileMeta> out = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(repoPath)) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> !p.toString().contains(File.separator + ".git" + File.separator))
                 .forEach(p -> {
                     try {
                         String rel = repoPath.relativize(p).toString();
                         String ext = getExt(rel);
                         long size = Files.size(p);
                         String lang = detectLanguage(ext);
                         String kind = detectKind(ext, rel);
                         out.add(new FileMeta(repo, rel, ext, size, lang, kind));
                     } catch (Exception ignored) {}
                 });
        }

        Files.createDirectories(Path.of(dbDir));
        Path outFile = Path.of(dbDir, "inventory_" + repo + ".json");
        om.writerWithDefaultPrettyPrinter().writeValue(outFile.toFile(), out);

        return "Scanned " + out.size() + " files. Wrote: " + outFile;
    }

    private static String getExt(String path) {
        int i = path.lastIndexOf('.');
        return (i >= 0) ? path.substring(i + 1).toLowerCase(Locale.ROOT) : "";
    }

    private static String detectLanguage(String ext) {
        return switch (ext) {
            case "java" -> "java";
            case "kt" -> "kotlin";
            case "py" -> "python";
            case "js" -> "javascript";
            case "ts" -> "typescript";
            case "go" -> "go";
            case "rs" -> "rust";
            case "c", "h" -> "c";
            case "cpp", "hpp", "cc" -> "cpp";
            case "cs" -> "csharp";
            case "md" -> "markdown";
            case "yml", "yaml" -> "yaml";
            case "json" -> "json";
            case "xml" -> "xml";
            default -> "";
        };
    }

    private static String detectKind(String ext, String relPath) {
        String p = relPath.toLowerCase(Locale.ROOT);
        if (p.endsWith("dockerfile") || ext.equals("yml") || ext.equals("yaml") || ext.equals("json") || ext.equals("xml") || ext.equals("properties"))
            return "config";
        if (ext.equals("md") || ext.equals("adoc") || ext.equals("txt"))
            return "doc";
        if (!detectLanguage(ext).isEmpty() && !ext.equals("md"))
            return "code";
        return "other";
    }
}
