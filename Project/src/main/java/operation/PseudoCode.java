package operation;

import java.util.List;
import java.util.Objects;

public final class PseudoCode {
    private final String title;
    private final List<String> lines;

    public PseudoCode(String title, List<String> lines) {
        this.title = Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(lines, "lines must not be null");
        this.lines = List.copyOf(lines);
    }

    public static PseudoCode of(String title, String... lines) {
        Objects.requireNonNull(lines, "lines must not be null");
        return new PseudoCode(title, List.of(lines));
    }

    public String getTitle() {
        return title;
    }

    public List<String> getLines() {
        return lines;
    }

    public String getLine(int index) {
        return lines.get(index);
    }

    public int size() {
        return lines.size();
    }
}