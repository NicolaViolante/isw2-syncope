package it.uniroma2.control;

import it.uniroma2.entity.CorrelationRow;
import it.uniroma2.entity.FlipBucket;
import it.uniroma2.entity.SizeBucket;
import it.uniroma2.entity.TextTable;
import it.uniroma2.entity.WhatIfCounts;
import it.uniroma2.entity.WhatIfResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Milestone 3: le tabelle del resoconto della what-if analysis. Il primo risultato è il BClassifier (analisi
 * richiesta dalla specifica); gli altri sono i controlli, riportati in fondo come esperimento a parte insieme alle
 * righe che cambiano predizione.
 *
 * <p>Le tre misure si calcolano in due modi:
 * <ul>
 *   <li>come nell'esempio del prof (principale): in totale = buggy reali di B+ − buggy predette in B; in proporzione
 *       = in totale / buggy reali di A; tra le prevenibili = in totale / buggy reali di B+;</li>
 *   <li>come Valentina (seconda lettura): solo predette, cioè predette in B+ − predette in B, diviso le predette in A
 *       e in B+. Confronta il modello con sé stesso, quindi isola l'effetto di NSmells dall'errore del modello.</li>
 * </ul>
 */
public final class WhatIfReport {

    private static final Locale IT = Locale.ITALY;
    private static final String[] DATASETS = {WhatIfDatasets.A, WhatIfDatasets.B_PLUS, WhatIfDatasets.B,
            WhatIfDatasets.C};

    private WhatIfReport() {
    }

    /**
     * Prima l'analisi richiesta dalla specifica, solo con il BClassifier (il primo risultato); in fondo, come
     * esperimento a parte, i controlli (gli altri risultati) e le righe che cambiano predizione.
     */
    public static List<TextTable> tables(List<WhatIfResult> results, List<CorrelationRow> correlations,
                                         List<SizeBucket> sizes) {
        WhatIfResult main = results.get(0);
        List<TextTable> tables = new ArrayList<>();
        tables.add(datasets(main));
        tables.add(slide14(main));
        tables.add(accuracy(List.of(main)));
        tables.add(prevented(List.of(main)));
        tables.add(correlations(correlations));
        tables.add(means(correlations));
        tables.add(bySize(sizes));
        List<WhatIfResult> controls = results.subList(1, results.size());
        for (WhatIfResult control : controls) {
            tables.add(extra(slide14(control)));
        }
        tables.add(extra(accuracy(results)));
        tables.add(extra(prevented(results)));
        for (WhatIfResult result : results) {
            tables.add(extra(flips(result)));
        }
        return tables;
    }

    /** Le tabelle dell'esperimento a parte, con il titolo che lo dice. */
    private static TextTable extra(TextTable table) {
        return new TextTable("Esperimento a parte – " + table.title(), table.header(), table.rows(), table.note());
    }

    static TextTable datasets(WhatIfResult result) {
        List<List<String>> rows = new ArrayList<>();
        for (String name : DATASETS) {
            WhatIfCounts c = result.get(name);
            rows.add(List.of(name, integer(c.rows()), integer(c.actualBuggy()),
                    percent((double) c.actualBuggy() / c.rows())));
        }
        return new TextTable("I quattro dataset", List.of("Dataset", "Righe", "Buggy reali", "% buggy"), rows,
                "A = dataset della Milestone 1; B+ = righe con NSmells > 0; C = righe con NSmells = 0; B = B+ con "
                        + "NSmells = 0 (stesse righe ed etichette di B+).");
    }

    static TextTable slide14(WhatIfResult result) {
        List<String> header = new ArrayList<>(List.of(""));
        List<String> actual = new ArrayList<>(List.of("Buggy reali (actual)"));
        List<String> predicted = new ArrayList<>(List.of("Buggy predette (expected)"));
        List<String> tp = new ArrayList<>(List.of("di cui giuste (TP)"));
        List<String> fp = new ArrayList<>(List.of("di cui sbagliate (FP)"));
        List<String> fn = new ArrayList<>(List.of("Buggy non predette (FN)"));
        List<String> tn = new ArrayList<>(List.of("Non buggy predette non buggy (TN)"));
        for (String name : DATASETS) {
            WhatIfCounts c = result.get(name);
            header.add(name);
            actual.add(integer(c.actualBuggy()));
            predicted.add(integer(c.predictedBuggy()));
            tp.add(integer(c.tp()));
            fp.add(integer(c.fp()));
            fn.add(integer(c.fn()));
            tn.add(integer(c.tn()));
        }
        return new TextTable("Tabella della what-if (come la slide 14) – " + result.label(), header,
                List.of(actual, predicted, tp, fp, fn, tn),
                "Modello addestrato una sola volta su tutto A. Le righe da TP a TN sono la matrice di confusione "
                        + "(TP + FP = predette, TP + FN = reali). In B le etichette reali sono quelle di B+: conta il "
                        + "numero di predette. Controllo: predette(A) = predette(B+) + predette(C).");
    }

    static TextTable accuracy(List<WhatIfResult> results) {
        List<List<String>> rows = new ArrayList<>();
        for (WhatIfResult result : results) {
            WhatIfCounts c = result.get(WhatIfDatasets.A);
            rows.add(List.of(result.label(), integer(c.actualBuggy()), integer(c.predictedBuggy()),
                    decimal((double) c.predictedBuggy() / c.actualBuggy(), "%.2f"), decimal(precision(c), "%.3f"),
                    decimal(recall(c), "%.3f"), decimal(kappa(c), "%.3f"), integer(c.fp()), integer(c.fn())));
        }
        return new TextTable("Il BClassifier è accurato? Predizione di A su A",
                List.of("Classificatore", "Buggy reali", "Predette", "Predette / reali", "Precision", "Recall",
                        "Kappa", "FP", "FN"), rows,
                "A su A misura righe già viste nell'addestramento: è ottimista per costruzione. La stima onesta "
                        + "dell'accuratezza è quella sul test della Milestone 2 (10x10: RandomForest + SMOTE Kappa "
                        + "0,686, Precision 0,715, Recall 0,724, predette / reali 1,01).");
    }

    static TextTable prevented(List<WhatIfResult> results) {
        List<List<String>> rows = new ArrayList<>();
        for (WhatIfResult result : results) {
            WhatIfCounts a = result.get(WhatIfDatasets.A);
            WhatIfCounts bPlus = result.get(WhatIfDatasets.B_PLUS);
            WhatIfCounts b = result.get(WhatIfDatasets.B);
            int prof = bPlus.actualBuggy() - b.predictedBuggy();
            rows.add(List.of(result.label(), "prof (reali B+ − predette B)", integer(prof),
                    percent((double) prof / a.actualBuggy()), percent((double) prof / bPlus.actualBuggy())));
            int vale = bPlus.predictedBuggy() - b.predictedBuggy();
            rows.add(List.of(result.label(), "Valentina (predette B+ − predette B)", integer(vale),
                    percent((double) vale / a.predictedBuggy()), percent((double) vale / bPlus.predictedBuggy())));
        }
        return new TextTable("Quante classi buggy si sarebbero evitate con zero smell?",
                List.of("Classificatore", "Formula", "In totale", "In proporzione", "Tra le prevenibili"), rows,
                "In proporzione: diviso le buggy di A (reali per il prof, predette per Valentina). Tra le "
                        + "prevenibili: diviso le buggy di B+ (reali o predette). La formula del prof è la "
                        + "principale.");
    }

    static TextTable flips(WhatIfResult result) {
        List<List<String>> rows = new ArrayList<>();
        int[] total = new int[6];
        for (FlipBucket f : result.buckets()) {
            rows.add(flipRow(f.smells(), f.rows(), f.actualBuggy(), f.predictedBPlus(), f.predictedB(), f.yesToNo(),
                    f.noToYes()));
            int[] v = {f.rows(), f.actualBuggy(), f.predictedBPlus(), f.predictedB(), f.yesToNo(), f.noToYes()};
            for (int i = 0; i < v.length; i++) {
                total[i] += v[i];
            }
        }
        rows.add(flipRow("tutte (B+)", total[0], total[1], total[2], total[3], total[4], total[5]));
        return new TextTable("Righe di B+ che cambiano predizione – " + result.label(),
                List.of("NSmells", "Righe", "Buggy reali", "Predette in B+", "Predette in B", "Da buggy a non buggy",
                        "Da non buggy a buggy", "% evitate tra le predette"), rows,
                "Da buggy a non buggy: righe predette buggy con i loro smell e non buggy con NSmells = 0 (i bug che "
                        + "la what-if considera evitati). La differenza tra le due colonne di cambio è predette B+ − "
                        + "predette B.");
    }

    private static List<String> flipRow(String label, int rows, int actual, int inBPlus, int inB, int yesToNo,
                                        int noToYes) {
        return List.of(label, integer(rows), integer(actual), integer(inBPlus), integer(inB), integer(yesToNo),
                integer(noToYes), inBPlus == 0 ? "n.d." : percent((double) (inBPlus - inB) / inBPlus));
    }

    static TextTable correlations(List<CorrelationRow> correlations) {
        List<List<String>> rows = new ArrayList<>();
        for (CorrelationRow r : correlations) {
            boolean self = r.feature().equals(WekaDatasetFactory.SMELLS_ATTRIBUTE);
            rows.add(List.of(r.feature(), self ? "–" : corr(r.spearmanSmells(), r.pSpearmanSmells()),
                    corr(r.spearmanBuggy(), r.pSpearmanBuggy())));
        }
        return new TextTable("Correlazioni di Spearman con NSmells e con la difettosità (dataset A)",
                List.of("Feature", "Con NSmells", "Con Bugginess"), rows,
                "Correlazione di Spearman (sui ranghi). * = significativa (p < 0,05, test a due code). Con 15.430 "
                        + "righe anche correlazioni piccole sono significative: la forza (effect size) va letta "
                        + "insieme "
                        + "all'asterisco. Pearson è nel CSV SYNCOPE_m3_correlations.csv.");
    }

    static TextTable means(List<CorrelationRow> correlations) {
        List<List<String>> rows = new ArrayList<>();
        for (CorrelationRow r : correlations) {
            rows.add(List.of(r.feature(), decimal(r.meanA(), "%.2f"), decimal(r.meanBPlus(), "%.2f"),
                    decimal(r.meanB(), "%.2f"), decimal(r.meanC(), "%.2f"),
                    r.meanC() == 0 ? "n.d." : decimal(r.meanBPlus() / r.meanC(), "%.2f")));
        }
        return new TextTable("Medie delle feature in A, B+, B e C",
                List.of("Feature", "Media A", "Media B+", "Media B", "Media C", "B+ / C"), rows,
                "Valori originali, senza log. B è B+ con NSmells = 0: le medie coincidono con B+ tranne "
                        + "NSmells.");
    }

    static TextTable bySize(List<SizeBucket> sizes) {
        List<List<String>> rows = new ArrayList<>();
        int bigWithout = 0;
        int bigWith = 0;
        for (SizeBucket s : sizes) {
            rows.add(List.of(s.loc(), integer(s.rowsWithoutSmells()),
                    rate(s.buggyWithoutSmells(), s.rowsWithoutSmells()), integer(s.rowsWithSmells()),
                    rate(s.buggyWithSmells(), s.rowsWithSmells())));
            if (s.loc().startsWith("200") || s.loc().startsWith("≥")) {
                bigWithout += s.rowsWithoutSmells();
                bigWith += s.rowsWithSmells();
            }
        }
        return new TextTable("Difettosità a parità di dimensione (fasce di LOC)",
                List.of("LOC", "Righe senza smell (C)", "% buggy senza smell", "Righe con smell (B+)",
                        "% buggy con smell"), rows,
                "A parità di LOC si confronta la difettosità con e senza smell. Classi con almeno 200 LOC: " + integer(
                        bigWithout) + " senza smell nei dati (C), " + integer(bigWith) + " con smell (B+), che in B "
                        + "diventano classi grandi con zero smell.");
    }

    private static String rate(int buggy, int rows) {
        return rows == 0 ? "n.d." : percent((double) buggy / rows);
    }

    private static double precision(WhatIfCounts c) {
        return c.tp() + c.fp() == 0 ? Double.NaN : (double) c.tp() / (c.tp() + c.fp());
    }

    private static double recall(WhatIfCounts c) {
        return c.tp() + c.fn() == 0 ? Double.NaN : (double) c.tp() / (c.tp() + c.fn());
    }

    /** Kappa di Cohen dalla matrice di confusione. */
    static double kappa(WhatIfCounts c) {
        double n = c.rows();
        double observed = (c.tp() + c.tn()) / n;
        double expected = ((double) (c.tp() + c.fp()) * (c.tp() + c.fn())
                + (double) (c.fn() + c.tn()) * (c.fp() + c.tn())) / (n * n);
        return expected == 1 ? Double.NaN : (observed - expected) / (1 - expected);
    }

    private static String corr(double r, double p) {
        return Double.isNaN(r) ? "n.d." : decimal(r, "%.2f") + (p < 0.05 ? "*" : "");
    }

    private static String integer(int value) {
        return String.format(IT, "%,d", value);
    }

    private static String percent(double value) {
        return String.format(IT, "%.1f%%", 100 * value);
    }

    private static String decimal(double value, String pattern) {
        return Double.isNaN(value) ? "n.d." : String.format(IT, pattern, value);
    }
}