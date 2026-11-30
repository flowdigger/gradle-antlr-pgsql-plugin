# Gradle ANTLR PostgreSQL Plugin

[![CI](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/ci.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/ci.yml)
[![Tests](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/test-on-push.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/test-on-push.yml)
[![Coverage](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/coverage.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/coverage.yml)
[![Checkstyle](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/checkstyle.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/checkstyle.yml)
[![CodeQL](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/codeql.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/codeql.yml)
[![Dependency Check](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/dependency-check.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/dependency-check.yml)
[![SpotBugs](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/spotbugs-security.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/spotbugs-security.yml)
[![Release](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/release.yml/badge.svg)](https://github.com/flowdigger/gradle-antlr-pgsql-plugin/actions/workflows/release.yml)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/java-21%2B-green.svg)](https://adoptium.net/)
[![Gradle](https://img.shields.io/badge/gradle-9.5%2B-blue.svg)](https://gradle.org/)

Gradle plugin providing a preconfigured PostgreSQL parser and XML AST/XIR conversion task, built on `org.flowdigger.antlr`.

## Grammar and limitations

The lexer and parser are vendored from [tshprecher/antlr_psql](https://github.com/tshprecher/antlr_psql/tree/68357baec0eae7c18bd4c5b8162c61e911267ca5/antlr4), commit `68357baec0eae7c18bd4c5b8162c61e911267ca5`. Their MIT license and copyright notice are retained in each grammar file. Local changes allow an optional final semicolon on a single statement, line comments at end of file and the missing `UNLOGGED` token.

Upstream describes this PostgreSQL 10 grammar as **work in progress**. Many rules are placeholders, including `CREATE TABLE`; it does not support all PostgreSQL syntax or newer versions. Validate inputs against your SQL corpus before relying on it.

## Usage

After publishing version `1.0.0` to a configured plugin repository:

```groovy
plugins {
    id 'java'
    id 'org.flowdigger.antlr.pgsql' version '1.0.0'
}

tasks.named('pgsqlXmlAst', org.flowdigger.gradle.antlr.XmlAstPgsqlGradleTask) {
    sourceDirectory.set(layout.projectDirectory.dir('src/main/sql'))
    destinationDirectory.set(layout.buildDirectory.dir('xmlast-pgsql'))
}
```

Run `./gradlew pgsqlXmlAst`. The plugin provides `XmlAstPgsqlGradleTask` and registers `pgsqlXmlAst` with these conventions:

| Property | Default |
| --- | --- |
| `grammar` | `pgsql` |
| `parserClassName` | `org.flowdigger.parsers.PostgreSQLParser` |
| `lexerClassName` | `org.flowdigger.parsers.PostgreSQLLexer` |
| `startRule` | `root` |
| `includes` | `['**/*.sql']` |
| `sourceDirectory` | `src/main/sql` |
| `destinationDirectory` | `target/xmlast` |
| `targetExtension` | `.xml` |
| `outputFormat` | `compact` |

When the Java plugin is present, tasks of this type depend on `classes` and use the project's runtime classpath. Parser and lexer classes are included in the plugin.

For XIR output, configure:

```groovy
tasks.named('pgsqlXmlAst', org.flowdigger.gradle.antlr.XmlAstPgsqlGradleTask) {
    targetExtension.set('.xir')
    outputFormat.set('beautified')
}
```

`outputFormat` supports `compact` and `beautified`. See [samples](samples/README.md) for direct, catalog and `check` lifecycle configurations.

## Development

Java 21 is required. The build uses the sibling [flowdigger-gradle](https://github.com/flowdigger/flowdigger-gradle) composite build for shared conventions.

```bash
./gradlew clean check spotbugsMain
./gradlew publishToMavenLocal
```

`check` runs tests, coverage verification and sample conversion. Grammar generation tasks are `generateLexerSources`, `generateParserSources` and `compileAntlrSources`.

## Release

The release workflow publishes to Maven Central on `v*` tags or manual dispatch. Configure `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY` and `SIGNING_PASSWORD` as repository secrets.
