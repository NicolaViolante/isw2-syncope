package it.uniroma2.control;

import it.uniroma2.entity.ClassifierKind;
import it.uniroma2.entity.FlipBucket;
import it.uniroma2.entity.Recipe;
import it.uniroma2.entity.WhatIfCounts;
import it.uniroma2.entity.WhatIfResult;
import weka.classifiers.AbstractClassifier;
import weka.classifiers.Classifier;
import weka.core.Instance;
import weka.core.Instances;

import java.util.ArrayList;
import java.util.List;

/**
 * Milestone 3, Fasi 3–6: addestra il classificatore una sola volta sull'intero A (BClassifierA), predice A, B+, B e
 * C e conta le righe predette buggy. Il classificatore è costruito come nella Milestone 2 ({@link PipelineFactory}):
 * con SMOTE, le righe sintetiche servono solo all'addestramento; le predizioni sono sulle righe vere.
 *
 * <p>Una riga è predetta buggy se la classe più probabile è "yes" (la stessa regola di Weka usata nella Milestone 2).
 * Le predizioni non dipendono dal dataset in cui la riga si trova: per questo deve valere predette(A) = predette(B+)
 * + predette(C), e il codice lo controlla.
 */
public final class WhatIfAnalysis {

    private static final int[][] BUCKETS = {{1, 1}, {2, 3}, {4, 10}, {11, Integer.MAX_VALUE}};

    private WhatIfAnalysis() {
    }

    public static WhatIfResult run(ClassifierKind kind, Recipe recipe, WhatIfDatasets.Partition data)
            throws Exception {
        Classifier model = AbstractClassifier.makeCopy(PipelineFactory.create(kind, recipe, data.a()));
        model.buildClassifier(data.a());

        boolean[] predA = predict(model, data.a());
        boolean[] predBPlus = predict(model, data.bPlus());
        boolean[] predB = predict(model, data.b());
        boolean[] predC = predict(model, data.c());
        List<WhatIfCounts> counts = List.of(count(WhatIfDatasets.A, data.a(), predA),
                count(WhatIfDatasets.B_PLUS, data.bPlus(), predBPlus), count(WhatIfDatasets.B, data.b(), predB),
                count(WhatIfDatasets.C, data.c(), predC));
        if (counts.get(0).predictedBuggy() != counts.get(1).predictedBuggy() + counts.get(3).predictedBuggy()
                || counts.get(0).actualBuggy() != counts.get(1).actualBuggy() + counts.get(3).actualBuggy()) {
            throw new IllegalStateException("A non è la somma di B+ e C: " + counts);
        }
        return new WhatIfResult(kind, recipe, counts, buckets(data.bPlus(), predBPlus, predB));
    }

    private static boolean[] predict(Classifier model, Instances data) throws Exception {
        int buggy = data.classAttribute().indexOfValue(WekaDatasetFactory.BUGGY);
        boolean[] predicted = new boolean[data.numInstances()];
        for (int i = 0; i < data.numInstances(); i++) {
            predicted[i] = (int) model.classifyInstance(data.instance(i)) == buggy;
        }
        return predicted;
    }

    private static WhatIfCounts count(String name, Instances data, boolean[] predicted) {
        int tp = 0;
        int fp = 0;
        int tn = 0;
        int fn = 0;
        for (int i = 0; i < data.numInstances(); i++) {
            boolean actual = isBuggy(data.instance(i));
            if (predicted[i]) {
                if (actual) {
                    tp++;
                } else {
                    fp++;
                }
            } else if (actual) {
                fn++;
            } else {
                tn++;
            }
        }
        return new WhatIfCounts(name, data.numInstances(), tp + fn, tp + fp, tp, fp, tn, fn);
    }

    /** Le righe di B+ per numero di smell (valore originale) e i cambi di predizione tra B+ e B. */
    private static List<FlipBucket> buckets(Instances bPlus, boolean[] predBPlus, boolean[] predB) {
        int smells = bPlus.attribute(WekaDatasetFactory.SMELLS_ATTRIBUTE).index();
        List<FlipBucket> buckets = new ArrayList<>();
        for (int[] range : BUCKETS) {
            int rows = 0;
            int actual = 0;
            int inBPlus = 0;
            int inB = 0;
            int yesToNo = 0;
            int noToYes = 0;
            for (int i = 0; i < bPlus.numInstances(); i++) {
                long n = Math.round(LogTransformer.invert(bPlus.instance(i).value(smells)));
                if (n < range[0] || n > range[1]) {
                    continue;
                }
                rows++;
                actual += isBuggy(bPlus.instance(i)) ? 1 : 0;
                inBPlus += predBPlus[i] ? 1 : 0;
                inB += predB[i] ? 1 : 0;
                yesToNo += predBPlus[i] && !predB[i] ? 1 : 0;
                noToYes += !predBPlus[i] && predB[i] ? 1 : 0;
            }
            String label = range[1] == Integer.MAX_VALUE ? "≥ " + range[0]
                    : range[0] == range[1] ? String.valueOf(range[0]) : range[0] + "–" + range[1];
            buckets.add(new FlipBucket(label, rows, actual, inBPlus, inB, yesToNo, noToYes));
        }
        return buckets;
    }

    private static boolean isBuggy(Instance row) {
        return row.classAttribute().value((int) row.classValue()).equals(WekaDatasetFactory.BUGGY);
    }
}