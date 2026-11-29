package it.uniroma2.main;

import it.uniroma2.boundary.CsvReader;
import it.uniroma2.boundary.ReportWriter;
import it.uniroma2.boundary.WekaDataWriter;
import it.uniroma2.boundary.WhatIfCsvWriter;
import it.uniroma2.control.CorrelationCalculator;
import it.uniroma2.control.SizeStratifier;
import it.uniroma2.control.WekaDatasetFactory;
import it.uniroma2.control.WhatIfAnalysis;
import it.uniroma2.control.WhatIfDatasets;
import it.uniroma2.control.WhatIfReport;
import it.uniroma2.entity.BalancingKind;
import it.uniroma2.entity.ClassifierKind;
import it.uniroma2.entity.CorrelationRow;
import it.uniroma2.entity.Dataset;
import it.uniroma2.entity.FeatureSelectionKind;
import it.uniroma2.entity.Recipe;
import it.uniroma2.entity.SizeBucket;
import it.uniroma2.entity.TextTable;
import it.uniroma2.entity.WhatIfResult;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Milestone 3 – What-if analysis: quante classi buggy si sarebbero evitate con zero smell?
 *
 * <ol>
 *   <li>A: il dataset della Milestone 1, preparato come nella Milestone 2 (stesse colonne, log10);</li>
 *   <li>B+ (NSmells &gt; 0), C (NSmells = 0) e B (B+ con NSmells = 0), salvati anche in ARFF per ripetere l'analisi
 *       nell'Explorer di Weka ("Supply test set", come mostrato dal prof);</li>
 *   <li>BClassifier (RandomForest + SMOTE, il migliore della Milestone 2) addestrato su tutto A, predizione di A, B+, B
 *       e C; lo stesso per il controllo, RandomForest senza filtri;</li>
 *   <li>tabella come la slide 14, accuratezza su A, le tre misure (formula del prof e di Valentina), correlazioni,
 *       medie e difettosità a parità di dimensione; in fondo, come esperimento a parte, il controllo e le righe che
 *       cambiano predizione.</li>
 * </ol>
 *
 * <p>Input: data/SYNCOPE_dataset.csv. Output in output/: SYNCOPE_m3_counts.csv, SYNCOPE_m3_flips.csv,
 * SYNCOPE_m3_correlations.csv, SYNCOPE_m3_report.md e i quattro ARFF in output/whatif/.
 */
public final class RunWhatIf {

    private static final Logger LOGGER = Logger.getLogger(RunWhatIf.class.getName());
    private static final String PROJ_NAME = "SYNCOPE";
    private static final List<Recipe> CLASSIFIERS = List.of(
            new Recipe(FeatureSelectionKind.NONE, BalancingKind.SMOTE),
            new Recipe(FeatureSelectionKind.NONE, BalancingKind.NONE));

    private RunWhatIf() {
    }

    public static void main(String[] args) throws Exception {
        Dataset dataset = CsvReader.readDataset(Path.of("data", PROJ_NAME + "_dataset.csv"));
        WhatIfDatasets.Partition data = WhatIfDatasets.build(WekaDatasetFactory.create(dataset, PROJ_NAME));
        Path arffFolder = Path.of("output", "whatif");
        WekaDataWriter.writeArff(data.a(), arffFolder.resolve(PROJ_NAME + "_A.arff"));
        WekaDataWriter.writeArff(data.bPlus(), arffFolder.resolve(PROJ_NAME + "_Bplus.arff"));
        WekaDataWriter.writeArff(data.b(), arffFolder.resolve(PROJ_NAME + "_B.arff"));
        WekaDataWriter.writeArff(data.c(), arffFolder.resolve(PROJ_NAME + "_C.arff"));

        List<WhatIfResult> results = new ArrayList<>();
        for (Recipe recipe : CLASSIFIERS) {
            long start = System.currentTimeMillis();
            WhatIfResult result = WhatIfAnalysis.run(ClassifierKind.RANDOM_FOREST, recipe, data);
            results.add(result);
            long seconds = (System.currentTimeMillis() - start) / 1000;
            LOGGER.info(() -> "What-if con " + result.label() + ": " + result.counts() + " in " + seconds + " s");
        }
        List<CorrelationRow> correlations = CorrelationCalculator.compute(dataset);
        List<SizeBucket> sizes = SizeStratifier.byLoc(dataset);

        WhatIfCsvWriter.writeCounts(results, Path.of("output", PROJ_NAME + "_m3_counts.csv"));
        WhatIfCsvWriter.writeFlips(results, Path.of("output", PROJ_NAME + "_m3_flips.csv"));
        WhatIfCsvWriter.writeCorrelations(correlations, Path.of("output", PROJ_NAME + "_m3_correlations.csv"));
        List<TextTable> tables = WhatIfReport.tables(results, correlations, sizes);
        String report = ReportWriter.render("What-if analysis – Milestone 3 – " + PROJ_NAME, List.of(
                "BClassifier: " + results.get(0).label() + " (il migliore della Milestone 2), addestrato su tutto A. "
                        + "Controllo: " + results.get(1).label() + ".",
                "Ricette: feature selection + balancing (none = nessun filtro)."), tables);
        Path out = Path.of("output", PROJ_NAME + "_m3_report.md");
        ReportWriter.write(report, out);
        LOGGER.info(() -> "\n" + report);
        LOGGER.info(() -> "Scritti i CSV, " + out + " e gli ARFF in " + arffFolder);
    }
}