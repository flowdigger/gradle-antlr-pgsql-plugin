# PostgreSQL samples

These subprojects parse SQL fixtures in `src/test/resources/pgsql` using the vendored PostgreSQL grammar.

| Sample | Configuration | Command |
| --- | --- | --- |
| `use-case-01-direct` | Parser, lexer and start rule set directly | `./gradlew :use-case-01-direct:xmlast` |
| `use-case-02-catalog` | Parser configuration from `catalog.xml` | `./gradlew :use-case-02-catalog:xmlast` |
| `use-case-03-check-hook` | Grammar verification and conversion attached to `check` | `./gradlew :use-case-03-check-hook:check` |

Output is written to each subproject's `build/xmlast-samples` directory. These examples use the base `org.flowdigger.antlr` plugin; for the preconfigured PostgreSQL plugin see the [main README](../README.md).
