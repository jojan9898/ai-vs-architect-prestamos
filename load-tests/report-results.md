# Resultados — Vibecoder+skills vs Architect

Este dominio **no tiene concurrencia**: la comparación es **estructural**, no de carga.
Ambas apps reciben los mismos 5 casos lógicos y toman la decisión correcta. La
diferencia está en cómo modelan el problema, no en si funcionan.

## Cómo reproducir

```bash
docker compose up -d --build
./load-tests/smoke-test.sh
```

## Decisiones (idénticas en ambos)

| Caso | Esperado | Vibecoder | Architect |
|---|---|---|---|
| age 30, income 5000, amount 20000, score 720 | APPROVED | ✅ | ✅ |
| age 17 | REJECTED (edad) | ✅ | ✅ |
| income 800 | REJECTED (ingreso) | ✅ | ✅ |
| amount 50000 con income 2000 | REJECTED (ratio) | ✅ | ✅ |
| score 550 | REJECTED (score) | ✅ | ✅ |

## La diferencia está en la respuesta

Vibecoder — razones como strings planos:

```json
{"decision":"REJECTED","rejectionReasons":["Credit score must be at least 600"]}
```

Architect — razones como objetos con código (Value Object + enum `RejectionCode`):

```json
{"decision":"REJECTED","rejectionReasons":[{"code":"MINIMUM_CREDIT_SCORE","message":"Credit score must be at least 600"}]}
```

El código de rechazo es consumible por un cliente (i18n, lógica condicional); el
string plano solo sirve para mostrar. Es la diferencia entre un modelo rico y uno
que se queda a mitad de camino.

## Tests

| | Vibecoder+skills | Architect |
|---|---|---|
| Tests | 28 ✅ | 25 ✅ |
| Dominio puro | sí | sí |
| Value objects test | sí | sí |
| Use case (Mockito) | sí | sí |
| Controller (@WebMvcTest) | sí | sí |
| Policy test dedicado | no (no hay policies) | sí |
