# axon-integrations

## Prerequisiti macchina

Prima di compilare o avviare il progetto, la macchina di sviluppo deve disporre di:

| Requisito             | Versione / specifica                                                   | Note                                                                                                                                                                                                      |
|:----------------------|:-----------------------------------------------------------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **JDK**               | Java 21 LTS                                                            | Target di compilazione `21`; `maven-enforcer-plugin` accetta solo il range `[21, 22)`. Verifica con `java -version`.                                                                                      |
| **Maven**             | ≥ 3.9.9 (wrapper 3.9.16 incluso)                                       | Non è richiesta un'installazione globale: usare `./mvnw`. Verifica con `./mvnw -v`.                                                                                                                       |
| **Container runtime** | Docker o Podman, compatibile con Quarkus Dev Services e Testcontainers | Il runtime deve essere in esecuzione e raggiungibile dall'utente corrente. Verifica con `docker info` oppure `podman info`. Con Podman rootless, assicurarsi che il socket compatibile Docker sia attivo. |
| **Node.js**           | 22 LTS (≥ 22.22.3)                                                     | Richiesto solo per lo sviluppo del frontend `axon-web`; non è necessario per compilare, testare o eseguire questo modulo backend. Verifica con `node --version`.                                          |
| **Memoria RAM**       | 8 GB minimo, 16 GB consigliati                                         | Il minimo copre IDE, Maven/Quarkus in dev mode e un container Dev Services; 16 GB sono consigliati per più servizi e container in parallelo.                                                              |

> [!NOTE]
> In dev e test, Quarkus Dev Services avvia e arresta automaticamente un container PostgreSQL: `./mvnw quarkus:dev` lo gestisce per la sessione di sviluppo, mentre i test `@QuarkusTest` lo avviano e lo fermano durante l’esecuzione. Il container runtime (Docker o Podman, compatibile con Dev Services/Testcontainers) deve essere in esecuzione e raggiungibile dall’utente corrente.

## Realm di sviluppo (Keycloak)

I servizi backend condividono in sviluppo un’istanza Keycloak Dev Services sul realm `axon`.

- **File realm importato:** `src/main/resources/dev/realm-axon.json` (creato in F1-T05.3).
- **Porta prevista:** `8180` (Keycloak Dev Services condiviso).
- **Avvio:** avviare il servizio con `./mvnw quarkus:dev`; Quarkus Dev Services avvia/riusa il container Keycloak condiviso e importa il realm. Se si avviano più servizi, usare la stessa configurazione Dev Services shared per condividere la stessa istanza.

Utenti **solo di sviluppo** (non usare in produzione):

| Username          | Password                        | Ruolo realm   |
|-------------------|---------------------------------|---------------|
| `dev-developer`   | `dev-only-developer-password`   | `DEVELOPER`   |
| `dev-team-leader` | `dev-only-team-leader-password` | `TEAM_LEADER` |
| `dev-admin`       | `dev-only-admin-password`       | `AXON_ADMIN`  |

> [!WARNING]
> Credenziali esclusivamente per sviluppo locale. Non riutilizzarle in ambienti condivisi o produzione e non inserirle in Secret reali.

## Mailpit (SMTP di sviluppo)

In dev mode, l’UI Mailpit è disponibile su <http://localhost:8082/q/mailpit/>. Se la porta HTTP del servizio viene modificata, usare la porta effettiva di `axon-integrations`.

## Adapter e fixture locali

Gli adapter GitLab e Jira usano client HTTP configurati verso WireMock nei
profili `dev` e `test`. Per la posta, `MailAdapter` usa Quarkus Mailer e
Mailpit.

### Avvio e test

Con Java 21 e un container runtime compatibile attivo:

```bash
./mvnw quarkus:dev
```

WireMock e Mailpit vengono avviati tramite Dev Services. I mapping WireMock
sono in `src/main/wiremock/mappings/` e i body delle fixture in
`src/main/wiremock/__files/`. L'URL dei client GitLab e Jira in dev/test
usa la porta assegnata al Dev Service WireMock.

Per eseguire i test:

```bash
./mvnw clean verify
```

I test usano WireMock e Mailpit locali, senza chiamare GitLab o Jira reali.
Il riepilogo Maven distingue i test Surefire dai test Failsafe eventualmente
saltati.

### Matrice degli adapter

| Porta        | `dev`                    | `test`                   | `prod`                                                                  |
|--------------|--------------------------|--------------------------|-------------------------------------------------------------------------|
| `GitlabPort` | Adapter HTTP → WireMock  | Adapter HTTP → WireMock  | Adapter HTTP con configurazione esterna; flusso live subordinato a T-16 |
| `JiraPort`   | Adapter HTTP → WireMock  | Adapter HTTP → WireMock  | Adapter HTTP con configurazione esterna; flusso live subordinato a T-08 |
| `MailPort`   | Quarkus Mailer → Mailpit | Quarkus Mailer → Mailpit | Quarkus Mailer con configurazione SMTP esterna                          |

I provider di credenziali GitLab e Jira attuali restituiscono il token
fittizio `TESTTOKEN`: **non sono adatti ai flussi live o alla produzione**.
Non usare credenziali reali con WireMock. In produzione non deve esserci
fallback silenzioso a WireMock, Mailpit o mock.

### Scenari WireMock

Gli scenari si selezionano tramite i parametri e il body delle richieste;
i mapping e le fixture nel repository sono la fonte di verità.

| Servizio    | Richiesta/scenario                                       | Risposta simulata  |
|-------------|----------------------------------------------------------|--------------------|
| GitLab      | Lista progetti o ricerca `axon-catalog`                  | Progetti fittizi   |
| GitLab      | Tag del progetto `42`, pagine `1` e `2`                  | Due pagine di tag  |
| GitLab      | Tag del progetto `43`                                    | Lista vuota        |
| GitLab      | Tag del progetto `999`                                   | HTTP 404           |
| Jira parse  | `project = AXON AND status = Open ORDER BY created DESC` | JQL valida         |
| Jira parse  | `project = AXON AND status =`                            | Errore di sintassi |
| Jira search | JQL che inizia con `project = AXON`                      | Issue fittizie     |
| Jira search | JQL che inizia con `project = EMPTY`                     | Lista vuota        |
| Jira search | JQL che inizia con `project = PAGED`                     | Risultati paginati |

L'adapter Jira invia la validazione a `POST /rest/api/3/jql/parse` con
`validation=strict` e la ricerca a `POST /rest/api/3/search/jql`.
Le liste vuote rappresentano risposte valide: non devono essere confuse con
errori o risposte incomplete.

Per simulare **Jira non disponibile** in dev, si può aggiungere
temporaneamente un mapping con priorità superiore a quelli esistenti, ad
esempio `src/main/wiremock/mappings/jira-unavailable-local.json`:

```json
{
  "priority": 1,
  "request": {
    "method": "POST",
    "urlPath": "/rest/api/3/jql/parse",
    "bodyPatterns": [
      {
        "matchesJsonPath": "$.queries[?(@ == 'project = UNAVAILABLE')]"
      }
    ]
  },
  "response": {
    "status": 503,
    "headers": { "Content-Type": "application/json" },
    "jsonBody": {
      "errorMessages": ["Jira temporarily unavailable"],
      "errors": {}
    }
  }
}
```

Riavviare dev mode dopo aver aggiunto il mapping e usare la JQL esatta
`project = UNAVAILABLE`. Al termine, rimuovere il mapping temporaneo e
riavviare. Il 503 deve essere trattato come errore upstream, non come
validazione negativa o lista vuota.

Per dettagli su endpoint, fixture e casi difensivi, vedere nel repository
ombrello `docs/wiremock-gitlab.md` e `docs/wiremock-jira.md`.
I test simulati non costituiscono verifica dei flussi live.

## Confine del servizio (§3.1)

Questo servizio è uno dei tre servizi di dominio di **Axon**. Il riferimento vincolante è il §3.1 ("Confini applicativi") e il §3.2 ("Comunicazione browser e ingress") del repository ombrello [`francescomuia/axon`](https://github.com/francescomuia/axon) (`docs/progettazione-tecnica-mvp.md`).

Regole trasversali:

- Ogni servizio è l' **unico proprietario del proprio schema PostgreSQL** (`axon_integrations`) con changelog Liquibase separato; le migrazioni devono essere compatibili con i rollout. Nessun accesso diretto al database di un altro servizio.
- L'accesso ai dati di un altro dominio avviene solo tramite **contratti espliciti**: REST sincrone (letture/validazioni interattive) o eventi asincroni approvati (outbox transazionale, at-least-once, deduplica consumer su `eventId` — policy in §3.3).
- Autenticazione service-to-service: **OAuth 2.0 client credentials** con identità macchina distinta per servizio e TLS. Il bearer token dell'utente non va mai inoltrato tra servizi.
- Quarkus applica autorizzazione e regole di dominio **lato server** in ogni servizio; Angular non è autorità su permessi o transizioni.
- Nessun segreto in questo repository, nelle immagini o nei log.

- **Responsabilità:** adapter GitLab/Jira/SMTP; token tecnici OAuth/API; query incident/JQL; reminder (processo interno a questo servizio); persistenza di esiti e consegne delle notifiche.
- **Owner dei dati:** configurazioni/credenziali d'integrazione (cifrate applicativamente, chiave in Secret Kubernetes separata dal DB), esiti e consegne notifiche (schema `axon_integrations`).
- **Interfacce:**
    - REST sincrone per letture interattive richieste dagli altri servizi: tag Git per `axon-release`, validazione JQL interattiva (gate T-08) e/o query di background con token tecnico della macro-app.
    - Eventuali consumer di eventi cross-service sono da identificare prima dell'implementazione (§3.3).
- **Regola operativa:** GitLab non è raggiungibile dalle workstation degli sviluppatori; gli adapter vanno sviluppati con mock/fake in locale e le verifiche live eseguite dall'ambiente applicativo.
- **Fuori perimetro:** dominio catalogo e membership (`axon-catalog`); Release/snapshot/promozioni (`axon-release`); codice agnostico condiviso (`axon-common`).
- **Ingress:** esposto su `api.axon.fmuiapps.com` con prefisso `/integrations/*` (path preservato, senza rewrite); gli endpoint interni non sono esposti dall'Ingress (§3.2).

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/axon-integrations-1.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- REST ([guide](https://quarkus.io/guides/rest)): Build RESTful web services and APIs using Jakarta REST (formerly
  JAX-RS)

## Realm Keycloak di sviluppo

In locale, Keycloak Dev Services importa
`src/main/resources/dev/realm-axon.json` nel realm `axon`.

Sono disponibili tre utenti di prova:

| Utente | Ruolo realm |
|---|---|
| `dev-developer` | `DEVELOPER` |
| `dev-team-leader` | `TEAM_LEADER` |
| `dev-admin` | `AXON_ADMIN` |

Le password sono valori fittizi **dev-only**, consultabili nel file del realm.
Il client web locale è `axon-web-dev`; il client machine-to-machine è
`axon-m2m-dev`, anch'esso configurato con un secret fittizio dev-only.

**Il realm e tutte le sue credenziali sono esclusivamente per sviluppo locale:
non usarli né promuoverli in ambienti condivisi, collaudo o produzione.**

La copia di riferimento del realm si trova in `docs/dev/realm-axon.json`
nel repository ombrello. Per aggiornarla e sincronizzare le copie nei servizi,
seguire `docs/dev/README.md` dell'ombrello.

Una modifica al file non aggiorna automaticamente un realm già importato:
occorre ricreare il Dev Service e verificare la nuova importazione.

### Modificare utenti, ruoli o password

1. Modificare la copia di riferimento
   `docs/dev/realm-axon.json` nel repository ombrello:
    - per cambiare una password, aggiornare la credenziale dell'utente;
    - per aggiungere un ruolo, inserirlo tra i ruoli realm;
    - per aggiungere un utente, definirlo con credenziali fittizie dev-only
      e assegnargli i ruoli necessari.
2. Sincronizzare le copie nei tre backend seguendo `docs/dev/README.md`
   dell'ombrello.
3. Ricreare il Keycloak Dev Service locale e verificare che il realm aggiornato
   sia stato importato. Una modifica al JSON non aggiorna automaticamente un
   realm già attivo.
4. Per verificare un utente o un ruolo, ottenere un nuovo token locale e
   controllare i claim attesi, senza condividere token o credenziali.

### Ripristinare il realm locale

I tre servizi possono condividere lo stesso Keycloak Dev Service. Prima di
ricrearlo, fermare i servizi che lo utilizzano e identificare il container
Keycloak **dedicato allo sviluppo locale**. Rimuovere o ricreare solo quel
container secondo la procedura del proprio ambiente, quindi riavviare i
servizi e verificare dai log e dal comportamento che il realm sia stato
importato dal JSON aggiornato.

**Attenzione:** la ricreazione può eliminare modifiche fatte direttamente nel
Keycloak locale. Non intervenire su container condivisi o contenenti dati da
conservare. Un semplice riavvio del container non garantisce la reimportazione.

### Uso consentito

Il realm, le password e il secret M2M sono **solo per sviluppo locale**.
Non inserirvi credenziali reali e non promuoverli in ambienti condivisi,
collaudo o produzione.
