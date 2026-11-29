package it.uniroma2.entity;

import java.util.List;

/**
 * Milestone 3: il risultato della what-if analysis per un classificatore (BClassifier o controllo) addestrato su A.
 *
 * @param counts  A, B+, B e C, in quest'ordine
 * @param buckets le righe di B+ divise per numero di smell, con i cambi di predizione tra B+ e B
 */
public record WhatIfResult(ClassifierKind classifier, Recipe recipe, List<WhatIfCounts> counts,
                           List<FlipBucket> buckets) {

    public WhatIfResult {
        counts = List.copyOf(counts);
        buckets = List.copyOf(buckets);
    }

    public WhatIfCounts get(String dataset) {
        return counts.stream().filter(c -> c.dataset().equals(dataset)).findFirst().orElseThrow();
    }

    public String label() {
        return classifier.label() + " · " + recipe.label();
    }
}