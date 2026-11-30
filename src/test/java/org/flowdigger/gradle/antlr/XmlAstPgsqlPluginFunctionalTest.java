package org.flowdigger.gradle.antlr;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class XmlAstPgsqlPluginFunctionalTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void registersPgsqlXmlAstTask() throws Exception {
        final File projectDir = temporaryFolder.newFolder("functional-registers-pgsql-xmlast");
        writeSettings(projectDir);
        writeBuildFile(projectDir, """
                plugins {
                    id 'java'
                    id 'org.flowdigger.antlr.pgsql'
                }
                """);

        final BuildResult result = run(projectDir, "tasks", "--all");

        Assert.assertTrue("Expected pgsqlXmlAst task to be listed", result.getOutput().contains("pgsqlXmlAst"));
    }

    @Test
    public void preconfiguredDefaultsAreApplied() throws Exception {
        final File projectDir = temporaryFolder.newFolder("functional-pgsql-defaults");
        writeSettings(projectDir);
        writeBuildFile(projectDir, """
                plugins {
                    id 'java'
                    id 'org.flowdigger.antlr.pgsql'
                }

                tasks.register('printPgsqlDefaults') {
                    doLast {
                        def t = tasks.named('pgsqlXmlAst').get()
                        println "grammar=${t.grammar.get()}"
                        println "parserClassName=${t.parserClassName.get()}"
                        println "lexerClassName=${t.lexerClassName.get()}"
                        println "startRule=${t.startRule.get()}"
                        println "targetExtension=${t.targetExtension.get()}"
                        println "outputFormat=${t.outputFormat.get()}"
                    }
                }
                """);

        final BuildResult result = run(projectDir, "printPgsqlDefaults");
        final String output = result.getOutput();

        Assert.assertTrue(output.contains("grammar=pgsql"));
        Assert.assertTrue(output.contains("parserClassName=org.flowdigger.parsers.PostgreSQLParser"));
        Assert.assertTrue(output.contains("lexerClassName=org.flowdigger.parsers.PostgreSQLLexer"));
        Assert.assertTrue(output.contains("startRule=root"));
        Assert.assertTrue(output.contains("targetExtension=.xml"));
        Assert.assertTrue(output.contains("outputFormat=compact"));
    }

    @Test
    public void supportsXirOutputConfiguration() throws Exception {
        final File projectDir = temporaryFolder.newFolder("functional-pgsql-xir-overrides");
        writeSettings(projectDir);
        writeBuildFile(projectDir, """
                plugins {
                    id 'java'
                    id 'org.flowdigger.antlr.pgsql'
                }

                tasks.named('pgsqlXmlAst', org.flowdigger.gradle.antlr.XmlAstPgsqlGradleTask) {
                    targetExtension.set('.xir')
                    outputFormat.set('beautified')
                }

                tasks.register('printPgsqlXirDefaults') {
                    doLast {
                        def t = tasks.named('pgsqlXmlAst').get()
                        println "targetExtension=${t.targetExtension.get()}"
                        println "outputFormat=${t.outputFormat.get()}"
                    }
                }
                """);

        final BuildResult result = run(projectDir, "printPgsqlXirDefaults");
        final String output = result.getOutput();

        Assert.assertTrue(output.contains("targetExtension=.xir"));
        Assert.assertTrue(output.contains("outputFormat=beautified"));
    }

    @Test
    public void convertsSqlToXmlAndXir() throws Exception {
        final File projectDir = temporaryFolder.newFolder("functional-pgsql-conversion");
        writeSettings(projectDir);
        writeBuildFile(projectDir, """
                plugins {
                    id 'java'
                    id 'org.flowdigger.antlr.pgsql'
                }

                tasks.named('pgsqlXmlAst') {
                    sourceDirectory.set(layout.projectDirectory.dir('sql'))
                    destinationDirectory.set(layout.buildDirectory.dir('xml'))
                }
                tasks.register('pgsqlXir', org.flowdigger.gradle.antlr.XmlAstPgsqlGradleTask) {
                    sourceDirectory.set(layout.projectDirectory.dir('sql'))
                    destinationDirectory.set(layout.buildDirectory.dir('xir'))
                    targetExtension.set('.xir')
                    outputFormat.set('beautified')
                }
                """);
        final var sqlDir = Files.createDirectories(projectDir.toPath().resolve("sql"));
        Files.writeString(sqlDir.resolve("query.sql"), "SELECT 1;", StandardCharsets.UTF_8);

        run(projectDir, "pgsqlXmlAst", "pgsqlXir");

        final String xml = Files.readString(projectDir.toPath().resolve("build/xml/query.xml"));
        final String xir = Files.readString(projectDir.toPath().resolve("build/xir/query.xir"));
        Assert.assertTrue(xml.contains("root"));
        Assert.assertTrue(xir.contains("root"));
    }

    @Test
    public void failsOnInvalidSql() throws Exception {
        final File projectDir = temporaryFolder.newFolder("functional-pgsql-invalid");
        writeSettings(projectDir);
        writeBuildFile(projectDir, """
                plugins {
                    id 'org.flowdigger.antlr.pgsql'
                }
                tasks.named('pgsqlXmlAst') {
                    sourceDirectory.set(layout.projectDirectory.dir('sql'))
                    destinationDirectory.set(layout.buildDirectory.dir('xml'))
                }
                """);
        final var sqlDir = Files.createDirectories(projectDir.toPath().resolve("sql"));
        Files.writeString(sqlDir.resolve("invalid.sql"), "SELECT 1 SELECT 2;", StandardCharsets.UTF_8);
        final BuildResult result = GradleRunner.create()
                .withProjectDir(projectDir)
                .withArguments("pgsqlXmlAst")
                .withPluginClasspath()
                .buildAndFail();
        Assert.assertTrue(result.getOutput().contains("invalid.sql"));
    }

    private static BuildResult run(final File projectDir, final String... args) {
        return GradleRunner.create()
                .withProjectDir(projectDir)
                .withArguments(args)
                .withPluginClasspath()
                .build();
    }

    private static void writeSettings(final File projectDir) throws Exception {
        Files.writeString(
                projectDir.toPath().resolve("settings.gradle"),
                "rootProject.name = 'pgsql-plugin-functional-test'\n",
                StandardCharsets.UTF_8);
    }

    private static void writeBuildFile(final File projectDir, final String content) throws Exception {
        Files.writeString(
                projectDir.toPath().resolve("build.gradle"),
                content,
                StandardCharsets.UTF_8);
    }
}
