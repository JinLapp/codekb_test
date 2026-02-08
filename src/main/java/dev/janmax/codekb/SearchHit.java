package dev.janmax.codekb;

public class SearchHit {
    public String repo;
    public String file;
    public int line;
    public String text;

    public SearchHit() {}
    public SearchHit(String repo, String file, int line, String text) {
        this.repo = repo;
        this.file = file;
        this.line = line;
        this.text = text;
    }
}
