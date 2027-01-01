# FARIS — Progetto di Ingegneria del Software (A.A. 2026/2027)

**Università degli Studi di Salerno — Dipartimento di Informatica**  
**Docente:** Prof. Carmine Gravino  
**Team:** NC13 Team  
**Stato attuale:** Documentazione di analisi e progettazione pronta per la revisione (pre-implementazione)

---

## Panoramica del Progetto

**FARIS** è un'applicazione desktop multi-utente progettata per contrastare il fenomeno dell'*information overload*, offrendo una fruizione personalizzata di notizie provenienti da feed RSS.

Le funzionalità principali del sistema comprendono:
- Registrazione, autenticazione e gestione di profili distinti (**Lettore** ed **Esperto** tramite token di convalida).
- Selezione delle tematiche di interesse da un catalogo gerarchico e gestione di fonti RSS predefinite e personali.
- Download, parsing asincrono periodico (ogni 30 minuti) e categorizzazione automatica degli articoli tramite LLM locale.
- Visualizzazione della bacheca filtrata per interessi, lettura in-app delle notizie e consultazione offline in sola lettura.
- Inserimento, modifica ed eliminazione di note editoriali da parte degli utenti **Esperti**.
- Assistente conversazionale locale interrogabile in linguaggio naturale sugli articoli e sugli argomenti di interesse.

---

## Documentazione

| Documento | Versione | Stato | Link |
| :--- | :---: | :--- | :--- |
| **Requirements Analysis Document (RAD)** | 3.0 | Pronto per revisione | [NC13_RAD_ver.3.0.pdf](./docs/deliverables/RAD/NC13_RAD_ver.3.0.pdf) |
| **System Design Document (SDD)** | 3.0 | Pronto per revisione | [NC13_SDD_ver.3.0.pdf](./docs/deliverables/SDD/NC13_SDD_ver.3.0.pdf) |
| **Object Design Document (ODD)** | 2.0 | Pronto per revisione | [NC13_ODD_ver.2.0.pdf](./docs/architecture_decisions/NC13_ODD_ver.2.0.pdf) |
| **Test Plan (TP)** | 1.1 | Pronto per revisione | [NC13_TP_ver.1.1.pdf](./docs/deliverables/TESTING/NC13_TP_ver.1.1.pdf) |
| **Test Case Specification (TCS)** | 1.1 | Pronto per revisione* | [NC13_TCS_ver.1.1.pdf](./docs/deliverables/TESTING/NC13_TCS_ver.1.1.pdf) |
| **Matrice di Tracciabilità** | — | In programma* | — |
| **Test Incident Report (TIR)** | — | In programma | — |
| **Test Summary Report (TSR)** | — | In programma | — |

*\*Una prima parte della Matrice di Tracciabilità è attualmente inclusa nella Test Case Specification (`NC13_TCS_ver.1.1.pdf`) e sarà successivamente estratta in un documento dedicato.*

## Architettura e Stack Tecnologico

Il sistema adotta un'architettura **Three-Tier** combinata con il pattern **MVVM** lato client e l'**Architettura Esagonale (Ports & Adapters)** per la logica applicativa:

- **Linguaggio e Runtime:** Java 21
- **Client Desktop:** JavaFX (FXML, CSS), SQLite (copia locale offline via JPA/Hibernate), Ollama + LangChain4j (assistente conversazionale locale)
- **Server Applicativo:** Spring Boot (API REST), Spring Data JPA / Hibernate, ROME (parsing RSS/Atom), Ollama + LangChain4j (categorizzazione automatica)
- **Database Centrale:** MySQL

---

## Struttura della Repository

```text
.
├── docs/                  # Documentazione di progetto (SOW, RAD, SDD, ODD)
├── implementation/        # Codice sorgente (da popolare in fase di implementazione)
└── README.md              # Presentazione del progetto e indice documenti