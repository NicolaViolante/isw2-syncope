package it.uniroma2.entity;

/**
 * Milestone 3: correlazione di una feature con NSmells e con la difettosità (Bugginess come 0/1) sul dataset A, con
 * le medie nei dataset A, B+, B e C (valori originali, senza log). Come nella tabella del paper (slide 10): la forza
 * della relazione (effect size) e la sua significatività (p-value) vanno lette insieme.
 */
public record CorrelationRow(String feature, double pearsonSmells, double pPearsonSmells, double spearmanSmells,
                             double pSpearmanSmells, double pearsonBuggy, double pPearsonBuggy, double spearmanBuggy,
                             double pSpearmanBuggy, double meanA, double meanBPlus, double meanB,
                             double meanC) {
}