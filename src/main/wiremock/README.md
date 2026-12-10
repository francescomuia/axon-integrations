# WireMock upstream mocks (dev/test)

Mapping WireMock per simulare API upstream usate da `axon-integrations`. Riferimenti:

- GitLab: [`docs/wiremock-gitlab.md`](../../../docs/wiremock-gitlab.md)
- Jira Cloud: [`docs/wiremock-jira.md`](../../../docs/wiremock-jira.md)

## Struttura

- `mappings/gitlab-*.json` — stub GitLab (`/api/v4/...`)
- `mappings/jira-*.json` — stub Jira Cloud (`/rest/api/3/...`)
- `__files/gitlab/` — body JSON GitLab
- `__files/jira/` — body JSON Jira

## GitLab (lettura progetti/tag)

- `GET /api/v4/projects` (lista, search `axon-catalog`)
- `GET /api/v4/projects/{id}` (`42`, `43`, `axon%2Faxon-catalog`)
- `GET /api/v4/projects/{id}/repository/tags` (paginazione 42, vuoto 43, 404 per 999)
- Auth simulata: `Authorization: Bearer <token-fittizio>`

## Jira Cloud (validazione JQL, ricerca issue)

- `POST /rest/api/3/jql/parse` (valido, invalido, 400 malformed, 401 auth mancante)
- `GET|POST /rest/api/3/search/jql` (risultati, vuoto `project = EMPTY`, paginazione `project = PAGED` con `nextPageToken`)
- Auth simulata: `Authorization: Bearer <fittizio>` oppure `Basic <fittizio>` (formato reale token tecnico non ancora fissato; usare solo valori fittizi).

## Avvio locale (esempio)

```bash
# dalla root del repository
docker run --rm -p 8089:8080 \
  -v "$PWD/axon-integrations/src/main/wiremock:/home/wiremock" \
  wiremock/wiremock:3x
```

Verificare la versione/tag WireMock prima dell'uso; non pinnata nel repository. In alternativa WireMock standalone Java o dipendenza test del modulo.

## Note

- Fixture fittizie, nessuna credenziale/URL/tenant reale.
- I mapping simulano contratti upstream, non endpoint Axon `/integrations/v1/*`.
- Casi difensivi 403/404/429/5xx/timeout possono essere aggiunti come mapping dedicati nei test.
- Non loggare header `Authorization`; proteggere/disabilitare il request journal WireMock nei test.
