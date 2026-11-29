package it.uniroma2.entity;

/**
 * Milestone 3: le righe di A in una fascia di LOC, divise tra senza smell (come C) e con smell (come B+), con quante
 * sono buggy. Serve a confrontare la difettosità a parità di dimensione.
 *
 * @param loc fascia di LOC (per esempio "100–199")
 */
public record SizeBucket(String loc, int rowsWithoutSmells, int buggyWithoutSmells, int rowsWithSmells,
                         int buggyWithSmells) {
}