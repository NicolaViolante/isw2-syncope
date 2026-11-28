package it.uniroma2.entity;

import java.util.List;

/**
 * Una tabella del resoconto dei risultati: un titolo, l'intestazione, le righe e una nota facoltativa sotto.
 *
 * @param note testo sotto la tabella; vuoto se non serve
 */
public record TextTable(String title, List<String> header, List<List<String>> rows, String note) {

    public TextTable {
        header = List.copyOf(header);
        rows = rows.stream().map(List::copyOf).toList();
    }
}