package it.uniroma2.control;

import it.uniroma2.entity.CorrelationRow;
import it.uniroma2.entity.Dataset;
import it.uniroma2.entity.DatasetRow;
import weka.core.Statistics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Milestone 3, Fase 2: correlazioni di Pearson e di Spearman di ogni feature con NSmells e con la difettosità, sul
 * dataset A con i valori originali (senza log), e le medie in A, B+, B e C.
 *
 * <p>Spearman è la correlazione di Pearson calcolata sui ranghi (a parità di valore, il rango medio): non risente di
 * distribuzioni molto storte come LOC o NSmells. Con la difettosità (0/1) Pearson è la correlazione punto-biseriale.
 * Il p-value (a due code) viene dal test t sulla correlazione, t² = r²(n − 2)/(1 − r²), che segue una F(1, n − 2).
 *
 * <p>B sono le righe di B+ con NSmells = 0 (WhatIfDatasets controlla che non cambi altro): la media in B si calcola
 * sulle righe di B+ prendendo per NSmells il valore 0.
 */
public final class CorrelationCalculator {

    private CorrelationCalculator() {
    }

    public static List<CorrelationRow> compute(Dataset dataset) {
        List<DatasetRow> rows = dataset.rows();
        double[] smells = values(rows, DatasetRow::nSmells);
        double[] buggy = values(rows, r -> r.buggy() ? 1 : 0);
        List<CorrelationRow> result = new ArrayList<>();
        for (int f = 0; f < dataset.featureNames().size(); f++) {
            int index = f;
            ToDoubleFunction<DatasetRow> feature = r -> Double.parseDouble(r.features().get(index));
            result.add(row(dataset.featureNames().get(f), values(rows, feature), smells, buggy, rows, feature,
                    feature));
        }
        result.add(row(WekaDatasetFactory.SMELLS_ATTRIBUTE, smells, smells, buggy, rows, DatasetRow::nSmells,
                r -> 0));
        return result;
    }

    private static CorrelationRow row(String name, double[] x, double[] smells, double[] buggy, List<DatasetRow> rows,
                                      ToDoubleFunction<DatasetRow> feature, ToDoubleFunction<DatasetRow> featureInB) {
        double[] rx = ranks(x);
        double ps = pearson(x, smells);
        double ss = pearson(rx, ranks(smells));
        double pb = pearson(x, buggy);
        double sb = pearson(rx, ranks(buggy));
        int n = x.length;
        return new CorrelationRow(name, ps, pValue(ps, n), ss, pValue(ss, n), pb, pValue(pb, n), sb, pValue(sb, n),
                mean(rows, feature, r -> true), mean(rows, feature, r -> r.nSmells() > 0),
                mean(rows, featureInB, r -> r.nSmells() > 0), mean(rows, feature, r -> r.nSmells() == 0));
    }

    static double pearson(double[] x, double[] y) {
        double mx = Arrays.stream(x).average().orElse(Double.NaN);
        double my = Arrays.stream(y).average().orElse(Double.NaN);
        double sxy = 0;
        double sxx = 0;
        double syy = 0;
        for (int i = 0; i < x.length; i++) {
            sxy += (x[i] - mx) * (y[i] - my);
            sxx += (x[i] - mx) * (x[i] - mx);
            syy += (y[i] - my) * (y[i] - my);
        }
        return sxx == 0 || syy == 0 ? Double.NaN : sxy / Math.sqrt(sxx * syy);
    }

    /** Ranghi da 1 a n; a parità di valore, il rango medio. */
    static double[] ranks(double[] x) {
        Integer[] order = new Integer[x.length];
        for (int i = 0; i < x.length; i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparingDouble(i -> x[i]));
        double[] ranks = new double[x.length];
        int i = 0;
        while (i < x.length) {
            int j = i;
            while (j + 1 < x.length && x[order[j + 1]] == x[order[i]]) {
                j++;
            }
            double rank = (i + j) / 2.0 + 1;
            for (int k = i; k <= j; k++) {
                ranks[order[k]] = rank;
            }
            i = j + 1;
        }
        return ranks;
    }

    static double pValue(double r, int n) {
        if (Double.isNaN(r)) {
            return Double.NaN;
        }
        if (Math.abs(r) >= 1.0) {
            return 0.0;
        }
        double t2 = r * r * (n - 2) / (1 - r * r);
        return Statistics.FProbability(t2, 1, n - 2);
    }

    private static double[] values(List<DatasetRow> rows, ToDoubleFunction<DatasetRow> value) {
        return rows.stream().mapToDouble(value).toArray();
    }

    private static double mean(List<DatasetRow> rows, ToDoubleFunction<DatasetRow> value,
                               java.util.function.Predicate<DatasetRow> filter) {
        return rows.stream().filter(filter).mapToDouble(value).average().orElse(Double.NaN);
    }
}