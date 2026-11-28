package it.uniroma2.boundary;

import it.uniroma2.entity.TextTable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Scrive le tabelle del resoconto in Markdown, con le colonne allineate: si leggono sia nel file di testo sia
 * nell'anteprima Markdown di IntelliJ.
 */
public final class ReportWriter {

    private ReportWriter() {
    }

    public static String render(String title, List<String> intro, List<TextTable> tables) {
        StringBuilder out = new StringBuilder("# ").append(title).append("\n\n");
        for (String line : intro) {
            out.append(line).append("\n\n");
        }
        for (TextTable table : tables) {
            out.append(renderTable(table)).append('\n');
        }
        return out.toString();
    }

    public static void write(String text, Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }

    static String renderTable(TextTable table) {
        int columns = table.header().size();
        int[] width = new int[columns];
        for (int c = 0; c < columns; c++) {
            width[c] = table.header().get(c).length();
            for (List<String> row : table.rows()) {
                width[c] = Math.max(width[c], row.get(c).length());
            }
        }
        StringBuilder out = new StringBuilder("## ").append(table.title()).append("\n\n");
        appendRow(out, table.header(), width);
        out.append('|');
        for (int c = 0; c < columns; c++) {
            out.append(c == 0 ? ":" : "").append("-".repeat(width[c] + (c == 0 ? 1 : 2))).append('|');
        }
        out.append('\n');
        for (List<String> row : table.rows()) {
            appendRow(out, row, width);
        }
        if (!table.note().isEmpty()) {
            out.append('\n').append(table.note()).append('\n');
        }
        return out.toString();
    }

    private static void appendRow(StringBuilder out, List<String> cells, int[] width) {
        out.append('|');
        for (int c = 0; c < cells.size(); c++) {
            out.append(' ').append(cells.get(c)).append(" ".repeat(width[c] - cells.get(c).length())).append(" |");
        }
        out.append('\n');
    }
}