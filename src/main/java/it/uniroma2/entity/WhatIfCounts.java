package it.uniroma2.entity;

/**
 * Milestone 3: quante righe di un dataset (A, B+, B o C) sono buggy davvero e quante il BClassifier ne predice buggy,
 * con la matrice di confusione.
 *
 * <p>Per B le etichette reali sono quelle di B+ (stesse classi, solo NSmells messo a 0): nella what-if conta il
 * numero di predette, non la diagonale (prof: "a noi interessa solo la somma totale delle predizioni").
 */
public record WhatIfCounts(String dataset, int rows, int actualBuggy, int predictedBuggy, int tp, int fp, int tn,
                           int fn) {
}