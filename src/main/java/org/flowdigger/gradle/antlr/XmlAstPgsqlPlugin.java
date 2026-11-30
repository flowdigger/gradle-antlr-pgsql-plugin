package org.flowdigger.gradle.antlr;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

/**
 * Registers a PostgreSQL-specific XML AST task type preconfigured from {@link XmlAstPgsqlGradleTask}.
 */
public final class XmlAstPgsqlPlugin implements Plugin<Project> {

    /**
     * Creates PostgreSQL XML AST plugin.
     */
    public XmlAstPgsqlPlugin() {
    }

    @Override
    public void apply(final Project project) {
        LanguagePluginSupport.registerXmlAstTask(
                project,
                "pgsqlXmlAst",
                XmlAstPgsqlGradleTask.class,
                "Convert PostgreSQL file trees to XML AST output.");
        LanguagePluginSupport.wireJavaRuntimeClasspath(project, XmlAstPgsqlGradleTask.class);
    }
}
