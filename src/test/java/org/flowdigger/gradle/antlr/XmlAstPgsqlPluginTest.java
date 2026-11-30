package org.flowdigger.gradle.antlr;

import org.gradle.api.Project;
import org.gradle.testfixtures.ProjectBuilder;
import org.junit.Assert;
import org.junit.Test;

public class XmlAstPgsqlPluginTest {

    @Test
    public void registersPreconfiguredTaskType() {
        final Project project = ProjectBuilder.builder().build();
        project.getPluginManager().apply("java");

        new XmlAstPgsqlPlugin().apply(project);

        final Object task = project.getTasks().getByName("pgsqlXmlAst");
        Assert.assertNotNull(task);
        Assert.assertTrue(task instanceof XmlAstPgsqlGradleTask);
    }

    @Test
    public void preconfiguresPgsqlDefaults() {
        final Project project = ProjectBuilder.builder().build();
        project.getPluginManager().apply("java");

        new XmlAstPgsqlPlugin().apply(project);

        final XmlAstPgsqlGradleTask task = (XmlAstPgsqlGradleTask) project.getTasks().getByName("pgsqlXmlAst");
        Assert.assertEquals("pgsql", task.getGrammar().get());
        Assert.assertEquals("org.flowdigger.parsers.PostgreSQLParser", task.getParserClassName().get());
        Assert.assertEquals("org.flowdigger.parsers.PostgreSQLLexer", task.getLexerClassName().get());
        Assert.assertEquals("root", task.getStartRule().get());
        Assert.assertTrue(task.getIncludes().get().contains("**/*.sql"));
        Assert.assertEquals(".xml", task.getTargetExtension().get());
        Assert.assertEquals("compact", task.getOutputFormat().get());
    }

    @Test
    public void supportsXirOutputConfiguration() {
        final Project project = ProjectBuilder.builder().build();
        project.getPluginManager().apply("java");

        new XmlAstPgsqlPlugin().apply(project);

        final XmlAstPgsqlGradleTask task = (XmlAstPgsqlGradleTask) project.getTasks().getByName("pgsqlXmlAst");
        task.getTargetExtension().set(".xir");
        task.getOutputFormat().set("beautified");

        Assert.assertEquals(".xir", task.getTargetExtension().get());
        Assert.assertEquals("beautified", task.getOutputFormat().get());
    }
}
