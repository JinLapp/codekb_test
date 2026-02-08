package dev.janmax.codekb;

import org.eclipse.jgit.api.Git;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;

@RestController
public class CloneController {

    @GetMapping("/clone")
    public String cloneRepo(@RequestParam String url) throws Exception {
        String reposDir = System.getenv().getOrDefault("CODEKB_REPOS",
                System.getProperty("user.home") + "/codekb_test/repos");

        // very simple target folder naming
        String name = url.replaceAll(".*/", "").replaceAll("\\.git$", "");
        Path target = Path.of(reposDir, name);

        if (Files.exists(target)) {
            return "Already exists: " + target;
        }

        Files.createDirectories(target.getParent());

        try (Git git = Git.cloneRepository()
                .setURI(url)
                .setDirectory(target.toFile())
                .setCloneAllBranches(false)
                .call()) {
            return "Cloned to: " + target;
        }
    }
}
