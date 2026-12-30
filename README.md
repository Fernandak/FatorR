# FatorR

Projeto em descoberta para apoiar a análise do Fator R de empresas do
Simples Nacional, com cálculo explicável e histórico auditável.

> **Status:** descoberta e validação. Ainda não há motor de cálculo
> implementado nem validado. Este projeto não é uma calculadora oficial,
> não substitui a revisão de um contador e não substitui o PGDAS-D.

## O problema

Para atividades elegíveis, o Fator R relaciona a folha de pagamento
qualificada e a receita bruta dos últimos 12 meses. Em torno do limiar
de 28%, o enquadramento pode mudar entre o Anexo III e o Anexo V.
Acompanhar essa janela mês a mês, com a regra vigente em cada período,
é a dor que este projeto quer validar.

## O que já existe

- Pesquisa regulatória e de mercado, com fontes oficiais e a mudança de
  janela entre 2026 e 2027:
  [`docs/research/fr-01-regulatory-market-baseline.md`](docs/research/fr-01-regulatory-market-baseline.md)
- Aplicação Spring Boot inicial, ainda sem código de domínio.

## Roadmap

1. Base do repositório: documentação, CI e dependências acompanhadas.
2. Validação com contadores e donos de empresa, e decisão go/no-go
   ([#3](https://github.com/Fernandak/FatorR/issues/3)).
3. Motor de cálculo puro e testável, com regras por vigência e testes
   de fronteira ([#4](https://github.com/Fernandak/FatorR/issues/4)),
   somente após o GO da etapa anterior.
4. API explicável: entradas, janela usada, regra vigente e resultado.
5. Piloto com usuários reais, se a validação sustentar.

## Como rodar

Requer Java 25.

```bash
./mvnw test
./mvnw spring-boot:run
```

## Contribuindo

Veja [`CONTRIBUTING.md`](CONTRIBUTING.md). Não envie dados reais de
contribuintes em issues, PRs ou testes; use apenas exemplos sintéticos.

## Aviso

Conteúdo em estudo, sem aconselhamento tributário. Regras do Simples
Nacional mudam e devem ser conferidas nas fontes oficiais e com um
profissional de contabilidade antes de qualquer decisão.

## API

`POST /api/v1/assessments` recebe o mês de apuração, a elegibilidade
declarada e os registros mensais de folha qualificada e receita bruta,
e devolve o resultado explicável: janela e regra utilizadas, totais,
fator, anexo indicado quando classificado, faixa de risco e avisos de
revisão manual. Especificação em [`docs/openapi.yaml`](docs/openapi.yaml).
