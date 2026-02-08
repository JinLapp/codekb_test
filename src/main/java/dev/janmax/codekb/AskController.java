package dev.janmax.codekb;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@RestController
public class AskController {

    private final SearchService searchService;
    private final AiChatService aiChatService;

    public AskController(SearchService searchService, AiChatService aiChatService) {
        this.searchService = searchService;
        this.aiChatService = aiChatService;
    }

    public static class AskSource {
        public String file;
        public int line;
        public String snippet;
        public AskSource() {}
        public AskSource(String file, int line, String snippet) {
            this.file = file; this.line = line; this.snippet = snippet;
        }
    }

    public static class AskResponse {
        public String answer;
        public List<AskSource> sources;
        public AskResponse() {}
        public AskResponse(String answer, List<AskSource> sources) {
            this.answer = answer; this.sources = sources;
        }
    }

    @GetMapping("/ask")
    public AskResponse ask(
            @RequestParam String repo,
            @RequestParam String q,
            @RequestParam(defaultValue = "8") int limit,
            @RequestParam(defaultValue = "20") int ctxLines
    ) throws Exception {

        String baseRepos = System.getenv().getOrDefault("CODEKB_REPOS",
                System.getProperty("user.home") + "/codekb_test/repos");
        Path repoPath = Path.of(baseRepos, repo).normalize();

        List<SearchHit> hits = searchService.rgSearch(repoPath, repo, q, limit);

        StringBuilder mergedContext = new StringBuilder();
        List<AskSource> sources = new ArrayList<>();

        for (SearchHit h : hits) {
            Path file = Path.of(h.file);
            if (!file.isAbsolute()) file = repoPath.resolve(h.file).normalize();

            String ctx = ContextUtil.readContext(file, h.line, ctxLines);
            mergedContext.append("\n---\n").append(ctx);

            sources.add(new AskSource(h.file, h.line, h.text));
        }

        String answer = aiChatService.answerFromContext(q, mergedContext.toString());
        return new AskResponse(answer, sources);
    }
}
