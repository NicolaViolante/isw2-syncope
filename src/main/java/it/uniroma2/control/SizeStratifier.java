package it.uniroma2.control;

import it.uniroma2.entity.Dataset;
import it.uniroma2.entity.DatasetRow;
import it.uniroma2.entity.SizeBucket;

import java.util.ArrayList;
import java.util.List;

/**
 * Milestone 3, Fase 2: la percentuale di righe buggy con e senza smell, a parità di dimensione (fasce di LOC). Le
 * classi con smell sono più grandi: confrontarle con quelle senza smell della stessa fascia mostra quanto della loro
 * maggiore difettosità dipende dalla dimensione (fattore confondente, la co-correlazione di cui parla il prof).
 */
public final class SizeStratifier {

    private static final int[] LIMITS = {0, 50, 100, 200, 400};

    private SizeStratifier() {
    }

    public static List<SizeBucket> byLoc(Dataset dataset) {
        int loc = dataset.featureNames().indexOf(WekaDatasetFactory.LOC_ATTRIBUTE);
        List<SizeBucket> buckets = new ArrayList<>();
        for (int b = 0; b < LIMITS.length; b++) {
            int low = LIMITS[b];
            int high = b + 1 < LIMITS.length ? LIMITS[b + 1] : Integer.MAX_VALUE;
            int rows0 = 0;
            int buggy0 = 0;
            int rows1 = 0;
            int buggy1 = 0;
            for (DatasetRow row : dataset.rows()) {
                double value = Double.parseDouble(row.features().get(loc));
                if (value < low || value >= high) {
                    continue;
                }
                if (row.nSmells() == 0) {
                    rows0++;
                    buggy0 += row.buggy() ? 1 : 0;
                } else {
                    rows1++;
                    buggy1 += row.buggy() ? 1 : 0;
                }
            }
            String label = high == Integer.MAX_VALUE ? "≥ " + low : low + "–" + (high - 1);
            buckets.add(new SizeBucket(label, rows0, buggy0, rows1, buggy1));
        }
        return buckets;
    }
}