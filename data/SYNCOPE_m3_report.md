# What-if analysis – Milestone 3 – SYNCOPE

BClassifier: RandomForest · none+SMOTE (il migliore della Milestone 2), addestrato su tutto A. Controllo: RandomForest · none+none.

Ricette: feature selection + balancing (none = nessun filtro).

## I quattro dataset

| Dataset | Righe  | Buggy reali | % buggy |
|:--------|--------|-------------|---------|
| A       | 15.430 | 1.629       | 10,6%   |
| B+      | 6.057  | 958         | 15,8%   |
| B       | 6.057  | 958         | 15,8%   |
| C       | 9.373  | 671         | 7,2%    |

A = dataset della Milestone 1; B+ = righe con NSmells > 0; C = righe con NSmells = 0; B = B+ con NSmells = 0 (stesse righe ed etichette di B+).

## Tabella della what-if (come la slide 14) – RandomForest · none+SMOTE

|                                   | A      | B+    | B     | C     |
|:----------------------------------|--------|-------|-------|-------|
| Buggy reali (actual)              | 1.629  | 958   | 958   | 671   |
| Buggy predette (expected)         | 1.627  | 958   | 1.055 | 669   |
| di cui giuste (TP)                | 1.627  | 958   | 907   | 669   |
| di cui sbagliate (FP)             | 0      | 0     | 148   | 0     |
| Buggy non predette (FN)           | 2      | 0     | 51    | 2     |
| Non buggy predette non buggy (TN) | 13.801 | 5.099 | 4.951 | 8.702 |

Modello addestrato una sola volta su tutto A. Le righe da TP a TN sono la matrice di confusione (TP + FP = predette, TP + FN = reali). In B le etichette reali sono quelle di B+: conta il numero di predette. Controllo: predette(A) = predette(B+) + predette(C).

## Il BClassifier è accurato? Predizione di A su A

| Classificatore            | Buggy reali | Predette | Predette / reali | Precision | Recall | Kappa | FP | FN |
|:--------------------------|-------------|----------|------------------|-----------|--------|-------|----|----|
| RandomForest · none+SMOTE | 1.629       | 1.627    | 1,00             | 1,000     | 0,999  | 0,999 | 0  | 2  |

A su A misura righe già viste nell'addestramento: è ottimista per costruzione. La stima onesta dell'accuratezza è quella sul test della Milestone 2 (10x10: RandomForest + SMOTE Kappa 0,686, Precision 0,715, Recall 0,724, predette / reali 1,01).

## Quante classi buggy si sarebbero evitate con zero smell?

| Classificatore            | Formula                              | In totale | In proporzione | Tra le prevenibili |
|:--------------------------|--------------------------------------|-----------|----------------|--------------------|
| RandomForest · none+SMOTE | prof (reali B+ − predette B)         | -97       | -6,0%          | -10,1%             |
| RandomForest · none+SMOTE | Valentina (predette B+ − predette B) | -97       | -6,0%          | -10,1%             |

In proporzione: diviso le buggy di A (reali per il prof, predette per Valentina). Tra le prevenibili: diviso le buggy di B+ (reali o predette). La formula del prof è la principale.

## Correlazioni di Spearman con NSmells e con la difettosità (dataset A)

| Feature              | Con NSmells | Con Bugginess |
|:---------------------|-------------|---------------|
| LOC                  | 0,52*       | 0,27*         |
| NOM                  | 0,29*       | 0,21*         |
| CyclomaticComplexity | 0,45*       | 0,26*         |
| FanOut               | 0,43*       | 0,27*         |
| NR                   | 0,13*       | 0,05*         |
| NFix                 | 0,12*       | 0,05*         |
| NAuth                | 0,13*       | 0,05*         |
| LOCAdded             | 0,13*       | 0,05*         |
| MaxLOCAdded          | 0,13*       | 0,05*         |
| Churn                | 0,05*       | 0,01          |
| MaxChurn             | 0,08*       | 0,02*         |
| ChangeSetSize        | 0,12*       | 0,04*         |
| MaxChangeSet         | 0,12*       | 0,04*         |
| NR_Hist              | 0,25*       | 0,20*         |
| NFix_Hist            | 0,26*       | 0,16*         |
| NAuth_Hist           | 0,20*       | 0,16*         |
| LOCAdded_Hist        | 0,44*       | 0,26*         |
| ChangeSetSize_Hist   | 0,16*       | 0,13*         |
| Age                  | 0,00        | -0,03*        |
| WeightedAge          | -0,02       | -0,04*        |
| NSmells              | –           | 0,16*         |

Correlazione di Spearman (sui ranghi). * = significativa (p < 0,05, test a due code). Con 15.430 righe anche correlazioni piccole sono significative: la forza (effect size) va letta insieme all'asterisco. Pearson è nel CSV SYNCOPE_m3_correlations.csv.

## Medie delle feature in A, B+, B e C

| Feature              | Media A | Media B+ | Media B | Media C | B+ / C |
|:---------------------|---------|----------|---------|---------|--------|
| LOC                  | 80,26   | 131,11   | 131,11  | 47,40   | 2,77   |
| NOM                  | 7,17    | 9,33     | 9,33    | 5,77    | 1,62   |
| CyclomaticComplexity | 14,28   | 23,11    | 23,11   | 8,57    | 2,70   |
| FanOut               | 9,64    | 15,06    | 15,06   | 6,14    | 2,45   |
| NR                   | 0,82    | 1,17     | 1,17    | 0,60    | 1,96   |
| NFix                 | 0,11    | 0,17     | 0,17    | 0,07    | 2,43   |
| NAuth                | 0,35    | 0,46     | 0,46    | 0,27    | 1,68   |
| LOCAdded             | 16,36   | 27,23    | 27,23   | 9,33    | 2,92   |
| MaxLOCAdded          | 8,57    | 13,00    | 13,00   | 5,71    | 2,27   |
| Churn                | 6,52    | 10,40    | 10,40   | 4,01    | 2,60   |
| MaxChurn             | 6,17    | 9,59     | 9,59    | 3,96    | 2,42   |
| ChangeSetSize        | 118,82  | 145,22   | 145,22  | 101,77  | 1,43   |
| MaxChangeSet         | 49,45   | 56,05    | 56,05   | 45,19   | 1,24   |
| NR_Hist              | 13,11   | 17,90    | 17,90   | 10,02   | 1,79   |
| NFix_Hist            | 1,54    | 2,17     | 2,17    | 1,14    | 1,91   |
| NAuth_Hist           | 3,76    | 4,25     | 4,25    | 3,45    | 1,23   |
| LOCAdded_Hist        | 267,62  | 449,70   | 449,70  | 149,96  | 3,00   |
| ChangeSetSize_Hist   | 2287,71 | 2559,70  | 2559,70 | 2111,94 | 1,21   |
| Age                  | 106,32  | 106,77   | 106,77  | 106,03  | 1,01   |
| WeightedAge          | 81,39   | 80,26    | 80,26   | 82,12   | 0,98   |
| NSmells              | 1,61    | 4,10     | 0,00    | 0,00    | n.d.   |

Valori originali, senza log. B è B+ con NSmells = 0: le medie coincidono con B+ tranne NSmells.

## Difettosità a parità di dimensione (fasce di LOC)

| LOC     | Righe senza smell (C) | % buggy senza smell | Righe con smell (B+) | % buggy con smell |
|:--------|-----------------------|---------------------|----------------------|-------------------|
| 0–49    | 6.388                 | 3,2%                | 1.664                | 5,8%              |
| 50–99   | 1.965                 | 11,8%               | 1.580                | 11,5%             |
| 100–199 | 838                   | 20,8%               | 1.616                | 17,0%             |
| 200–399 | 156                   | 32,7%               | 883                  | 30,9%             |
| ≥ 400   | 26                    | 38,5%               | 314                  | 42,7%             |

A parità di LOC si confronta la difettosità con e senza smell. Classi con almeno 200 LOC: 182 senza smell nei dati (C), 1.197 con smell (B+), che in B diventano classi grandi con zero smell.

## Esperimento a parte – Tabella della what-if (come la slide 14) – RandomForest · none+none

|                                   | A      | B+    | B     | C     |
|:----------------------------------|--------|-------|-------|-------|
| Buggy reali (actual)              | 1.629  | 958   | 958   | 671   |
| Buggy predette (expected)         | 1.627  | 958   | 893   | 669   |
| di cui giuste (TP)                | 1.627  | 958   | 871   | 669   |
| di cui sbagliate (FP)             | 0      | 0     | 22    | 0     |
| Buggy non predette (FN)           | 2      | 0     | 87    | 2     |
| Non buggy predette non buggy (TN) | 13.801 | 5.099 | 5.077 | 8.702 |

Modello addestrato una sola volta su tutto A. Le righe da TP a TN sono la matrice di confusione (TP + FP = predette, TP + FN = reali). In B le etichette reali sono quelle di B+: conta il numero di predette. Controllo: predette(A) = predette(B+) + predette(C).

## Esperimento a parte – Il BClassifier è accurato? Predizione di A su A

| Classificatore            | Buggy reali | Predette | Predette / reali | Precision | Recall | Kappa | FP | FN |
|:--------------------------|-------------|----------|------------------|-----------|--------|-------|----|----|
| RandomForest · none+SMOTE | 1.629       | 1.627    | 1,00             | 1,000     | 0,999  | 0,999 | 0  | 2  |
| RandomForest · none+none  | 1.629       | 1.627    | 1,00             | 1,000     | 0,999  | 0,999 | 0  | 2  |

A su A misura righe già viste nell'addestramento: è ottimista per costruzione. La stima onesta dell'accuratezza è quella sul test della Milestone 2 (10x10: RandomForest + SMOTE Kappa 0,686, Precision 0,715, Recall 0,724, predette / reali 1,01).

## Esperimento a parte – Quante classi buggy si sarebbero evitate con zero smell?

| Classificatore            | Formula                              | In totale | In proporzione | Tra le prevenibili |
|:--------------------------|--------------------------------------|-----------|----------------|--------------------|
| RandomForest · none+SMOTE | prof (reali B+ − predette B)         | -97       | -6,0%          | -10,1%             |
| RandomForest · none+SMOTE | Valentina (predette B+ − predette B) | -97       | -6,0%          | -10,1%             |
| RandomForest · none+none  | prof (reali B+ − predette B)         | 65        | 4,0%           | 6,8%               |
| RandomForest · none+none  | Valentina (predette B+ − predette B) | 65        | 4,0%           | 6,8%               |

In proporzione: diviso le buggy di A (reali per il prof, predette per Valentina). Tra le prevenibili: diviso le buggy di B+ (reali o predette). La formula del prof è la principale.

## Esperimento a parte – Righe di B+ che cambiano predizione – RandomForest · none+SMOTE

| NSmells    | Righe | Buggy reali | Predette in B+ | Predette in B | Da buggy a non buggy | Da non buggy a buggy | % evitate tra le predette |
|:-----------|-------|-------------|----------------|---------------|----------------------|----------------------|---------------------------|
| 1          | 2.326 | 294         | 294            | 268           | 27                   | 1                    | 8,8%                      |
| 2–3        | 1.776 | 218         | 218            | 215           | 15                   | 12                   | 1,4%                      |
| 4–10       | 1.564 | 355         | 355            | 445           | 5                    | 95                   | -25,4%                    |
| ≥ 11       | 391   | 91          | 91             | 127           | 4                    | 40                   | -39,6%                    |
| tutte (B+) | 6.057 | 958         | 958            | 1.055         | 51                   | 148                  | -10,1%                    |

Da buggy a non buggy: righe predette buggy con i loro smell e non buggy con NSmells = 0 (i bug che la what-if considera evitati). La differenza tra le due colonne di cambio è predette B+ − predette B.

## Esperimento a parte – Righe di B+ che cambiano predizione – RandomForest · none+none

| NSmells    | Righe | Buggy reali | Predette in B+ | Predette in B | Da buggy a non buggy | Da non buggy a buggy | % evitate tra le predette |
|:-----------|-------|-------------|----------------|---------------|----------------------|----------------------|---------------------------|
| 1          | 2.326 | 294         | 294            | 261           | 33                   | 0                    | 11,2%                     |
| 2–3        | 1.776 | 218         | 218            | 196           | 22                   | 0                    | 10,1%                     |
| 4–10       | 1.564 | 355         | 355            | 345           | 20                   | 10                   | 2,8%                      |
| ≥ 11       | 391   | 91          | 91             | 91            | 12                   | 12                   | 0,0%                      |
| tutte (B+) | 6.057 | 958         | 958            | 893           | 87                   | 22                   | 6,8%                      |

Da buggy a non buggy: righe predette buggy con i loro smell e non buggy con NSmells = 0 (i bug che la what-if considera evitati). La differenza tra le due colonne di cambio è predette B+ − predette B.

