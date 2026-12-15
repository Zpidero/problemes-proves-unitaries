# Problemes de proves unitàries — Problemes 1 i 3

Enginyeria del Software · Tema IV (2a part) — Proves unitàries · Curs 2026/2027

Java 17+ · JUnit 5 · Maven

```bash
mvn test
```

## Problema 1 — Classe `Dictionary`

- Codi: [`src/main/java/dictionary`](src/main/java/dictionary)
- Proves: [`DictionaryImplTest`](src/test/java/dictionary/DictionaryImplTest.java)

Casos provats:

| Cas | Resultat esperat |
|---|---|
| Diccionari buit | `getDefinitions` llança `NotDefinedException` |
| Paraula amb una definició | Llista amb aquesta definició |
| Paraula amb diverses definicions | Totes, en l'ordre en què s'han afegit |
| Mateixa definició dos cops | Es guarda dues vegades (l'especificació diu "afegeix") |
| Diverses paraules | Les definicions no es barregen |
| Paraula no definida amb d'altres definides | `NotDefinedException` (el missatge inclou la paraula) |
| Majúscules/minúscules | "casa" i "Casa" són paraules diferents |
| Modificar la llista retornada | No es pot (`UnsupportedOperationException`) i el diccionari no canvia |
| Llista obtinguda abans d'afegir una definició | No canvia (és una còpia) |
| Paraula o definició `null` / buida | `IllegalArgumentException` |

### Quina altra excepció convindria definir?

Una excepció per als **arguments invàlids**: una paraula o una definició `null` o
buida no haurien d'entrar al diccionari. Aquí es fa servir `IllegalArgumentException`
(no comprovada, perquè és un error de programació de qui crida, no una situació
que s'hagi de gestionar), però també es podria definir una pròpia, per exemple
`InvalidWordException`.

Una altra opció seria `AlreadyDefinedException`, si es volgués prohibir afegir
dues vegades la mateixa definició a una paraula.

## Problema 3 — Classe `Receipt` bàsica

- Codi: [`src/main/java/receipt`](src/main/java/receipt)
- Proves: [`ReceiptTest`](src/test/java/receipt/ReceiptTest.java)

Casos provats:

| Cas | Resultat esperat |
|---|---|
| Rebut nou | Total 0 |
| Rebut buit amb impostos | Total 0, i queda tancat |
| Una línia, una o diverses unitats | preu × unitats |
| Diverses línies | Suma de totes |
| Producte gratuït | No canvia el total |
| Preus decimals (0.10 × 3) | 0.30 exacte (per això `BigDecimal`) |
| `getTotal` en qualsevol moment | Sempre el total actual, abans i després dels impostos |
| Impostos (21%, 10%, 0%, 4.5%) | total × (1 + percentatge/100), sobre tot el rebut |
| `addLine` amb el rebut tancat | `IsClosedException` |
| `addTaxes` dues vegades | `IsClosedException` |
| Operacions fallides sobre un rebut tancat | El total no canvia |
| Preu `null`/negatiu, unitats ≤ 0, percentatge `null`/negatiu | `IllegalArgumentException`, i el rebut segueix obert |

Els imports es comparen amb `compareTo` i no amb `equals`, perquè
`BigDecimal.equals` té en compte l'escala (`2.0` ≠ `2.00`).
