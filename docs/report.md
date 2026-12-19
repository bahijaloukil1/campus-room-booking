\# Rapport final — Campus Room Booking



\## 1. Ce que nous avons construit

Application web Spring Boot de réservation de salles universitaires.

Les utilisateurs (Student/Staff) consultent les créneaux disponibles (08:00–20:00, pas de 30 min).

Ils réservent une salle, avec rejet automatique des doubles réservations.

Ils peuvent annuler leurs propres réservations avant le créneau.

Les salles restreintes ne sont réservables que par le Staff.

Tests JUnit 5 + MockMvc, CI GitHub Actions, H2 fichier (app) / mémoire (tests).



\## 2. Déroulement de chaque étape



| Étape | Point positif | Point négatif |

|---|---|---|

| Grilling | 30+ questions ont clarifié des règles invisibles dans le brief (rôles, créneaux, verrou). | Session longue ; a nécessité un arbitrage ADR-002 vs Q13. |

| Spec | Spec publiée dans GitHub Issues #1, relue en équipe. | Conflit de décisions à résoudre avant d'écrire. |

| Tickets | 7 tickets avec critères, Blockers et labels AFK/HITL. | T01 initialement sans page web, corrigé après revue. |

| TDD | 4 cycles RED→GREEN, 13 tests verts. | Skill `implement` non chargé → code-review sautée. |

| Change Request | Processus clarifié → ticket → TDD → PR. | (À compléter selon votre CR réelle.) |

| Retro | 7 améliorations identifiées, priorisées. | Aucune n'a encore été appliquée. |



\## 3. Métriques



| Métrique | Valeur |

|---|---|

| Tickets principaux | 7 |

| Tests au total | 13 |

| Cycles TDD sur T01 | 4 |

| Temps T01 (session) | \~9 min |

| Questions Grilling | \~30–60 |

| Termes Glossary | 15 |

| ADRs | 3+ |



\## 4. Warm-up vs Grilling



| Warm-up (`Build a page to book a room`) | Grilling |

|---|---|

| L'IA a inventé rôles, horaires, règles sans demander. | Rôles Student/Staff, horaires 08:00–20:00, pas de 30 min, anti-double réservation, salles restreintes définis explicitement. |

| Aucune trace des décisions. | Décisions tracées dans GLOSSARY.md, ADRs, session-01.md. |

| Code non testé, non aligné sur un besoin réel. | Spec, tickets, TDD, critères d'acceptation. |



\## 5. Ce que nous ferions différemment

\- Ajouter un hook pre-commit `./mvnw clean verify` (retro #3+#4).

\- Ajouter un pointeur dans AGENTS.md pour charger `implement` et ne pas sauter `code-review` (retro #1).

\- Documenter les recettes PowerShell pour `gh` et Maven (retro #2).





\## Rétrospective — améliorations retenues



1\. \*\*Garde-fou pre-commit avec `clean verify`\*\* : ajouter `.githooks/pre-commit` exécutant `./mvnw clean verify`, documenter `git config core.hooksPath .githooks` dans `AGENTS.md`, et remplacer la règle `./mvnw verify` par `./mvnw clean verify`. Cela évite les faux verts et les échecs sur `target/` obsolète.



2\. \*\*Chargement explicite du skill `implement`\*\* : ajouter dans `AGENTS.md` un pointeur « Ticket work: load .agents/skills/implement/SKILL.md; it composes tdd + code-review » pour que l'étape code-review ne soit plus sautée.

