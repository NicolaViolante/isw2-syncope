package it.uniroma2.entity;

/**
 * Milestone 3: le righe di B+ con un certo numero di smell e come cambia la loro predizione quando NSmells va a 0.
 *
 * @param smells     intervallo di NSmells (per esempio "2–3")
 * @param yesToNo    predette buggy in B+ e non buggy in B: i bug che la what-if considera evitati
 * @param noToYes    predette non buggy in B+ e buggy in B: il caso opposto (azzerare gli smell le fa sembrare buggy)
 */
public record FlipBucket(String smells, int rows, int actualBuggy, int predictedBPlus, int predictedB, int yesToNo,
                         int noToYes) {
}