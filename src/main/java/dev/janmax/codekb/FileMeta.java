package dev.janmax.codekb;

public class FileMeta {
    public String repo;
    public String path;
    public String extension;
    public long sizeBytes;
    public String language;   // very simple heuristic
    public String kind;       // code / doc / config / other

    public FileMeta() {}
    public FileMeta(String repo, String path, String extension, long sizeBytes, String language, String kind) {
        this.repo = repo;
        this.path = path;
        this.extension = extension;
        this.sizeBytes = sizeBytes;
        this.language = language;
        this.kind = kind;
    }
}
