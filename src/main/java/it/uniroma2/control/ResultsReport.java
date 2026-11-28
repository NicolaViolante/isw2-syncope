package it.uniroma2.control;

import it.uniroma2.entity.ClassifierKind;
import it.uniroma2.entity.ConfigurationSummary;
import it.uniroma2.entity.EvaluationPhase;
import it.uniroma2.entity.Metric;
import it.uniroma2.entity.MetricSummary;
import it.uniroma2.entity.Recipe;
import it.uniroma2.entity.RunResult;
import it.uniroma2.entity.TextTable;
import it.uniroma2.entity.ValidationKind;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Costruisce le tabelle del resoconto della Milestone 2 a partire dalle run già scritte su CSV, senza rifare
 * l'esperimento: scelte e campioni del validation, il migliore per maggioranza, le metriche sul validation e sul
 * test, i confronti 2 e 3, le classifiche per metrica e le matrici di confusione.
 *
 * <p>Nella 10×10 i valori sono la media ± la deviazione standard delle run; nell'Ordered Holdout c'è una sola run per
 * configurazione e si riporta il suo valore. Le matrici di confusione della 10×10 sono la somma delle 100 run.
 */
public final class ResultsReport {

    private static final Locale IT = Locale.ITALY;
    private static final String NOT_DEFINED = "n.d.";
    private static final String STD_NOTE = " Nella 10x10: media ± deviazione standard delle run sul test (quanto "
            + "variano da una split all'altra, non l'incertezza della media).";

    private ResultsReport() {
    }

    /** Tutte le tabelle per una validazione, nell'ordine in cui si leggono. */
    public static List<TextTable> forValidation(List<RunResult> runs, ValidationKind validation) {
        List<RunResult> selected = runs.stream().filter(r -> r.validation() == validation).toList();
        List<TextTable> tables = new ArrayList<>();
        tables.add(choices(selected, validation));
        tables.add(best(selected, validation));
        tables.add(metrics(selected, validation, EvaluationPhase.VALIDATION));
        tables.add(metrics(selected, validation, EvaluationPhase.TEST));
        tables.add(kappaByRecipe(selected, validation));
        for (Metric metric : Metric.values()) {
            tables.add(ranking(selected, validation, metric));
        }
        tables.add(confusion(selected, validation));
        return tables;
    }

    /** La baseline di RunBaseline: ZeroR e RandomForest senza filtri, con le due validazioni. */
    public static TextTable baseline(List<RunResult> runs) {
        List<List<String>> rows = new ArrayList<>();
        for (ValidationKind validation : ValidationKind.values()) {
            for (ClassifierKind kind : List.of(ClassifierKind.ZERO_R, ClassifierKind.RANDOM_FOREST)) {
                List<RunResult> selected = runs.stream()
                        .filter(r -> r.validation() == validation && r.classifier() == kind).toList();
                if (!selected.isEmpty()) {
                    rows.add(metricRow(validation.label() + " · " + kind.label(), selected, validation));
                }
            }
        }
        return new TextTable("Baseline (RunBaseline)", metricHeader("Validazione · classificatore"), rows,
                "Controllo della Fase 2: coincide con ZeroR e RandomForest none+none dell'esperimento. n.d.: "
                        + "Precision e F1 non definite (il modello non predice mai \"yes\")." + STD_NOTE);
    }

    /** Scelte del validation per classificatore e ricetta, e campioni: "scelta / campione". */
    static TextTable choices(List<RunResult> runs, ValidationKind validation) {
        List<String> header = new ArrayList<>(List.of("Classificatore"));
        Recipe.all().forEach(recipe -> header.add(recipe.label()));
        List<List<String>> rows = new ArrayList<>();
        int splits = 0;
        for (ClassifierKind kind : ClassifierKind.competitors()) {
            List<String> row = new ArrayList<>(List.of(kind.label()));
            for (Recipe recipe : Recipe.all()) {
                List<RunResult> config = test(runs, r -> r.classifier() == kind && r.recipe().equals(recipe));
                splits = Math.max(splits, config.size());
                row.add(count(config, RunResult::chosen) + " / " + count(config, RunResult::champion));
            }
            rows.add(row);
        }
        return new TextTable("Scelte sul validation (" + validation.label() + ")", header, rows,
                "Scelta / campione: in quante split su " + splits + " la ricetta è stata scelta per quel "
                        + "classificatore (Kappa → AUC → semplicità) e in quante è diventata il campione della split. "
                        + "Ogni riga somma a " + splits + " nelle scelte; tutta la tabella somma a " + splits
                        + " nei campioni.");
    }

    /** Il migliore per maggioranza (risultato principale) e il controllo: le versioni scelte split per split. */
    static TextTable best(List<RunResult> runs, ValidationKind validation) {
        List<ConfigurationSummary> summaries = ResultsSummarizer.byConfiguration(runs);
        List<List<String>> rows = new ArrayList<>();
        ConfigurationSummary champion = ResultsSummarizer.mostChampion(summaries, validation);
        for (ClassifierKind kind : ClassifierKind.competitors()) {
            ConfigurationSummary best = ResultsSummarizer.mostChosen(summaries, validation, kind);
            boolean isChampion = best.classifier() == champion.classifier() && best.recipe().equals(champion.recipe());
            String label = kind.label() + " · " + best.recipe().label() + " (scelta " + best.timesChosen()
                    + (isChampion ? ", campione " + champion.timesChampion() + " ← CAMPIONE" : "") + ")";
            rows.add(metricRow(label, test(runs, r -> r.classifier() == kind && r.recipe().equals(best.recipe())),
                    validation));
        }
        if (!ResultsSummarizer.mostChosen(summaries, validation, champion.classifier()).recipe()
                .equals(champion.recipe())) {
            rows.add(metricRow("Campione: " + champion.classifier().label() + " · " + champion.recipe().label()
                            + " (campione " + champion.timesChampion() + ")",
                    test(runs, r -> r.classifier() == champion.classifier() && r.recipe().equals(champion.recipe())),
                    validation));
        }
        if (validation == ValidationKind.CROSS_VALIDATION_10X10) {
            for (ClassifierKind kind : ClassifierKind.competitors()) {
                rows.add(metricRow("Controllo: " + kind.label() + ", versioni scelte split per split",
                        test(runs, r -> r.classifier() == kind && r.chosen()), validation));
            }
            rows.add(metricRow("Controllo: campione split per split", test(runs, RunResult::champion), validation));
        }
        rows.add(metricRow("ZeroR", test(runs, r -> r.classifier() == ClassifierKind.ZERO_R), validation));
        return new TextTable("Il migliore per maggioranza, sul test (" + validation.label() + ")",
                metricHeader("Configurazione"), rows,
                "Il migliore di ogni classificatore è la ricetta scelta più spesso dal validation; il campione è la "
                        + "configurazione indicata più spesso come campione (segnata nella sua riga, o in una riga a "
                        + "parte se non coincide con il migliore del suo classificatore). Il controllo (solo 10x10: "
                        + "nell'80/20 c'è una sola split) è la media delle versioni scelte in ogni split (ricette "
                        + "diverse da split a split)." + STD_NOTE);
    }

    /** Tutte le metriche di tutte le configurazioni, sul validation o sul test. */
    static TextTable metrics(List<RunResult> runs, ValidationKind validation, EvaluationPhase phase) {
        List<List<String>> rows = new ArrayList<>();
        for (ClassifierKind kind : ClassifierKind.values()) {
            for (Recipe recipe : Recipe.all()) {
                List<RunResult> config = runs.stream().filter(r -> r.phase() == phase && r.classifier() == kind
                        && r.recipe().equals(recipe)).toList();
                if (!config.isEmpty()) {
                    String mark = count(config, RunResult::chosen) > 0 && validation
                            == ValidationKind.ORDERED_HOLDOUT_80_20 ? " ← scelta" : "";
                    String champ = count(config, RunResult::champion) > 0 && validation
                            == ValidationKind.ORDERED_HOLDOUT_80_20 ? " e campione" : "";
                    rows.add(metricRow(kind.label() + " · " + recipe.label() + mark + champ, config, validation));
                }
            }
        }
        String note = phase == EvaluationPhase.VALIDATION
                ? "Valori usati solo per scegliere (training interno → validation). ZeroR non è in gara e non si "
                + "misura sul validation."
                : "Modelli riaddestrati sull'intero training e misurati sul test, che non entra in nessuna scelta.";
        if (validation == ValidationKind.CROSS_VALIDATION_10X10) {
            note += STD_NOTE.replace("sul test", "sul " + phase.label());
        }
        return new TextTable("Tutte le configurazioni sul " + phase.label() + " (" + validation.label() + ")",
                metricHeader("Classificatore · ricetta"), rows, note);
    }

    /** Confronti 2 e 3: Kappa sul test per ricetta (righe) e classificatore (colonne). */
    static TextTable kappaByRecipe(List<RunResult> runs, ValidationKind validation) {
        List<String> header = new ArrayList<>(List.of("Ricetta"));
        for (ClassifierKind kind : ClassifierKind.competitors()) {
            header.add(kind.label());
        }
        List<List<String>> rows = new ArrayList<>();
        for (Recipe recipe : Recipe.all()) {
            List<String> row = new ArrayList<>(List.of(recipe.label()));
            for (ClassifierKind kind : ClassifierKind.competitors()) {
                row.add(value(ResultsSummarizer.summarize(test(runs, r -> r.classifier() == kind
                        && r.recipe().equals(recipe)), Metric.KAPPA), Metric.KAPPA, false));
            }
            rows.add(row);
        }
        return new TextTable("Confronti 2 e 3: Kappa sul test (" + validation.label() + ")", header, rows,
                "In colonna (stesso classificatore) l'effetto delle tecniche: confronto 2. In riga (stessa ricetta) "
                        + "il confronto tra classificatori: confronto 3. ZeroR: Kappa 0.");
    }

    /** Classifica delle 18 configurazioni per una metrica sul test, dalla migliore. */
    static TextTable ranking(List<RunResult> runs, ValidationKind validation, Metric metric) {
        record Entry(String name, MetricSummary summary) {
        }
        List<Entry> entries = new ArrayList<>();
        for (ClassifierKind kind : ClassifierKind.competitors()) {
            for (Recipe recipe : Recipe.all()) {
                entries.add(new Entry(kind.label() + " · " + recipe.label(), ResultsSummarizer.summarize(
                        test(runs, r -> r.classifier() == kind && r.recipe().equals(recipe)), metric)));
            }
        }
        entries.sort(Comparator.comparingDouble((Entry e) -> Double.isNaN(e.summary().mean())
                ? Double.NEGATIVE_INFINITY : e.summary().mean()).reversed());
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            rows.add(List.of(String.valueOf(i + 1), entries.get(i).name(),
                    value(entries.get(i).summary(), metric, validation == ValidationKind.CROSS_VALIDATION_10X10)));
        }
        MetricSummary zeroR = ResultsSummarizer.summarize(
                test(runs, r -> r.classifier() == ClassifierKind.ZERO_R), metric);
        return new TextTable("Classifica per " + metric.label() + " sul test (" + validation.label() + ")",
                List.of("#", "Classificatore · ricetta", metric.label()), rows,
                "ZeroR: " + value(zeroR, metric, false) + ".");
    }

    /** Matrici di confusione sul test: somma delle run nella 10×10, la run unica nell'80/20. */
    static TextTable confusion(List<RunResult> runs, ValidationKind validation) {
        List<List<String>> rows = new ArrayList<>();
        for (ClassifierKind kind : ClassifierKind.values()) {
            for (Recipe recipe : Recipe.all()) {
                List<RunResult> config = test(runs, r -> r.classifier() == kind && r.recipe().equals(recipe));
                if (config.isEmpty()) {
                    continue;
                }
                int tp = config.stream().mapToInt(r -> r.metrics().tp()).sum();
                int fp = config.stream().mapToInt(r -> r.metrics().fp()).sum();
                int tn = config.stream().mapToInt(r -> r.metrics().tn()).sum();
                int fn = config.stream().mapToInt(r -> r.metrics().fn()).sum();
                String ratio = tp + fn == 0 ? NOT_DEFINED : format("%.2f", (double) (tp + fp) / (tp + fn));
                rows.add(List.of(kind.label() + " · " + recipe.label(), String.valueOf(tp), String.valueOf(fp),
                        String.valueOf(tn), String.valueOf(fn), String.valueOf(tp + fp), ratio));
            }
        }
        String how = validation == ValidationKind.CROSS_VALIDATION_10X10
                ? "Somma delle 100 run sul test: ogni riga del dataset compare 10 volte (una per ripetizione)."
                : "La run unica sul test (release 1.2.3–1.2.6).";
        return new TextTable("Matrici di confusione sul test (" + validation.label() + ")",
                List.of("Classificatore · ricetta", "TP", "FP", "TN", "FN", "Predette buggy", "Predette / reali"),
                rows, how + " Predette / reali = (TP + FP) / (TP + FN): 1 vuol dire che il modello predice tante "
                + "buggy quante ce ne sono.");
    }

    private static List<String> metricHeader(String first) {
        List<String> header = new ArrayList<>(List.of(first));
        for (Metric metric : Metric.values()) {
            header.add(metric.label());
        }
        return header;
    }

    private static List<String> metricRow(String name, List<RunResult> runs, ValidationKind validation) {
        List<String> row = new ArrayList<>(List.of(name));
        boolean withStd = validation == ValidationKind.CROSS_VALIDATION_10X10 && runs.size() > 1;
        for (Metric metric : Metric.values()) {
            row.add(value(ResultsSummarizer.summarize(runs, metric), metric, withStd));
        }
        return row;
    }

    private static String value(MetricSummary summary, Metric metric, boolean withStd) {
        if (summary.runs() == 0) {
            return NOT_DEFINED;
        }
        // NPofB20 è salvato nel CSV con 2 decimali: mostrarne 1 arrotonderebbe due volte (44,348 → 44,35 → 44,4).
        String pattern = metric == Metric.NPOFB20 ? "%.2f" : "%.3f";
        String text = format(pattern, summary.mean());
        if (withStd) {
            text += " ± " + format(pattern, summary.std());
        }
        return metric == Metric.NPOFB20 ? text + "%" : text;
    }

    private static List<RunResult> test(List<RunResult> runs, Predicate<RunResult> filter) {
        return runs.stream().filter(r -> r.phase() == EvaluationPhase.TEST && filter.test(r)).toList();
    }

    private static long count(List<RunResult> runs, Predicate<RunResult> filter) {
        return runs.stream().filter(filter).count();
    }

    private static String format(String pattern, double value) {
        return String.format(IT, pattern, value);
    }
}
