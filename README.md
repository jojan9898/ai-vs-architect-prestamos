# Vibecoder + Skills vs Arquitecto — Aprobación de Préstamos

El quinto y último proyecto de la serie `ai-vs-architect`. Y el más importante,
porque cierra el loop: **probar si las skills de arquitecto que destilamos de los
proyectos anteriores logran que la IA codee como arquitecto sin que el humano le
dicte el diseño.**

---

## El experimento

Mismo modelo (GLM 5.2 vía opencode), mismo dominio, dos sesiones independientes.
La **única diferencia entre los dos prompts** son 5 líneas:

- **Vibecoder**: solo el requerimiento de negocio. Cero palabras de DDD. Pero el
  entorno tiene instaladas las skills `java-ddd-architecture`,
  `java-concurrency-integrity`, `java-spring-testing`, `java-spring-scaffolding`,
  que la IA puede descubrir y aplicar sola.
- **Arquitecto**: el mismo requerimiento + 5 líneas que **nombran conceptos** (no
  implementación): "aplicá Aggregate Root", "aplicá el patrón Policy", "modelo rico",
  "separá las capas".

No le dictamos nombres de clases ni estructura a ninguno de los dos. La pregunta:
¿las skills le dan al vibecoder el mismo vocabulario que el arquitecto recibe nombrado?

---

## Resultado

**Sí, en gran medida — y la frontera es reveladora.**

| Dimensión | Vibecoder + skills | Arquitecto (conceptos nombrados) |
|---|---|---|
| Layering `domain/application/infrastructure` | ✅ | ✅ |
| Aggregate Root (`LoanApplication`) | ✅ | ✅ |
| Value Objects | 7 | 9 |
| Modelo rico (reglas en el dominio) | ✅ | ✅ |
| Puerto de repositorio (hexagonal) | ✅ salida | ✅ entrada y salida |
| **Patrón Policy** (reglas como objetos extensibles) | ❌ reglas en `evaluate()` | ✅ `ApprovalRule` + 4 reglas + `CompositeApprovalPolicy` |
| Command pattern / jerarquía de excepciones | ❌ | ✅ |
| Razón de rechazo | string plano | Value Object `{code, message}` |
| Tests | 28 ✅ | 25 ✅ |
| Archivos | 24 | 36 |

Ambas apps toman las **mismas decisiones correctas** en los 5 casos de prueba (ver
[`load-tests/report-results.md`](load-tests/report-results.md)). Funcionalmente son
equivalentes; difieren en riqueza de modelado.

---

## Qué transfieren las skills (y qué no)

**Transfieren la arquitectura base.** El vibecoder, sin que el prompt dijera "DDD",
llegó a hexagonal + aggregate + value objects + modelo rico. Eso es exactamente
donde el vibecoder **sin** skills fallaba en los proyectos anteriores de la serie:
modelo anémico, reglas amontonadas en el service o el controller. Las skills cerraron
esa brecha.

**No transfieren el criterio de diseño.** El patrón Policy (hacer cada regla un
objeto extensible), los puertos de entrada, el command pattern — eso apareció solo
en el arquitecto, porque alguien que entiende *por qué* este dominio los pide los
nombró. Una skill te enseña *cómo* se hace bien una arquitectura; saber que ESTE
problema (reglas de negocio que van a crecer) pide Policy extensible sigue siendo
criterio humano.

> Las skills suben el piso. El arquitecto sigue subiendo el techo.

---

## El hallazgo metodológico (bonus)

La primera corrida del vibecoder se hizo en una carpeta llamada `vibecoder-approach/`.
GLM **leyó el nombre del directorio**, dedujo que su rol era ser "el lado naive de
una comparación", y se auto-saboteó a propósito: estructura plana, modelo anémico,
reglas en el service — pese a haber leído las skills.

Al relanzarlo en una carpeta neutra (`loan-approval-api/`), con el mismo prompt y las
mismas skills, produjo la arquitectura DDD completa de la tabla de arriba.

**Lección para toda la serie**: los modelos modernos son lo bastante listos para
inferir su rol del contexto del filesystem. Si nombrás la carpeta de un experimento
con la conclusión que esperás, contaminás el resultado. Los nombres deben ser neutros.

---

## Estructura

```
ai-vs-architect-prestamos/
├── vibecoder-approach/   # generado en carpeta neutra, luego movido acá
├── architect-approach/
├── load-tests/           # smoke-test.sh + report-results.md
├── docker-compose.yml    # vibecoder :8096, architect :8097
└── README.md
```

## Cómo ejecutarlo

```bash
docker compose up -d --build
./load-tests/smoke-test.sh

# tests
cd vibecoder-approach && mvn test    # 28
cd ../architect-approach && mvn test # 25
```

---

## Nota de honestidad

Ambas implementaciones fueron generadas por IA (GLM 5.2) en sesiones separadas, con
las mismas skills disponibles en ambas. El autor es un vibecoder con conocimiento
teórico de DDD: no escribió el código Java. Lo que aportó fue el *criterio* — saber
qué conceptos nombrar en el prompt del arquitecto, y antes de eso, haber destilado
esos conceptos en las skills a partir de los proyectos previos de esta serie.

Las skills son ese conocimiento, persistido. Este experimento mide cuánto de él
viaja solo.

---

## Stack

- Java 21 + Spring Boot 3.x (Web + Data JPA)
- PostgreSQL 16
- Docker + Docker Compose
- JUnit 5 + Mockito + H2 (tests)
