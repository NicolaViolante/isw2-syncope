package it.uniroma2.boundary;

import it.uniroma2.entity.CorrelationRow;
import it.uniroma2.entity.FlipBucket;
import it.uniroma2.entity.WhatIfCounts;
import it.uniroma2.entity.WhatIfResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Scrive i risultati della what-if analysis (Milestone 3) in CSV, con il punto come separatore decimale. */
public final class WhatIfCsvWriter {

    private WhatIfCsvWriter() {
    }

    public static void writeCounts(List<WhatIfResult> results, Path file) throws IOException {
        List<String> lines = new ArrayList<>(List.of(
                "Classifier,FeatureSelection,Balancing,Dataset,Rows,ActualBuggy,PredictedBuggy,TP,FP,TN,FN"));
        for (WhatIfResult r : results) {
            for (WhatIfCounts c : r.counts()) {
                lines.add(String.join(",", r.classifier().label(), r.recipe().featureSelection().label(),
                        r.recipe().balancing().label(), c.dataset(), String.valueOf(c.rows()),
                        String.valueOf(c.actualBuggy()), String.valueOf(c.predictedBuggy()), String.valueOf(c.tp()),
                        String.valueOf(c.fp()), String.valueOf(c.tn()), String.valueOf(c.fn())));
            }
        }
        write(lines, file);
    }

    public static void writeFlips(List<WhatIfResult> results, Path file) throws IOException {
        List<String> lines = new ArrayList<>(List.of(
                "Classifier,FeatureSelection,Balancing,NSmells,Rows,ActualBuggy,PredictedBPlus,PredictedB,YesToNo,"
                        + "NoToYes"));
        for (WhatIfResult r : results) {
            for (FlipBucket f : r.buckets()) {
                lines.add(String.join(",", r.classifier().label(), r.recipe().featureSelection().label(),
                        r.recipe().balancing().label(), f.smells(), String.valueOf(f.rows()),
                        String.valueOf(f.actualBuggy()), String.valueOf(f.predictedBPlus()),
                        String.valueOf(f.predictedB()), String.valueOf(f.yesToNo()), String.valueOf(f.noToYes())));
            }
        }
        write(lines, file);
    }

    public static void writeCorrelations(List<CorrelationRow> rows, Path file) throws IOException {
        List<String> lines = new ArrayList<>(List.of(
                "Feature,PearsonNSmells,pPearsonNSmells,SpearmanNSmells,pSpearmanNSmells,PearsonBugginess,"
                        + "pPearsonBugginess,SpearmanBugginess,pSpearmanBugginess,MeanA,MeanBPlus,MeanB,MeanC"));
        for (CorrelationRow r : rows) {
            lines.add(String.join(",", r.feature(), num(r.pearsonSmells()), num(r.pPearsonSmells()),
                    num(r.spearmanSmells()), num(r.pSpearmanSmells()), num(r.pearsonBuggy()), num(r.pPearsonBuggy()),
                    num(r.spearmanBuggy()), num(r.pSpearmanBuggy()), num(r.meanA()), num(r.meanBPlus()),
                    num(r.meanB()), num(r.meanC())));
        }
        write(lines, file);
    }

    private static String num(double value) {
        return Double.isNaN(value) ? "NaN" : String.format(Locale.ROOT, "%.6g", value);
    }

    private static void write(List<String> lines, Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}