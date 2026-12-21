# Kata 6 · Persistencia con SQLite

Sustituir el origen de datos por una base de datos sin romper el diseño.

## Objetivo de la entrega

Leer entidades (`Book`) desde una base de datos **SQLite** a través de un **puerto de salida** (`BookRepository`) y producir un resumen textual del catálogo. SQLite es un **adaptador de persistencia** intercambiable. La entrega incluye un segundo adaptador basado en un fichero CSV, y el caso de uso funciona igual con cualquiera de los dos: el resto del programa trabaja con entidades, casos de uso y puertos, nunca con `Connection` ni `ResultSet`.

## Dependencias y versión de JDK

| Elemento | Versión |
|---|---|
| JDK | **Java 21** (`maven.compiler.release = 21`) |
| Build | **Apache Maven** 3.9 o superior |
| Driver SQLite | **`org.xerial:sqlite-jdbc` 3.47.1.0** (incluye el motor SQLite, no hace falta instalar nada) |
| Logging del driver | `org.slf4j:slf4j-nop` 2.0.16 (`runtime`, solo silencia el aviso de SLF4J del driver) |
| Tests | `org.junit.jupiter:junit-jupiter` 5.11.4 (`test`) |

## Cómo compilar y ejecutar

```bash
mvn clean test                              # compila y ejecuta los 7 tests
mvn exec:java                               # SQLite, libros publicados desde 1980
mvn exec:java -Dexec.args="sqlite 1950"     # SQLite con otro año
mvn exec:java -Dexec.args="csv"             # mismo caso de uso con el adaptador CSV
```

Argumentos: `Main [sqlite|csv] [sinceYear]`. Por defecto se usan `sqlite` y `1980`. Se ejecuta desde la raíz del proyecto, porque las rutas `db/library.db` y `data/books.csv` son relativas. En IntelliJ IDEA basta con ejecutar `Main`. Para cambiar los argumentos: *Run > Edit Configurations > Program arguments*.

**Códigos de salida:** `0` correcto · `1` error del repositorio (base o fichero inaccesible, tabla inexistente, datos mal formados) · `2` argumentos inválidos.

## Base de datos

La base `db/library.db` va incluida en el repositorio, junto con el script que la crea, `db/library.sql`:

```sql
CREATE TABLE IF NOT EXISTS books (
    id     INTEGER PRIMARY KEY,
    title  TEXT    NOT NULL,
    author TEXT    NOT NULL,
    year   INTEGER NOT NULL,
    pages  INTEGER NOT NULL CHECK (pages > 0)
);
```

Contiene 10 libros. `data/books.csv` tiene exactamente los mismos datos para el adaptador CSV.

Para regenerar la base a partir del script:

```bash
sqlite3 db/library.db < db/library.sql
```

También se puede hacer desde IntelliJ: *Database > + > Data Source > SQLite* sobre `db/library.db` y ejecutar `db/library.sql`.

## Estructura de la entrega y clases principales

```
kata6/
├── pom.xml
├── db/
│   ├── library.sql                    # Script de creación y carga
│   └── library.db                     # Base SQLite incluida
├── data/
│   └── books.csv                      # Mismos datos para el adaptador CSV
└── src/
    ├── main/java/software/ulpgc/katas/
    │   ├── Main.java                  # Elige el adaptador y ejecuta el caso de uso
    │   ├── application/
    │   │   ├── domain/
    │   │   │   ├── Book.java          # Entidad (record), sin dependencias de BD
    │   │   │   └── CatalogSummary.java
    │   │   ├── ports/
    │   │   │   ├── BookRepository.java           # PUERTO DE SALIDA
    │   │   │   └── BookRepositoryException.java
    │   │   └── usecases/
    │   │       └── SummarizeCatalogUseCase.java  # Depende solo del puerto
    │   └── infrastructure/
    │       ├── sqlite/SqliteBookRepository.java  # ADAPTADOR SQLite
    │       ├── csv/CsvBookRepository.java        # Adaptador alternativo (fichero)
    │       └── console/ConsoleSummaryPrinter.java
    └── test/java/software/ulpgc/katas/
        ├── application/SummarizeCatalogUseCaseTest.java
        └── infrastructure/
            ├── SqliteBookRepositoryTest.java
            └── AdapterEquivalenceTest.java
```

| Clase | Papel | Responsabilidad |
|---|---|---|
| `Book` | Modelo de dominio | `record` con `id`, `title`, `author`, `year` y `pages`. No sabe nada de SQL. |
| `BookRepository` | **Puerto de salida** | `findAll()` y `findPublishedSince(int year)`. Es lo único que conoce el caso de uso. |
| `BookRepositoryException` | Error del puerto | Los adaptadores traducen `SQLException` e `IOException` a esta excepción, con un mensaje claro. |
| `SummarizeCatalogUseCase` | Caso de uso | Recibe un `BookRepository` y devuelve un `CatalogSummary` (total, libros seleccionados, media de páginas). |
| `SqliteBookRepository` | **Adaptador SQLite** | Abre la conexión, ejecuta la consulta con `PreparedStatement`, mapea cada fila del `ResultSet` a un `Book` y cierra los recursos. |
| `CsvBookRepository` | Adaptador alternativo | Lee `data/books.csv` en UTF-8 y aplica el mismo filtro y el mismo orden. |
| `ConsoleSummaryPrinter` | Salida | Imprime el resumen por consola. |
| `Main` | Composición | Único punto que decide qué adaptador usar (`switch` sobre el argumento). |

### Decisiones de diseño

- **De fila a objeto:** el mapeo está en `SqliteBookRepository.bookFrom(ResultSet)`: lee cada columna por su nombre y construye un `Book` con `Book.of(...)`. El `ResultSet` nunca sale del adaptador; el resto del programa solo recibe `List<Book>` inmutables.
- **Consulta parametrizada:** `WHERE year >= ?` con `statement.setInt(1, year)`. Nunca se concatenan valores en el SQL.
- **Cierre de recursos:** `Connection`, `PreparedStatement` y `ResultSet` se abren en `try-with-resources`, así que se cierran aunque falle la consulta.
- **`SQLException` gestionada explícitamente:** se captura en el adaptador y se relanza como `BookRepositoryException` con la ruta de la base y la causa. Nunca se devuelve una lista vacía en silencio.
- **La base se abre en solo lectura** (`SQLiteConfig.setReadOnly(true)`). Si el fichero no existe, el driver falla con `SQLITE_CANTOPEN` en lugar de crear una base vacía sin avisar.
- **Cambiar de almacenamiento:** basta con escribir otra clase que implemente `BookRepository` (por ejemplo, `PostgresBookRepository`) y añadir un `case` en `Main.repositoryFor`. Ni el dominio ni el caso de uso cambian. El adaptador CSV lo demuestra.

## Repeticiones de la kata

La kata se repitió tres veces con el mismo objetivo y la misma estructura: conexión, consulta, mapeo del `ResultSet`, puerto de salida y uso desde `main`. Cada repetición está en un commit con su etiqueta:

| Etiqueta | Commit | Variación pequeña |
|---|---|---|
| `repeticion-1` | `feat: repetition 1 - read books from SQLite through a repository port with a CSV adapter` | Solución completa con 8 libros, filtro por defecto desde 1950 y orden ascendente por año. |
| `repeticion-2` | `feat: repetition 2 - same SQLite adapter and port, catalog data extended to 10 books` | Cambian los datos de la tabla: se añaden dos libros (*Neuromancer*, *The Road*). |
| `repeticion-3` | `feat: repetition 3 - same SQLite adapter and port, query sorted newest first with 1980 as default filter` | Cambian la consulta y el filtro: `ORDER BY year DESC` y año por defecto 1980, aplicados igual en los dos adaptadores. |

```bash
git log --oneline --decorate     # ver las repeticiones y sus etiquetas
git checkout repeticion-1        # volver a una repetición concreta (git checkout master para volver)
```

## Evidencias de verificación

### Tests automatizados

```text
$ mvn clean test
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in ...SummarizeCatalogUseCaseTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in ...AdapterEquivalenceTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in ...SqliteBookRepositoryTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

| Test | Qué comprueba |
|---|---|
| `maps_every_column_of_a_row_into_a_book` | Una fila se convierte en el `Book` esperado, con los acentos en UTF-8 incluidos. |
| `filters_by_year_with_a_parameterized_query` | La consulta parametrizada solo devuelve libros del año pedido o posteriores. |
| `reports_a_missing_database_instead_of_returning_an_empty_list` | Si falta la base, se lanza `BookRepositoryException` y **no** se crea un fichero vacío. |
| `both_adapters_return_the_same_books` / `..._apply_the_same_filter` | SQLite y CSV devuelven exactamente los mismos libros para varios años. |
| `summarizes_the_books_published_since_a_year` / `an_empty_selection_has_zero_average` | El caso de uso, probado con un repositorio en memoria (sin base de datos). |

### Consulta contra la base incluida

```text
$ mvn exec:java
Source: sqlite
Books published since 1980: 4 of 10
  [10] 2006  The Road - Cormac McCarthy (287 pages)
  [8] 2001  La sombra del viento - Carlos Ruiz Zafón (565 pages)
  [9] 1984  Neuromancer - William Gibson (271 pages)
  [7] 1980  The Name of the Rose - Umberto Eco (512 pages)
Average pages: 408.8
```

### Comparación SQLite y CSV

```text
$ mvn exec:java -Dexec.args="csv"
Source: csv
Books published since 1980: 4 of 10
  [10] 2006  The Road - Cormac McCarthy (287 pages)
  [8] 2001  La sombra del viento - Carlos Ruiz Zafón (565 pages)
  [9] 1984  Neuromancer - William Gibson (271 pages)
  [7] 1980  The Name of the Rose - Umberto Eco (512 pages)
Average pages: 408.8
```

Salvo la línea `Source`, la salida es idéntica a la de SQLite.

### Base de datos renombrada (fallo controlado)

```text
$ mv db/library.db db/library.db.bak
$ mvn exec:java
[REPOSITORY ERROR] Cannot read books from SQLite database db/library.db: [SQLITE_CANTOPEN] Unable to open the database file (unable to open database file)
$ mv db/library.db.bak db/library.db
```

El programa termina con código 1 y no se crea ninguna base vacía. Con el CSV renombrado ocurre lo mismo:

```text
[REPOSITORY ERROR] Cannot read books from CSV file data/books.csv: file not found
```

### Argumento inválido

```text
$ mvn exec:java -Dexec.args="xml"
[USAGE] Unknown source 'xml'
Usage: Main [sqlite|csv] [sinceYear]
```

### Reproducible desde cero

El repositorio incluye todo lo necesario: `pom.xml`, `src`, `db/library.db`, `db/library.sql` y `data/books.csv`. Un `git clone` seguido de `mvn clean test` y `mvn exec:java` funciona sin pasos adicionales.

## Vídeo Explicativo

[Ver vídeo explicativo de la Kata 6](https://drive.google.com/file/d/1wE6ElhJ_8qGsYkMUgj7QjjfGDJnOW7be/view?usp=sharing)
