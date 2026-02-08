package dev.janmax.codekb;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@RestController
public class SearchController {

    @GetMapping("/search")
    public List<SearchHit> search(
            @RequestParam String repo,
            @RequestParam String q,
            @RequestParam(defaultValue = "30") int limit) throws Exception {

        String baseRepos = System.getenv().getOrDefault("CODEKB_REPOS",
                System.getProperty("user.home") + "/codekb_test/repos");
        Path repoPath = Path.of(baseRepos, repo).normalize();

        // rg --line-number --no-heading --hidden --glob '!.git/*' <query> <path>
        ProcessBuilder pb = new ProcessBuilder(
                "rg",
                "--line-number",
                "--no-heading",
                "--hidden",
                "--glob", "!.git/*",
                q,
                repoPath.toString()
        );
        pb.redirectErrorStream(true);
        Process p = pb.start();

        List<SearchHit> hits = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null && hits.size() < limit) {
                // format: file:line:match
                int p1 = line.indexOf(':');
                int p2 = (p1 >= 0) ? line.indexOf(':', p1 + 1) : -1;
                if (p1 > 0 && p2 > p1) {
                    String file = line.substring(0, p1);
                    int ln = Integer.parseInt(line.substring(p1 + 1, p2));
                    String txt = line.substring(p2 + 1).trim();
                    hits.add(new SearchHit(repo, file, ln, txt));
                }
            }
        }

        p.waitFor(); // 0 = found, 1 = no matches, 2 = error
        return hits;
    }
}
