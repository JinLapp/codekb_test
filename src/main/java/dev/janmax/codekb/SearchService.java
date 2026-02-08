package dev.janmax.codekb;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService {

    public List<SearchHit> rgSearch(Path repoPath, String repo, String q, int limit) throws Exception {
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

        p.waitFor(); // 0 found, 1 no matches, 2 error
        return hits;
    }
}
