package it.uniroma2.control;

import weka.core.Instance;
import weka.core.Instances;

/**
 * Milestone 3, Fase 1: i quattro dataset della what-if analysis, ricavati da A (il dataset della Milestone 1 già
 * preparato per Weka come nella Milestone 2: stesse colonne, stesso log10).
 * <ul>
 *   <li>B+: le righe di A con NSmells &gt; 0;</li>
 *   <li>C: le righe di A con NSmells = 0 (A = B+ ∪ C);</li>
 *   <li>B: una copia di B+ con NSmells messo a 0 e tutto il resto invariato (etichetta compresa).</li>
 * </ul>
 * Il log10 manda lo 0 in 0, quindi "NSmells = 0" vale uguale prima e dopo la trasformazione.
 */
public final class WhatIfDatasets {

    public static final String A = "A";
    public static final String B_PLUS = "B+";
    public static final String B = "B";
    public static final String C = "C";

    /** I quattro dataset; le righe di B sono nello stesso ordine di quelle di B+. */
    public record Partition(Instances a, Instances bPlus, Instances b, Instances c) {
    }

    private WhatIfDatasets() {
    }

    /**
     * @throws IllegalStateException se B+ e C non ricompongono A o se B differisce da B+ in qualcosa di diverso da
     *                               NSmells
     */
    public static Partition build(Instances a) {
        int smells = a.attribute(WekaDatasetFactory.SMELLS_ATTRIBUTE).index();
        Instances bPlus = new Instances(a, 0);
        Instances c = new Instances(a, 0);
        for (Instance row : a) {
            if (row.value(smells) > 0) {
                bPlus.add((Instance) row.copy());
            } else {
                c.add((Instance) row.copy());
            }
        }
        Instances b = new Instances(bPlus);
        for (Instance row : b) {
            row.setValue(smells, 0.0);
        }
        check(a, bPlus, b, c, smells);
        a.setRelationName(A);
        bPlus.setRelationName(B_PLUS);
        b.setRelationName(B);
        c.setRelationName(C);
        return new Partition(a, bPlus, b, c);
    }

    private static void check(Instances a, Instances bPlus, Instances b, Instances c, int smells) {
        if (bPlus.numInstances() + c.numInstances() != a.numInstances()) {
            throw new IllegalStateException("B+ e C non ricompongono A");
        }
        for (int i = 0; i < b.numInstances(); i++) {
            for (int j = 0; j < b.numAttributes(); j++) {
                double expected = j == smells ? 0.0 : bPlus.instance(i).value(j);
                if (Double.compare(b.instance(i).value(j), expected) != 0) {
                    throw new IllegalStateException("B differisce da B+ alla riga " + i + ", colonna " + j);
                }
            }
        }
    }
}