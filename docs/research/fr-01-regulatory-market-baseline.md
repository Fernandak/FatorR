# FatorR — regulatory and market discovery

Date: 2026-12-07. DEC-013. Refs #3 (FR-01–04). Inputs to #4 only; no authorization to implement the calculation engine before go/no-go. Public research only, no confidential product plans, customer records or credentials.

## Evidence of current state

Baseline commit: `bc729f1029365988d072fc9f3b371bccf08caff2`. The public README states a calculator objective; the Java application is a Spring Boot bootstrap. No validated domain calculation was identified in the listed source tree. Existing PR #2 remains outside this proposal and requires separate review.

## Regulatory baseline (Brazil)

Fator R applies only to eligible service revenues of ME/EPP under Simples Nacional (not all companies or all activities). The factor is a ratio of qualifying payroll and gross revenue; for eligible activities, a ratio at or above 28% points to Annex III and below that threshold to Annex V. Payroll and revenue eligibility, recognition dates, startup scenarios and tax classification require professional review.

The official CGSN FAQ, question 5.11, pages 58–59 (partial update dated 2026-10-09), distinguishes the window for 2026 from 2027. The consolidated resolution marks changes effective 2027-01-01 under CGSN 190/2026 and specific startup changes under CGSN 196/2026. Examples below are limited to established companies with complete historical records:

| Assessment month | Historical months to sum |
|---|---|
| December 2026 | December 2025 through November 2026 |
| January 2027 | December 2025 through November 2026 |
| February 2027 | January 2026 through December 2026 |

Use the rule in force for the assessment period, not the execution date. Payroll is based on eligible paid remuneration and relevant collected contributions; gross revenue includes domestic and foreign revenue. Do not treat profit distributions or all operating expenses as payroll. Do not infer eligibility solely from a user-selected annex. First/second months of operation, incomplete history, zero denominators, amendments, and mixed activities need explicit rule mapping before an implementation can claim coverage. The FAQ itself warns that reform-related updates are ongoing.

### Primary sources — consulted 2026-12-07

- [LC 123/2006, art. 18](https://legis.senado.gov.br/norma/572878/publicacao/34621013)
- [Consolidated Resolução CGSN 140/2018, arts. 25–26, including effective-date annotations](https://normas.receita.fazenda.gov.br/sijut2consulta/link.action?idAto=92278)
- [Official FAQ, question 5.11, pp. 58–59](https://www8.receita.fazenda.gov.br/simplesnacional/arquivos/manual/PerguntaoSN.pdf#page=58)
- [Receita Federal: PGDAS-D changes, November 2026](https://www.gov.br/receitafederal/pt-br/assuntos/noticias/2026/novembro/pgdas-d-e-atualizado-para-atender-a-reforma-tributaria-a-partir-de-novembro-de-2026/)

## Public market observations — not demand validation

| Public alternative | Observed positioning |
|---|---|
| [SOS Contadores](https://www.soscontadores.com/ferramentas/fator-r) | Free Fator R calculator |
| [MBK Contabilidade](https://mbkcontabilidade.com/ferramentas/fator-r) | Free estimate / Annex III vs V comparison |
| [Perez Contabilidade](https://www.perezcontabilidade.com.br/calculadora-fator-r/) | Free calculator marketed as updated in 2026 |
| [Connectweek](https://www.connectweek.com.br/ferramenta/calculadora-simples-nacional) | Free browser-side calculator, no registration |

These pages show availability of free alternatives, not independently verified calculation accuracy, adoption, revenue, or willingness to pay. A standalone calculator is unlikely to differentiate on functionality alone.

## Hypotheses to validate (proposed, not established facts)

- Primary users: small accounting practices serving multiple eligible service-sector ME/EPP; secondary users: business owners working with their accountants.
- Problem: tracking monthly payroll/revenue windows, identifying upcoming threshold crossings and explaining results under changing rules.
- Potential differentiation: auditable calculation history, rule-effective dates and explainable scenarios, without replacing accountant review or official PGDAS-D.
- Model hypothesis: free educational calculator and paid recurring portfolio monitoring for accounting offices; pricing and demand are untested.
- Validation: interview at least five independent accounting professionals and three eligible business owners; use synthetic examples only. Ask about current workflow, error frequency, time spent, alternatives and actual willingness to pilot/pay. Do not claim market size or savings without measured evidence.

## Proposed decision gates

Current recommendation: **GO for discovery only; NO-GO for production implementation or commercial launch until review.** This is not an owner's final decision.

- Professional tax review of 2026 and 2027 rules, including startup and zero-value cases.
- Evidence of recurring pain and at least two willing pilot users (proposed threshold, owner may revise).
- Clear privacy/data-minimization scope, no real taxpayer data in public artifacts.
- Compare differentiated value against free alternatives and estimate operating/support effort.
- Owner records explicit product go/no-go before #4 implementation.

## Candidate acceptance tests for future reviewed engine (not executed)

- Exact threshold: 27.99%, 28%, 28.01%; avoid rounding prior to classification; use decimal arithmetic and explicit display rounding.
- Assessment month boundaries in the table above; month completeness; duplicate or missing entries; invalid negative values.
- Separate eligibility from arithmetic; no result claiming Annex III/V for unsupported activity or unresolved zero-denominator/startup rules.
- Deterministic synthetic fixtures, versioned rule selection and reproducible explanation of inputs and output.
- No automated tax filing or official calculation claim.

## Limitations

Desk research only. No interviews, specialist sign-off, live tax filing, application build, or demand validation performed. No sensitive product economics or private plans included. The regulatory sources are time-sensitive and must be rechecked before release. This document is not tax advice.
