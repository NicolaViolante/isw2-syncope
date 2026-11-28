# Risultati Milestone 2 – SYNCOPE

Letti 3737 run da results/milestone2/SYNCOPE_m2_runs.csv.

10x10-CV: media ± deviazione standard delle run. OrderedHoldout-80/20: una run per configurazione (training release 1.0.0–1.2.2, validation 1.2.0–1.2.2, test 1.2.3–1.2.6).

Ricette: feature selection + balancing (none = nessun filtro, CFS-backward, undersampling, SMOTE).

## Baseline (RunBaseline)

| Validazione · classificatore        | Accuracy      | Precision     | Recall        | F1            | AUC           | Kappa         | NPofB20       |
|:------------------------------------|---------------|---------------|---------------|---------------|---------------|---------------|---------------|
| 10x10-CV · ZeroR                    | 0,894 ± 0,000 | n.d.          | 0,000 ± 0,000 | n.d.          | 0,500 ± 0,000 | 0,000 ± 0,000 | 27,60 ± 2,86% |
| 10x10-CV · RandomForest             | 0,945 ± 0,005 | 0,807 ± 0,030 | 0,627 ± 0,041 | 0,705 ± 0,031 | 0,943 ± 0,012 | 0,675 ± 0,034 | 74,11 ± 2,85% |
| OrderedHoldout-80/20 · ZeroR        | 0,965         | n.d.          | 0,000         | n.d.          | 0,500         | 0,000         | 22,61%        |
| OrderedHoldout-80/20 · RandomForest | 0,970         | 0,682         | 0,261         | 0,377         | 0,802         | 0,365         | 42,61%        |

Controllo della Fase 2: coincide con ZeroR e RandomForest none+none dell'esperimento. n.d.: Precision e F1 non definite (il modello non predice mai "yes"). Nella 10x10: media ± deviazione standard delle run sul test (quanto variano da una split all'altra, non l'incertezza della media).

## Scelte sul validation (10x10-CV)

| Classificatore | none+none | CFS-backward+none | none+undersampling | none+SMOTE | CFS-backward+undersampling | CFS-backward+SMOTE |
|:---------------|-----------|-------------------|--------------------|------------|----------------------------|--------------------|
| RandomForest   | 10 / 10   | 16 / 14           | 0 / 0              | 55 / 53    | 0 / 0                      | 19 / 15            |
| NaiveBayes     | 10 / 0    | 90 / 0            | 0 / 0              | 0 / 0      | 0 / 0                      | 0 / 0              |
| IBk            | 6 / 0     | 54 / 4            | 0 / 0              | 0 / 0      | 0 / 0                      | 40 / 4             |

Scelta / campione: in quante split su 100 la ricetta è stata scelta per quel classificatore (Kappa → AUC → semplicità) e in quante è diventata il campione della split. Ogni riga somma a 100 nelle scelte; tutta la tabella somma a 100 nei campioni.

## Il migliore per maggioranza, sul test (10x10-CV)

| Configurazione                                                | Accuracy      | Precision     | Recall        | F1            | AUC           | Kappa         | NPofB20       |
|:--------------------------------------------------------------|---------------|---------------|---------------|---------------|---------------|---------------|---------------|
| RandomForest · none+SMOTE (scelta 55, campione 53 ← CAMPIONE) | 0,940 ± 0,006 | 0,715 ± 0,032 | 0,724 ± 0,034 | 0,719 ± 0,028 | 0,945 ± 0,011 | 0,686 ± 0,031 | 72,69 ± 2,99% |
| NaiveBayes · CFS-backward+none (scelta 90)                    | 0,786 ± 0,010 | 0,252 ± 0,016 | 0,523 ± 0,030 | 0,340 ± 0,020 | 0,758 ± 0,016 | 0,230 ± 0,024 | 22,67 ± 2,61% |
| IBk · CFS-backward+none (scelta 54)                           | 0,941 ± 0,007 | 0,787 ± 0,047 | 0,605 ± 0,067 | 0,681 ± 0,043 | 0,907 ± 0,041 | 0,649 ± 0,046 | 68,67 ± 3,39% |
| Controllo: RandomForest, versioni scelte split per split      | 0,940 ± 0,007 | 0,731 ± 0,049 | 0,692 ± 0,059 | 0,709 ± 0,035 | 0,941 ± 0,015 | 0,675 ± 0,039 | 72,36 ± 3,21% |
| Controllo: NaiveBayes, versioni scelte split per split        | 0,784 ± 0,011 | 0,251 ± 0,017 | 0,523 ± 0,031 | 0,339 ± 0,020 | 0,757 ± 0,016 | 0,229 ± 0,024 | 22,78 ± 2,65% |
| Controllo: IBk, versioni scelte split per split               | 0,937 ± 0,008 | 0,743 ± 0,065 | 0,624 ± 0,067 | 0,674 ± 0,041 | 0,905 ± 0,046 | 0,640 ± 0,045 | 68,75 ± 3,54% |
| Controllo: campione split per split                           | 0,940 ± 0,007 | 0,733 ± 0,050 | 0,689 ± 0,060 | 0,708 ± 0,036 | 0,938 ± 0,022 | 0,674 ± 0,040 | 72,17 ± 3,36% |
| ZeroR                                                         | 0,894 ± 0,000 | n.d.          | 0,000 ± 0,000 | n.d.          | 0,500 ± 0,000 | 0,000 ± 0,000 | 27,60 ± 2,86% |

Il migliore di ogni classificatore è la ricetta scelta più spesso dal validation; il campione è la configurazione indicata più spesso come campione (segnata nella sua riga, o in una riga a parte se non coincide con il migliore del suo classificatore). Il controllo (solo 10x10: nell'80/20 c'è una sola split) è la media delle versioni scelte in ogni split (ricette diverse da split a split). Nella 10x10: media ± deviazione standard delle run sul test (quanto variano da una split all'altra, non l'incertezza della media).

## Tutte le configurazioni sul validation (10x10-CV)

| Classificatore · ricetta                  | Accuracy      | Precision     | Recall        | F1            | AUC           | Kappa         | NPofB20       |
|:------------------------------------------|---------------|---------------|---------------|---------------|---------------|---------------|---------------|
| RandomForest · none+none                  | 0,940 ± 0,004 | 0,793 ± 0,026 | 0,590 ± 0,028 | 0,677 ± 0,023 | 0,935 ± 0,008 | 0,645 ± 0,025 | 71,36 ± 2,10% |
| RandomForest · CFS-backward+none          | 0,939 ± 0,006 | 0,762 ± 0,041 | 0,612 ± 0,035 | 0,678 ± 0,034 | 0,923 ± 0,011 | 0,645 ± 0,037 | 69,74 ± 2,85% |
| RandomForest · none+undersampling         | 0,815 ± 0,010 | 0,348 ± 0,014 | 0,857 ± 0,018 | 0,495 ± 0,015 | 0,910 ± 0,008 | 0,406 ± 0,018 | 52,91 ± 2,39% |
| RandomForest · none+SMOTE                 | 0,936 ± 0,005 | 0,694 ± 0,026 | 0,705 ± 0,026 | 0,699 ± 0,021 | 0,936 ± 0,007 | 0,663 ± 0,024 | 69,97 ± 2,22% |
| RandomForest · CFS-backward+undersampling | 0,815 ± 0,010 | 0,345 ± 0,014 | 0,841 ± 0,022 | 0,490 ± 0,016 | 0,908 ± 0,008 | 0,400 ± 0,020 | 54,81 ± 2,71% |
| RandomForest · CFS-backward+SMOTE         | 0,932 ± 0,008 | 0,683 ± 0,047 | 0,671 ± 0,032 | 0,676 ± 0,035 | 0,929 ± 0,011 | 0,638 ± 0,040 | 70,05 ± 2,62% |
| NaiveBayes · none+none                    | 0,774 ± 0,008 | 0,241 ± 0,013 | 0,530 ± 0,029 | 0,331 ± 0,017 | 0,744 ± 0,014 | 0,218 ± 0,020 | 23,53 ± 1,86% |
| NaiveBayes · CFS-backward+none            | 0,787 ± 0,009 | 0,254 ± 0,014 | 0,526 ± 0,027 | 0,343 ± 0,017 | 0,759 ± 0,013 | 0,234 ± 0,020 | 23,15 ± 1,88% |
| NaiveBayes · none+undersampling           | 0,708 ± 0,012 | 0,212 ± 0,009 | 0,650 ± 0,030 | 0,320 ± 0,012 | 0,743 ± 0,014 | 0,191 ± 0,015 | 24,70 ± 2,19% |
| NaiveBayes · none+SMOTE                   | 0,697 ± 0,009 | 0,208 ± 0,007 | 0,668 ± 0,027 | 0,317 ± 0,011 | 0,745 ± 0,014 | 0,187 ± 0,013 | 25,31 ± 2,16% |
| NaiveBayes · CFS-backward+undersampling   | 0,686 ± 0,011 | 0,206 ± 0,008 | 0,689 ± 0,028 | 0,317 ± 0,012 | 0,759 ± 0,013 | 0,184 ± 0,015 | 26,32 ± 2,32% |
| NaiveBayes · CFS-backward+SMOTE           | 0,684 ± 0,011 | 0,205 ± 0,008 | 0,693 ± 0,026 | 0,316 ± 0,012 | 0,759 ± 0,013 | 0,183 ± 0,015 | 26,63 ± 2,25% |
| IBk · none+none                           | 0,922 ± 0,004 | 0,633 ± 0,024 | 0,616 ± 0,026 | 0,624 ± 0,021 | 0,790 ± 0,013 | 0,580 ± 0,023 | 60,87 ± 2,33% |
| IBk · CFS-backward+none                   | 0,937 ± 0,006 | 0,751 ± 0,043 | 0,612 ± 0,057 | 0,672 ± 0,037 | 0,884 ± 0,048 | 0,638 ± 0,040 | 66,96 ± 3,20% |
| IBk · none+undersampling                  | 0,765 ± 0,009 | 0,287 ± 0,009 | 0,824 ± 0,022 | 0,425 ± 0,012 | 0,791 ± 0,011 | 0,318 ± 0,014 | 51,24 ± 2,56% |
| IBk · none+SMOTE                          | 0,909 ± 0,005 | 0,560 ± 0,022 | 0,673 ± 0,026 | 0,611 ± 0,021 | 0,807 ± 0,013 | 0,560 ± 0,024 | 61,72 ± 2,30% |
| IBk · CFS-backward+undersampling          | 0,801 ± 0,014 | 0,326 ± 0,016 | 0,826 ± 0,026 | 0,467 ± 0,017 | 0,843 ± 0,027 | 0,372 ± 0,022 | 55,59 ± 2,92% |
| IBk · CFS-backward+SMOTE                  | 0,932 ± 0,009 | 0,686 ± 0,047 | 0,660 ± 0,041 | 0,672 ± 0,038 | 0,890 ± 0,045 | 0,634 ± 0,043 | 68,03 ± 3,05% |

Valori usati solo per scegliere (training interno → validation). ZeroR non è in gara e non si misura sul validation. Nella 10x10: media ± deviazione standard delle run sul validation (quanto variano da una split all'altra, non l'incertezza della media).

## Tutte le configurazioni sul test (10x10-CV)

| Classificatore · ricetta                  | Accuracy      | Precision     | Recall        | F1            | AUC           | Kappa         | NPofB20       |
|:------------------------------------------|---------------|---------------|---------------|---------------|---------------|---------------|---------------|
| ZeroR · none+none                         | 0,894 ± 0,000 | n.d.          | 0,000 ± 0,000 | n.d.          | 0,500 ± 0,000 | 0,000 ± 0,000 | 27,60 ± 2,86% |
| RandomForest · none+none                  | 0,945 ± 0,005 | 0,807 ± 0,030 | 0,627 ± 0,041 | 0,705 ± 0,031 | 0,943 ± 0,012 | 0,675 ± 0,034 | 74,11 ± 2,85% |
| RandomForest · CFS-backward+none          | 0,940 ± 0,007 | 0,776 ± 0,039 | 0,612 ± 0,046 | 0,684 ± 0,040 | 0,926 ± 0,017 | 0,652 ± 0,044 | 70,77 ± 3,40% |
| RandomForest · none+undersampling         | 0,827 ± 0,011 | 0,366 ± 0,018 | 0,873 ± 0,026 | 0,516 ± 0,020 | 0,921 ± 0,012 | 0,431 ± 0,024 | 55,63 ± 3,14% |
| RandomForest · none+SMOTE                 | 0,940 ± 0,006 | 0,715 ± 0,032 | 0,724 ± 0,034 | 0,719 ± 0,028 | 0,945 ± 0,011 | 0,686 ± 0,031 | 72,69 ± 2,99% |
| RandomForest · CFS-backward+undersampling | 0,824 ± 0,012 | 0,359 ± 0,019 | 0,848 ± 0,030 | 0,505 ± 0,022 | 0,917 ± 0,012 | 0,418 ± 0,026 | 57,18 ± 2,92% |
| RandomForest · CFS-backward+SMOTE         | 0,931 ± 0,010 | 0,678 ± 0,053 | 0,673 ± 0,048 | 0,675 ± 0,045 | 0,932 ± 0,016 | 0,636 ± 0,050 | 71,28 ± 3,29% |
| NaiveBayes · none+none                    | 0,774 ± 0,009 | 0,240 ± 0,014 | 0,526 ± 0,032 | 0,329 ± 0,018 | 0,743 ± 0,017 | 0,216 ± 0,022 | 23,33 ± 2,67% |
| NaiveBayes · CFS-backward+none            | 0,786 ± 0,010 | 0,252 ± 0,016 | 0,523 ± 0,030 | 0,340 ± 0,020 | 0,758 ± 0,016 | 0,230 ± 0,024 | 22,67 ± 2,61% |
| NaiveBayes · none+undersampling           | 0,709 ± 0,013 | 0,213 ± 0,011 | 0,650 ± 0,036 | 0,320 ± 0,015 | 0,743 ± 0,018 | 0,192 ± 0,018 | 24,73 ± 2,89% |
| NaiveBayes · none+SMOTE                   | 0,697 ± 0,010 | 0,208 ± 0,010 | 0,665 ± 0,031 | 0,316 ± 0,014 | 0,744 ± 0,017 | 0,185 ± 0,017 | 25,29 ± 2,86% |
| NaiveBayes · CFS-backward+undersampling   | 0,686 ± 0,012 | 0,205 ± 0,010 | 0,686 ± 0,034 | 0,316 ± 0,015 | 0,758 ± 0,016 | 0,183 ± 0,018 | 25,81 ± 3,03% |
| NaiveBayes · CFS-backward+SMOTE           | 0,683 ± 0,012 | 0,204 ± 0,010 | 0,689 ± 0,033 | 0,314 ± 0,015 | 0,758 ± 0,016 | 0,181 ± 0,018 | 25,96 ± 2,92% |
| IBk · none+none                           | 0,925 ± 0,005 | 0,650 ± 0,027 | 0,640 ± 0,037 | 0,644 ± 0,027 | 0,803 ± 0,019 | 0,603 ± 0,030 | 63,11 ± 3,19% |
| IBk · CFS-backward+none                   | 0,941 ± 0,007 | 0,787 ± 0,047 | 0,605 ± 0,067 | 0,681 ± 0,043 | 0,907 ± 0,041 | 0,649 ± 0,046 | 68,67 ± 3,39% |
| IBk · none+undersampling                  | 0,778 ± 0,013 | 0,302 ± 0,015 | 0,841 ± 0,029 | 0,444 ± 0,018 | 0,806 ± 0,016 | 0,342 ± 0,022 | 54,07 ± 3,34% |
| IBk · none+SMOTE                          | 0,914 ± 0,006 | 0,577 ± 0,027 | 0,689 ± 0,037 | 0,627 ± 0,026 | 0,817 ± 0,018 | 0,579 ± 0,030 | 63,59 ± 3,24% |
| IBk · CFS-backward+undersampling          | 0,818 ± 0,015 | 0,349 ± 0,020 | 0,829 ± 0,038 | 0,491 ± 0,022 | 0,864 ± 0,024 | 0,402 ± 0,027 | 58,50 ± 3,30% |
| IBk · CFS-backward+SMOTE                  | 0,932 ± 0,009 | 0,688 ± 0,045 | 0,659 ± 0,053 | 0,673 ± 0,044 | 0,912 ± 0,039 | 0,635 ± 0,048 | 69,65 ± 3,37% |

Modelli riaddestrati sull'intero training e misurati sul test, che non entra in nessuna scelta. Nella 10x10: media ± deviazione standard delle run sul test (quanto variano da una split all'altra, non l'incertezza della media).

## Confronti 2 e 3: Kappa sul test (10x10-CV)

| Ricetta                    | RandomForest | NaiveBayes | IBk   |
|:---------------------------|--------------|------------|-------|
| none+none                  | 0,675        | 0,216      | 0,603 |
| CFS-backward+none          | 0,652        | 0,230      | 0,649 |
| none+undersampling         | 0,431        | 0,192      | 0,342 |
| none+SMOTE                 | 0,686        | 0,185      | 0,579 |
| CFS-backward+undersampling | 0,418        | 0,183      | 0,402 |
| CFS-backward+SMOTE         | 0,636        | 0,181      | 0,635 |

In colonna (stesso classificatore) l'effetto delle tecniche: confronto 2. In riga (stessa ricetta) il confronto tra classificatori: confronto 3. ZeroR: Kappa 0.

## Classifica per Accuracy sul test (10x10-CV)

| #  | Classificatore · ricetta                  | Accuracy      |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+none                  | 0,945 ± 0,005 |
| 2  | IBk · CFS-backward+none                   | 0,941 ± 0,007 |
| 3  | RandomForest · CFS-backward+none          | 0,940 ± 0,007 |
| 4  | RandomForest · none+SMOTE                 | 0,940 ± 0,006 |
| 5  | IBk · CFS-backward+SMOTE                  | 0,932 ± 0,009 |
| 6  | RandomForest · CFS-backward+SMOTE         | 0,931 ± 0,010 |
| 7  | IBk · none+none                           | 0,925 ± 0,005 |
| 8  | IBk · none+SMOTE                          | 0,914 ± 0,006 |
| 9  | RandomForest · none+undersampling         | 0,827 ± 0,011 |
| 10 | RandomForest · CFS-backward+undersampling | 0,824 ± 0,012 |
| 11 | IBk · CFS-backward+undersampling          | 0,818 ± 0,015 |
| 12 | NaiveBayes · CFS-backward+none            | 0,786 ± 0,010 |
| 13 | IBk · none+undersampling                  | 0,778 ± 0,013 |
| 14 | NaiveBayes · none+none                    | 0,774 ± 0,009 |
| 15 | NaiveBayes · none+undersampling           | 0,709 ± 0,013 |
| 16 | NaiveBayes · none+SMOTE                   | 0,697 ± 0,010 |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,686 ± 0,012 |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,683 ± 0,012 |

ZeroR: 0,894.

## Classifica per Precision sul test (10x10-CV)

| #  | Classificatore · ricetta                  | Precision     |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+none                  | 0,807 ± 0,030 |
| 2  | IBk · CFS-backward+none                   | 0,787 ± 0,047 |
| 3  | RandomForest · CFS-backward+none          | 0,776 ± 0,039 |
| 4  | RandomForest · none+SMOTE                 | 0,715 ± 0,032 |
| 5  | IBk · CFS-backward+SMOTE                  | 0,688 ± 0,045 |
| 6  | RandomForest · CFS-backward+SMOTE         | 0,678 ± 0,053 |
| 7  | IBk · none+none                           | 0,650 ± 0,027 |
| 8  | IBk · none+SMOTE                          | 0,577 ± 0,027 |
| 9  | RandomForest · none+undersampling         | 0,366 ± 0,018 |
| 10 | RandomForest · CFS-backward+undersampling | 0,359 ± 0,019 |
| 11 | IBk · CFS-backward+undersampling          | 0,349 ± 0,020 |
| 12 | IBk · none+undersampling                  | 0,302 ± 0,015 |
| 13 | NaiveBayes · CFS-backward+none            | 0,252 ± 0,016 |
| 14 | NaiveBayes · none+none                    | 0,240 ± 0,014 |
| 15 | NaiveBayes · none+undersampling           | 0,213 ± 0,011 |
| 16 | NaiveBayes · none+SMOTE                   | 0,208 ± 0,010 |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,205 ± 0,010 |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,204 ± 0,010 |

ZeroR: n.d..

## Classifica per Recall sul test (10x10-CV)

| #  | Classificatore · ricetta                  | Recall        |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+undersampling         | 0,873 ± 0,026 |
| 2  | RandomForest · CFS-backward+undersampling | 0,848 ± 0,030 |
| 3  | IBk · none+undersampling                  | 0,841 ± 0,029 |
| 4  | IBk · CFS-backward+undersampling          | 0,829 ± 0,038 |
| 5  | RandomForest · none+SMOTE                 | 0,724 ± 0,034 |
| 6  | NaiveBayes · CFS-backward+SMOTE           | 0,689 ± 0,033 |
| 7  | IBk · none+SMOTE                          | 0,689 ± 0,037 |
| 8  | NaiveBayes · CFS-backward+undersampling   | 0,686 ± 0,034 |
| 9  | RandomForest · CFS-backward+SMOTE         | 0,673 ± 0,048 |
| 10 | NaiveBayes · none+SMOTE                   | 0,665 ± 0,031 |
| 11 | IBk · CFS-backward+SMOTE                  | 0,659 ± 0,053 |
| 12 | NaiveBayes · none+undersampling           | 0,650 ± 0,036 |
| 13 | IBk · none+none                           | 0,640 ± 0,037 |
| 14 | RandomForest · none+none                  | 0,627 ± 0,041 |
| 15 | RandomForest · CFS-backward+none          | 0,612 ± 0,046 |
| 16 | IBk · CFS-backward+none                   | 0,605 ± 0,067 |
| 17 | NaiveBayes · none+none                    | 0,526 ± 0,032 |
| 18 | NaiveBayes · CFS-backward+none            | 0,523 ± 0,030 |

ZeroR: 0,000.

## Classifica per F1 sul test (10x10-CV)

| #  | Classificatore · ricetta                  | F1            |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+SMOTE                 | 0,719 ± 0,028 |
| 2  | RandomForest · none+none                  | 0,705 ± 0,031 |
| 3  | RandomForest · CFS-backward+none          | 0,684 ± 0,040 |
| 4  | IBk · CFS-backward+none                   | 0,681 ± 0,043 |
| 5  | RandomForest · CFS-backward+SMOTE         | 0,675 ± 0,045 |
| 6  | IBk · CFS-backward+SMOTE                  | 0,673 ± 0,044 |
| 7  | IBk · none+none                           | 0,644 ± 0,027 |
| 8  | IBk · none+SMOTE                          | 0,627 ± 0,026 |
| 9  | RandomForest · none+undersampling         | 0,516 ± 0,020 |
| 10 | RandomForest · CFS-backward+undersampling | 0,505 ± 0,022 |
| 11 | IBk · CFS-backward+undersampling          | 0,491 ± 0,022 |
| 12 | IBk · none+undersampling                  | 0,444 ± 0,018 |
| 13 | NaiveBayes · CFS-backward+none            | 0,340 ± 0,020 |
| 14 | NaiveBayes · none+none                    | 0,329 ± 0,018 |
| 15 | NaiveBayes · none+undersampling           | 0,320 ± 0,015 |
| 16 | NaiveBayes · none+SMOTE                   | 0,316 ± 0,014 |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,316 ± 0,015 |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,314 ± 0,015 |

ZeroR: n.d..

## Classifica per AUC sul test (10x10-CV)

| #  | Classificatore · ricetta                  | AUC           |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+SMOTE                 | 0,945 ± 0,011 |
| 2  | RandomForest · none+none                  | 0,943 ± 0,012 |
| 3  | RandomForest · CFS-backward+SMOTE         | 0,932 ± 0,016 |
| 4  | RandomForest · CFS-backward+none          | 0,926 ± 0,017 |
| 5  | RandomForest · none+undersampling         | 0,921 ± 0,012 |
| 6  | RandomForest · CFS-backward+undersampling | 0,917 ± 0,012 |
| 7  | IBk · CFS-backward+SMOTE                  | 0,912 ± 0,039 |
| 8  | IBk · CFS-backward+none                   | 0,907 ± 0,041 |
| 9  | IBk · CFS-backward+undersampling          | 0,864 ± 0,024 |
| 10 | IBk · none+SMOTE                          | 0,817 ± 0,018 |
| 11 | IBk · none+undersampling                  | 0,806 ± 0,016 |
| 12 | IBk · none+none                           | 0,803 ± 0,019 |
| 13 | NaiveBayes · CFS-backward+none            | 0,758 ± 0,016 |
| 14 | NaiveBayes · CFS-backward+undersampling   | 0,758 ± 0,016 |
| 15 | NaiveBayes · CFS-backward+SMOTE           | 0,758 ± 0,016 |
| 16 | NaiveBayes · none+SMOTE                   | 0,744 ± 0,017 |
| 17 | NaiveBayes · none+none                    | 0,743 ± 0,017 |
| 18 | NaiveBayes · none+undersampling           | 0,743 ± 0,018 |

ZeroR: 0,500.

## Classifica per Kappa sul test (10x10-CV)

| #  | Classificatore · ricetta                  | Kappa         |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+SMOTE                 | 0,686 ± 0,031 |
| 2  | RandomForest · none+none                  | 0,675 ± 0,034 |
| 3  | RandomForest · CFS-backward+none          | 0,652 ± 0,044 |
| 4  | IBk · CFS-backward+none                   | 0,649 ± 0,046 |
| 5  | RandomForest · CFS-backward+SMOTE         | 0,636 ± 0,050 |
| 6  | IBk · CFS-backward+SMOTE                  | 0,635 ± 0,048 |
| 7  | IBk · none+none                           | 0,603 ± 0,030 |
| 8  | IBk · none+SMOTE                          | 0,579 ± 0,030 |
| 9  | RandomForest · none+undersampling         | 0,431 ± 0,024 |
| 10 | RandomForest · CFS-backward+undersampling | 0,418 ± 0,026 |
| 11 | IBk · CFS-backward+undersampling          | 0,402 ± 0,027 |
| 12 | IBk · none+undersampling                  | 0,342 ± 0,022 |
| 13 | NaiveBayes · CFS-backward+none            | 0,230 ± 0,024 |
| 14 | NaiveBayes · none+none                    | 0,216 ± 0,022 |
| 15 | NaiveBayes · none+undersampling           | 0,192 ± 0,018 |
| 16 | NaiveBayes · none+SMOTE                   | 0,185 ± 0,017 |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,183 ± 0,018 |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,181 ± 0,018 |

ZeroR: 0,000.

## Classifica per NPofB20 sul test (10x10-CV)

| #  | Classificatore · ricetta                  | NPofB20       |
|:---|-------------------------------------------|---------------|
| 1  | RandomForest · none+none                  | 74,11 ± 2,85% |
| 2  | RandomForest · none+SMOTE                 | 72,69 ± 2,99% |
| 3  | RandomForest · CFS-backward+SMOTE         | 71,28 ± 3,29% |
| 4  | RandomForest · CFS-backward+none          | 70,77 ± 3,40% |
| 5  | IBk · CFS-backward+SMOTE                  | 69,65 ± 3,37% |
| 6  | IBk · CFS-backward+none                   | 68,67 ± 3,39% |
| 7  | IBk · none+SMOTE                          | 63,59 ± 3,24% |
| 8  | IBk · none+none                           | 63,11 ± 3,19% |
| 9  | IBk · CFS-backward+undersampling          | 58,50 ± 3,30% |
| 10 | RandomForest · CFS-backward+undersampling | 57,18 ± 2,92% |
| 11 | RandomForest · none+undersampling         | 55,63 ± 3,14% |
| 12 | IBk · none+undersampling                  | 54,07 ± 3,34% |
| 13 | NaiveBayes · CFS-backward+SMOTE           | 25,96 ± 2,92% |
| 14 | NaiveBayes · CFS-backward+undersampling   | 25,81 ± 3,03% |
| 15 | NaiveBayes · none+SMOTE                   | 25,29 ± 2,86% |
| 16 | NaiveBayes · none+undersampling           | 24,73 ± 2,89% |
| 17 | NaiveBayes · none+none                    | 23,33 ± 2,67% |
| 18 | NaiveBayes · CFS-backward+none            | 22,67 ± 2,61% |

ZeroR: 27,60%.

## Matrici di confusione sul test (10x10-CV)

| Classificatore · ricetta                  | TP    | FP    | TN     | FN    | Predette buggy | Predette / reali |
|:------------------------------------------|-------|-------|--------|-------|----------------|------------------|
| ZeroR · none+none                         | 0     | 0     | 138010 | 16290 | 0              | 0,00             |
| RandomForest · none+none                  | 10216 | 2455  | 135555 | 6074  | 12671          | 0,78             |
| RandomForest · CFS-backward+none          | 9977  | 2880  | 135130 | 6313  | 12857          | 0,79             |
| RandomForest · none+undersampling         | 14215 | 24646 | 113364 | 2075  | 38861          | 2,39             |
| RandomForest · none+SMOTE                 | 11795 | 4726  | 133284 | 4495  | 16521          | 1,01             |
| RandomForest · CFS-backward+undersampling | 13812 | 24693 | 113317 | 2478  | 38505          | 2,36             |
| RandomForest · CFS-backward+SMOTE         | 10956 | 5239  | 132771 | 5334  | 16195          | 0,99             |
| NaiveBayes · none+none                    | 8575  | 27208 | 110802 | 7715  | 35783          | 2,20             |
| NaiveBayes · CFS-backward+none            | 8513  | 25286 | 112724 | 7777  | 33799          | 2,07             |
| NaiveBayes · none+undersampling           | 10589 | 39246 | 98764  | 5701  | 49835          | 3,06             |
| NaiveBayes · none+SMOTE                   | 10827 | 41366 | 96644  | 5463  | 52193          | 3,20             |
| NaiveBayes · CFS-backward+undersampling   | 11177 | 43345 | 94665  | 5113  | 54522          | 3,35             |
| NaiveBayes · CFS-backward+SMOTE           | 11223 | 43909 | 94101  | 5067  | 55132          | 3,38             |
| IBk · none+none                           | 10428 | 5636  | 132374 | 5862  | 16064          | 0,99             |
| IBk · CFS-backward+none                   | 9857  | 2720  | 135290 | 6433  | 12577          | 0,77             |
| IBk · none+undersampling                  | 13692 | 31675 | 106335 | 2598  | 45367          | 2,78             |
| IBk · none+SMOTE                          | 11218 | 8250  | 129760 | 5072  | 19468          | 1,20             |
| IBk · CFS-backward+undersampling          | 13498 | 25295 | 112715 | 2792  | 38793          | 2,38             |
| IBk · CFS-backward+SMOTE                  | 10741 | 4889  | 133121 | 5549  | 15630          | 0,96             |

Somma delle 100 run sul test: ogni riga del dataset compare 10 volte (una per ripetizione). Predette / reali = (TP + FP) / (TP + FN): 1 vuol dire che il modello predice tante buggy quante ce ne sono.

## Scelte sul validation (OrderedHoldout-80/20)

| Classificatore | none+none | CFS-backward+none | none+undersampling | none+SMOTE | CFS-backward+undersampling | CFS-backward+SMOTE |
|:---------------|-----------|-------------------|--------------------|------------|----------------------------|--------------------|
| RandomForest   | 0 / 0     | 0 / 0             | 0 / 0              | 1 / 0      | 0 / 0                      | 0 / 0              |
| NaiveBayes     | 0 / 0     | 1 / 0             | 0 / 0              | 0 / 0      | 0 / 0                      | 0 / 0              |
| IBk            | 0 / 0     | 1 / 1             | 0 / 0              | 0 / 0      | 0 / 0                      | 0 / 0              |

Scelta / campione: in quante split su 1 la ricetta è stata scelta per quel classificatore (Kappa → AUC → semplicità) e in quante è diventata il campione della split. Ogni riga somma a 1 nelle scelte; tutta la tabella somma a 1 nei campioni.

## Il migliore per maggioranza, sul test (OrderedHoldout-80/20)

| Configurazione                                            | Accuracy | Precision | Recall | F1    | AUC   | Kappa | NPofB20 |
|:----------------------------------------------------------|----------|-----------|--------|-------|-------|-------|---------|
| RandomForest · none+SMOTE (scelta 1)                      | 0,963    | 0,463     | 0,330  | 0,386 | 0,798 | 0,367 | 44,35%  |
| NaiveBayes · CFS-backward+none (scelta 1)                 | 0,791    | 0,085     | 0,504  | 0,146 | 0,683 | 0,091 | 21,74%  |
| IBk · CFS-backward+none (scelta 1, campione 1 ← CAMPIONE) | 0,969    | 0,638     | 0,261  | 0,370 | 0,762 | 0,357 | 45,22%  |
| ZeroR                                                     | 0,965    | n.d.      | 0,000  | n.d.  | 0,500 | 0,000 | 22,61%  |

Il migliore di ogni classificatore è la ricetta scelta più spesso dal validation; il campione è la configurazione indicata più spesso come campione (segnata nella sua riga, o in una riga a parte se non coincide con il migliore del suo classificatore). Il controllo (solo 10x10: nell'80/20 c'è una sola split) è la media delle versioni scelte in ogni split (ricette diverse da split a split). Nella 10x10: media ± deviazione standard delle run sul test (quanto variano da una split all'altra, non l'incertezza della media).

## Tutte le configurazioni sul validation (OrderedHoldout-80/20)

| Classificatore · ricetta                    | Accuracy | Precision | Recall | F1    | AUC   | Kappa | NPofB20 |
|:--------------------------------------------|----------|-----------|--------|-------|-------|-------|---------|
| RandomForest · none+none                    | 0,905    | 0,112     | 0,222  | 0,149 | 0,712 | 0,104 | 13,33%  |
| RandomForest · CFS-backward+none            | 0,911    | 0,101     | 0,178  | 0,129 | 0,765 | 0,086 | 18,89%  |
| RandomForest · none+undersampling           | 0,777    | 0,082     | 0,489  | 0,141 | 0,737 | 0,082 | 18,89%  |
| RandomForest · none+SMOTE ← scelta          | 0,834    | 0,101     | 0,433  | 0,163 | 0,748 | 0,109 | 22,22%  |
| RandomForest · CFS-backward+undersampling   | 0,778    | 0,087     | 0,522  | 0,149 | 0,758 | 0,091 | 21,11%  |
| RandomForest · CFS-backward+SMOTE           | 0,818    | 0,097     | 0,467  | 0,161 | 0,763 | 0,105 | 26,67%  |
| NaiveBayes · none+none                      | 0,770    | 0,075     | 0,456  | 0,129 | 0,646 | 0,069 | 14,44%  |
| NaiveBayes · CFS-backward+none ← scelta     | 0,787    | 0,092     | 0,533  | 0,157 | 0,686 | 0,100 | 20,00%  |
| NaiveBayes · none+undersampling             | 0,700    | 0,063     | 0,511  | 0,113 | 0,642 | 0,050 | 17,78%  |
| NaiveBayes · none+SMOTE                     | 0,703    | 0,064     | 0,511  | 0,114 | 0,633 | 0,051 | 17,78%  |
| NaiveBayes · CFS-backward+undersampling     | 0,702    | 0,071     | 0,578  | 0,126 | 0,684 | 0,064 | 20,00%  |
| NaiveBayes · CFS-backward+SMOTE             | 0,702    | 0,072     | 0,589  | 0,129 | 0,684 | 0,066 | 20,00%  |
| IBk · none+none                             | 0,865    | 0,076     | 0,233  | 0,114 | 0,569 | 0,062 | 20,00%  |
| IBk · CFS-backward+none ← scelta e campione | 0,885    | 0,115     | 0,311  | 0,168 | 0,684 | 0,120 | 27,78%  |
| IBk · none+undersampling                    | 0,728    | 0,075     | 0,556  | 0,132 | 0,645 | 0,071 | 22,22%  |
| IBk · none+SMOTE                            | 0,819    | 0,082     | 0,378  | 0,135 | 0,612 | 0,078 | 24,44%  |
| IBk · CFS-backward+undersampling            | 0,739    | 0,080     | 0,567  | 0,140 | 0,677 | 0,079 | 24,44%  |
| IBk · CFS-backward+SMOTE                    | 0,802    | 0,085     | 0,444  | 0,143 | 0,700 | 0,086 | 24,44%  |

Valori usati solo per scegliere (training interno → validation). ZeroR non è in gara e non si misura sul validation.

## Tutte le configurazioni sul test (OrderedHoldout-80/20)

| Classificatore · ricetta                    | Accuracy | Precision | Recall | F1    | AUC   | Kappa | NPofB20 |
|:--------------------------------------------|----------|-----------|--------|-------|-------|-------|---------|
| ZeroR · none+none                           | 0,965    | n.d.      | 0,000  | n.d.  | 0,500 | 0,000 | 22,61%  |
| RandomForest · none+none                    | 0,970    | 0,682     | 0,261  | 0,377 | 0,802 | 0,365 | 42,61%  |
| RandomForest · CFS-backward+none            | 0,970    | 0,691     | 0,252  | 0,369 | 0,806 | 0,357 | 48,70%  |
| RandomForest · none+undersampling           | 0,880    | 0,150     | 0,513  | 0,232 | 0,813 | 0,188 | 40,00%  |
| RandomForest · none+SMOTE ← scelta          | 0,963    | 0,463     | 0,330  | 0,386 | 0,798 | 0,367 | 44,35%  |
| RandomForest · CFS-backward+undersampling   | 0,855    | 0,128     | 0,530  | 0,206 | 0,816 | 0,158 | 31,30%  |
| RandomForest · CFS-backward+SMOTE           | 0,968    | 0,615     | 0,278  | 0,383 | 0,805 | 0,369 | 49,57%  |
| NaiveBayes · none+none                      | 0,786    | 0,083     | 0,504  | 0,143 | 0,676 | 0,087 | 21,74%  |
| NaiveBayes · CFS-backward+none ← scelta     | 0,791    | 0,085     | 0,504  | 0,146 | 0,683 | 0,091 | 21,74%  |
| NaiveBayes · none+undersampling             | 0,730    | 0,072     | 0,557  | 0,128 | 0,676 | 0,069 | 21,74%  |
| NaiveBayes · none+SMOTE                     | 0,704    | 0,066     | 0,557  | 0,117 | 0,673 | 0,058 | 19,13%  |
| NaiveBayes · CFS-backward+undersampling     | 0,687    | 0,064     | 0,574  | 0,115 | 0,683 | 0,055 | 20,00%  |
| NaiveBayes · CFS-backward+SMOTE             | 0,686    | 0,064     | 0,574  | 0,115 | 0,682 | 0,054 | 20,00%  |
| IBk · none+none                             | 0,951    | 0,304     | 0,296  | 0,300 | 0,641 | 0,274 | 40,00%  |
| IBk · CFS-backward+none ← scelta e campione | 0,969    | 0,638     | 0,261  | 0,370 | 0,762 | 0,357 | 45,22%  |
| IBk · none+undersampling                    | 0,784    | 0,095     | 0,600  | 0,164 | 0,696 | 0,110 | 33,91%  |
| IBk · none+SMOTE                            | 0,940    | 0,239     | 0,322  | 0,274 | 0,648 | 0,243 | 40,87%  |
| IBk · CFS-backward+undersampling            | 0,840    | 0,122     | 0,565  | 0,200 | 0,762 | 0,151 | 43,48%  |
| IBk · CFS-backward+SMOTE                    | 0,966    | 0,525     | 0,278  | 0,364 | 0,766 | 0,348 | 46,09%  |

Modelli riaddestrati sull'intero training e misurati sul test, che non entra in nessuna scelta.

## Confronti 2 e 3: Kappa sul test (OrderedHoldout-80/20)

| Ricetta                    | RandomForest | NaiveBayes | IBk   |
|:---------------------------|--------------|------------|-------|
| none+none                  | 0,365        | 0,087      | 0,274 |
| CFS-backward+none          | 0,357        | 0,091      | 0,357 |
| none+undersampling         | 0,188        | 0,069      | 0,110 |
| none+SMOTE                 | 0,367        | 0,058      | 0,243 |
| CFS-backward+undersampling | 0,158        | 0,055      | 0,151 |
| CFS-backward+SMOTE         | 0,369        | 0,054      | 0,348 |

In colonna (stesso classificatore) l'effetto delle tecniche: confronto 2. In riga (stessa ricetta) il confronto tra classificatori: confronto 3. ZeroR: Kappa 0.

## Classifica per Accuracy sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | Accuracy |
|:---|-------------------------------------------|----------|
| 1  | RandomForest · none+none                  | 0,970    |
| 2  | RandomForest · CFS-backward+none          | 0,970    |
| 3  | IBk · CFS-backward+none                   | 0,969    |
| 4  | RandomForest · CFS-backward+SMOTE         | 0,968    |
| 5  | IBk · CFS-backward+SMOTE                  | 0,966    |
| 6  | RandomForest · none+SMOTE                 | 0,963    |
| 7  | IBk · none+none                           | 0,951    |
| 8  | IBk · none+SMOTE                          | 0,940    |
| 9  | RandomForest · none+undersampling         | 0,880    |
| 10 | RandomForest · CFS-backward+undersampling | 0,855    |
| 11 | IBk · CFS-backward+undersampling          | 0,840    |
| 12 | NaiveBayes · CFS-backward+none            | 0,791    |
| 13 | NaiveBayes · none+none                    | 0,786    |
| 14 | IBk · none+undersampling                  | 0,784    |
| 15 | NaiveBayes · none+undersampling           | 0,730    |
| 16 | NaiveBayes · none+SMOTE                   | 0,704    |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,687    |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,686    |

ZeroR: 0,965.

## Classifica per Precision sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | Precision |
|:---|-------------------------------------------|-----------|
| 1  | RandomForest · CFS-backward+none          | 0,691     |
| 2  | RandomForest · none+none                  | 0,682     |
| 3  | IBk · CFS-backward+none                   | 0,638     |
| 4  | RandomForest · CFS-backward+SMOTE         | 0,615     |
| 5  | IBk · CFS-backward+SMOTE                  | 0,525     |
| 6  | RandomForest · none+SMOTE                 | 0,463     |
| 7  | IBk · none+none                           | 0,304     |
| 8  | IBk · none+SMOTE                          | 0,239     |
| 9  | RandomForest · none+undersampling         | 0,150     |
| 10 | RandomForest · CFS-backward+undersampling | 0,128     |
| 11 | IBk · CFS-backward+undersampling          | 0,122     |
| 12 | IBk · none+undersampling                  | 0,095     |
| 13 | NaiveBayes · CFS-backward+none            | 0,085     |
| 14 | NaiveBayes · none+none                    | 0,083     |
| 15 | NaiveBayes · none+undersampling           | 0,072     |
| 16 | NaiveBayes · none+SMOTE                   | 0,066     |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,064     |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,064     |

ZeroR: n.d..

## Classifica per Recall sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | Recall |
|:---|-------------------------------------------|--------|
| 1  | IBk · none+undersampling                  | 0,600  |
| 2  | NaiveBayes · CFS-backward+undersampling   | 0,574  |
| 3  | NaiveBayes · CFS-backward+SMOTE           | 0,574  |
| 4  | IBk · CFS-backward+undersampling          | 0,565  |
| 5  | NaiveBayes · none+undersampling           | 0,557  |
| 6  | NaiveBayes · none+SMOTE                   | 0,557  |
| 7  | RandomForest · CFS-backward+undersampling | 0,530  |
| 8  | RandomForest · none+undersampling         | 0,513  |
| 9  | NaiveBayes · none+none                    | 0,504  |
| 10 | NaiveBayes · CFS-backward+none            | 0,504  |
| 11 | RandomForest · none+SMOTE                 | 0,330  |
| 12 | IBk · none+SMOTE                          | 0,322  |
| 13 | IBk · none+none                           | 0,296  |
| 14 | RandomForest · CFS-backward+SMOTE         | 0,278  |
| 15 | IBk · CFS-backward+SMOTE                  | 0,278  |
| 16 | RandomForest · none+none                  | 0,261  |
| 17 | IBk · CFS-backward+none                   | 0,261  |
| 18 | RandomForest · CFS-backward+none          | 0,252  |

ZeroR: 0,000.

## Classifica per F1 sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | F1    |
|:---|-------------------------------------------|-------|
| 1  | RandomForest · none+SMOTE                 | 0,386 |
| 2  | RandomForest · CFS-backward+SMOTE         | 0,383 |
| 3  | RandomForest · none+none                  | 0,377 |
| 4  | IBk · CFS-backward+none                   | 0,370 |
| 5  | RandomForest · CFS-backward+none          | 0,369 |
| 6  | IBk · CFS-backward+SMOTE                  | 0,364 |
| 7  | IBk · none+none                           | 0,300 |
| 8  | IBk · none+SMOTE                          | 0,274 |
| 9  | RandomForest · none+undersampling         | 0,232 |
| 10 | RandomForest · CFS-backward+undersampling | 0,206 |
| 11 | IBk · CFS-backward+undersampling          | 0,200 |
| 12 | IBk · none+undersampling                  | 0,164 |
| 13 | NaiveBayes · CFS-backward+none            | 0,146 |
| 14 | NaiveBayes · none+none                    | 0,143 |
| 15 | NaiveBayes · none+undersampling           | 0,128 |
| 16 | NaiveBayes · none+SMOTE                   | 0,117 |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,115 |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,115 |

ZeroR: n.d..

## Classifica per AUC sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | AUC   |
|:---|-------------------------------------------|-------|
| 1  | RandomForest · CFS-backward+undersampling | 0,816 |
| 2  | RandomForest · none+undersampling         | 0,813 |
| 3  | RandomForest · CFS-backward+none          | 0,806 |
| 4  | RandomForest · CFS-backward+SMOTE         | 0,805 |
| 5  | RandomForest · none+none                  | 0,802 |
| 6  | RandomForest · none+SMOTE                 | 0,798 |
| 7  | IBk · CFS-backward+SMOTE                  | 0,766 |
| 8  | IBk · CFS-backward+none                   | 0,762 |
| 9  | IBk · CFS-backward+undersampling          | 0,762 |
| 10 | IBk · none+undersampling                  | 0,696 |
| 11 | NaiveBayes · CFS-backward+undersampling   | 0,683 |
| 12 | NaiveBayes · CFS-backward+none            | 0,683 |
| 13 | NaiveBayes · CFS-backward+SMOTE           | 0,682 |
| 14 | NaiveBayes · none+undersampling           | 0,676 |
| 15 | NaiveBayes · none+none                    | 0,676 |
| 16 | NaiveBayes · none+SMOTE                   | 0,673 |
| 17 | IBk · none+SMOTE                          | 0,648 |
| 18 | IBk · none+none                           | 0,641 |

ZeroR: 0,500.

## Classifica per Kappa sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | Kappa |
|:---|-------------------------------------------|-------|
| 1  | RandomForest · CFS-backward+SMOTE         | 0,369 |
| 2  | RandomForest · none+SMOTE                 | 0,367 |
| 3  | RandomForest · none+none                  | 0,365 |
| 4  | RandomForest · CFS-backward+none          | 0,357 |
| 5  | IBk · CFS-backward+none                   | 0,357 |
| 6  | IBk · CFS-backward+SMOTE                  | 0,348 |
| 7  | IBk · none+none                           | 0,274 |
| 8  | IBk · none+SMOTE                          | 0,243 |
| 9  | RandomForest · none+undersampling         | 0,188 |
| 10 | RandomForest · CFS-backward+undersampling | 0,158 |
| 11 | IBk · CFS-backward+undersampling          | 0,151 |
| 12 | IBk · none+undersampling                  | 0,110 |
| 13 | NaiveBayes · CFS-backward+none            | 0,091 |
| 14 | NaiveBayes · none+none                    | 0,087 |
| 15 | NaiveBayes · none+undersampling           | 0,069 |
| 16 | NaiveBayes · none+SMOTE                   | 0,058 |
| 17 | NaiveBayes · CFS-backward+undersampling   | 0,055 |
| 18 | NaiveBayes · CFS-backward+SMOTE           | 0,054 |

ZeroR: 0,000.

## Classifica per NPofB20 sul test (OrderedHoldout-80/20)

| #  | Classificatore · ricetta                  | NPofB20 |
|:---|-------------------------------------------|---------|
| 1  | RandomForest · CFS-backward+SMOTE         | 49,57%  |
| 2  | RandomForest · CFS-backward+none          | 48,70%  |
| 3  | IBk · CFS-backward+SMOTE                  | 46,09%  |
| 4  | IBk · CFS-backward+none                   | 45,22%  |
| 5  | RandomForest · none+SMOTE                 | 44,35%  |
| 6  | IBk · CFS-backward+undersampling          | 43,48%  |
| 7  | RandomForest · none+none                  | 42,61%  |
| 8  | IBk · none+SMOTE                          | 40,87%  |
| 9  | RandomForest · none+undersampling         | 40,00%  |
| 10 | IBk · none+none                           | 40,00%  |
| 11 | IBk · none+undersampling                  | 33,91%  |
| 12 | RandomForest · CFS-backward+undersampling | 31,30%  |
| 13 | NaiveBayes · none+none                    | 21,74%  |
| 14 | NaiveBayes · CFS-backward+none            | 21,74%  |
| 15 | NaiveBayes · none+undersampling           | 21,74%  |
| 16 | NaiveBayes · CFS-backward+undersampling   | 20,00%  |
| 17 | NaiveBayes · CFS-backward+SMOTE           | 20,00%  |
| 18 | NaiveBayes · none+SMOTE                   | 19,13%  |

ZeroR: 22,61%.

## Matrici di confusione sul test (OrderedHoldout-80/20)

| Classificatore · ricetta                  | TP | FP  | TN   | FN  | Predette buggy | Predette / reali |
|:------------------------------------------|----|-----|------|-----|----------------|------------------|
| ZeroR · none+none                         | 0  | 0   | 3133 | 115 | 0              | 0,00             |
| RandomForest · none+none                  | 30 | 14  | 3119 | 85  | 44             | 0,38             |
| RandomForest · CFS-backward+none          | 29 | 13  | 3120 | 86  | 42             | 0,37             |
| RandomForest · none+undersampling         | 59 | 334 | 2799 | 56  | 393            | 3,42             |
| RandomForest · none+SMOTE                 | 38 | 44  | 3089 | 77  | 82             | 0,71             |
| RandomForest · CFS-backward+undersampling | 61 | 417 | 2716 | 54  | 478            | 4,16             |
| RandomForest · CFS-backward+SMOTE         | 32 | 20  | 3113 | 83  | 52             | 0,45             |
| NaiveBayes · none+none                    | 58 | 639 | 2494 | 57  | 697            | 6,06             |
| NaiveBayes · CFS-backward+none            | 58 | 623 | 2510 | 57  | 681            | 5,92             |
| NaiveBayes · none+undersampling           | 64 | 825 | 2308 | 51  | 889            | 7,73             |
| NaiveBayes · none+SMOTE                   | 64 | 911 | 2222 | 51  | 975            | 8,48             |
| NaiveBayes · CFS-backward+undersampling   | 66 | 967 | 2166 | 49  | 1033           | 8,98             |
| NaiveBayes · CFS-backward+SMOTE           | 66 | 970 | 2163 | 49  | 1036           | 9,01             |
| IBk · none+none                           | 34 | 78  | 3055 | 81  | 112            | 0,97             |
| IBk · CFS-backward+none                   | 30 | 17  | 3116 | 85  | 47             | 0,41             |
| IBk · none+undersampling                  | 69 | 657 | 2476 | 46  | 726            | 6,31             |
| IBk · none+SMOTE                          | 37 | 118 | 3015 | 78  | 155            | 1,35             |
| IBk · CFS-backward+undersampling          | 65 | 470 | 2663 | 50  | 535            | 4,65             |
| IBk · CFS-backward+SMOTE                  | 32 | 29  | 3104 | 83  | 61             | 0,53             |

La run unica sul test (release 1.2.3–1.2.6). Predette / reali = (TP + FP) / (TP + FN): 1 vuol dire che il modello predice tante buggy quante ce ne sono.

