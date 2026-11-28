package it.uniroma2.main;

import it.uniroma2.boundary.ReportWriter;
import it.uniroma2.boundary.ResultsCsvReader;
import it.uniroma2.control.ResultsReport;
import it.uniroma2.entity.RunResult;
import it.uniroma2.entity.TextTable;
import it.uniroma2.entity.ValidationKind;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Milestone 2 – Resoconto dei risultati in tabelle, letto dai CSV già scritti (non rifà l'esperimento).
 *
 * <p>Per ogni validazione: scelte e campioni del validation, il migliore per maggioranza con il controllo, tutte le
 * configurazioni sul validation e sul test, i confronti 2 e 3 (Kappa), la classifica per ogni metrica e le matrici di
 * confusione. In testa la baseline, se il suo CSV c'è.
 *
 * <p>Argomento opzionale: la cartella con i CSV (default results/milestone2, i risultati finali salvati nel
 * repository; con "output" legge quelli dell'ultima esecuzione). Output: output/SYNCOPE_m2_report.md, stampato anche
 * nel log.
 */
public final class ShowResults {

    private static final Logger LOGGER = Logger.getLogger(ShowResults.class.getName());
    private static final String PROJ_NAME = "SYNCOPE";

    private ShowResults() {
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args.length > 0 ? args[0] : "results/milestone2");
        Path runsFile = folder.resolve(PROJ_NAME + "_m2_runs.csv");
        List<RunResult> runs = ResultsCsvReader.readRuns(runsFile);

        List<TextTable> tables = new ArrayList<>();
        Path baselineFile = folder.resolve(PROJ_NAME + "_baseline_runs.csv");
        if (Files.exists(baselineFile)) {
            tables.add(ResultsReport.baseline(ResultsCsvReader.readRuns(baselineFile)));
        }
        for (ValidationKind validation : ValidationKind.values()) {
            tables.addAll(ResultsReport.forValidation(runs, validation));
        }

        String report = ReportWriter.render("Risultati Milestone 2 – " + PROJ_NAME, List.of(
                        "Letti " + runs.size() + " run da " + runsFile + ".",
                        "10x10-CV: media ± deviazione standard delle run. OrderedHoldout-80/20: una run per configurazione "
                                + "(training release 1.0.0–1.2.2, validation 1.2.0–1.2.2, test 1.2.3–1.2.6).",
                        "Ricette: feature selection + balancing (none = nessun filtro, CFS-backward, undersampling, SMOTE)."),
                tables);
        Path out = Path.of("output", PROJ_NAME + "_m2_report.md");
        ReportWriter.write(report, out);
        LOGGER.info(() -> "\n" + report);
        LOGGER.info(() -> "Resoconto scritto in " + out + " (" + tables.size() + " tabelle)");
    }
}