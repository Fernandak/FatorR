# ADR 0001 — Motor de cálculo puro em Java 25

Data: 2026-12-30. Status: proposto neste PR. Referências: issues #3 e #4,
`docs/research/fr-01-regulatory-market-baseline.md`.

## Contexto

O repositório tinha apenas o bootstrap do Spring Boot 2.6.3 em Java 11,
sem código de domínio. A pesquisa regulatória mapeou a janela de 12
meses, a mudança entre 2026 e 2027 e o limiar de 28%, mas a validação
com contadores reais e a revisão contábil continuam pendentes.

## Decisão

- Atualizar para **Java 25** e **Spring Boot 4.2.0**, com o starter
  `spring-boot-starter-webmvc` no lugar do antigo `spring-boot-starter-web`.
- Implementar o motor como código puro no pacote `domain`, sem Spring,
  usando records e `BigDecimal`.
- Classificar comparando a folha total com 28% da receita total, sem
  arredondar o fator antes da classificação.
- Separar elegibilidade da aritmética: ela é declarada pelo contador,
  nunca inferida pelo código.
- Empresa nova dentro da janela, histórico incompleto, receita total
  zero e atividade mista ou desconhecida retornam
  `MANUAL_REVIEW_REQUIRED`, sem indicar anexo.
- Todo resultado carrega a janela usada e a versão da regra, para ser
  explicável e reproduzível.

## Consequências

- O motor pode ser testado sem subir a aplicação e reaproveitado pela
  futura API.
- A janela 2026/2027 segue a pesquisa atual e precisa de revisão
  contábil antes de qualquer uso real ou afirmação pública de correção.
- Nenhuma integração com PGDAS-D e nenhuma recomendação automática de
  pró-labore fazem parte desta decisão.
