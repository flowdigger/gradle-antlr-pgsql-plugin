package org.flowdigger.gradle.antlr;

import org.gradle.api.model.ObjectFactory;
import org.gradle.work.DisableCachingByDefault;

import javax.inject.Inject;
import java.util.List;

/**
 * PostgreSQL-flavored {@link XmlAstGradleTask} with parser defaults preconfigured.
 */
@DisableCachingByDefault(because = "XmlAstGradleTask performs external parser loading and file-system driven conversion not yet declared for safe caching")
public abstract class XmlAstPgsqlGradleTask extends XmlAstGradleTask {

    /**
     * Creates preconfigured PostgreSQL XML AST task.
     *
     * @param objects Gradle object factory.
     */
    @Inject
    public XmlAstPgsqlGradleTask(final ObjectFactory objects) {
        super(objects);
        LanguageTaskDefaults.of(
                "pgsql",
                "org.flowdigger.parsers.PostgreSQLParser",
                "org.flowdigger.parsers.PostgreSQLLexer",
                "root",
                List.of("**/*.sql"))
            .applyTo(this);
    }
}
