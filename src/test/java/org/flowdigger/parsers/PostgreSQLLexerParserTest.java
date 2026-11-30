package org.flowdigger.parsers;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.junit.Assert;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class PostgreSQLLexerParserTest {
    @Test
    public void parsesAllSqlFixtures() throws Exception {
        try (Stream<Path> paths = Files.walk(Path.of("src/test/resources/pgsql"))) {
            final var files = paths.filter(path -> path.toString().endsWith(".sql")).toList();
            Assert.assertFalse("No SQL fixtures found", files.isEmpty());
            for (Path file : files) {
                final List<String> errors = syntaxErrors(Files.readString(file));
                Assert.assertTrue(file + ": " + errors, errors.isEmpty());
            }
        }
    }

    @Test
    public void acceptsSingleAndMultipleStatementsWithOptionalFinalSemicolon() {
        Assert.assertTrue(syntaxErrors("SELECT 1").isEmpty());
        Assert.assertTrue(syntaxErrors("SELECT 1;").isEmpty());
        Assert.assertTrue(syntaxErrors("SELECT 1; SELECT 2").isEmpty());
        Assert.assertTrue(syntaxErrors("SELECT 1; SELECT 2;").isEmpty());
        Assert.assertTrue(syntaxErrors("SELECT 1; -- comment without newline").isEmpty());
        Assert.assertTrue(syntaxErrors("SELECT 1 INTO UNLOGGED TABLE result;").isEmpty());
    }

    @Test
    public void reportsLexerAndParserErrors() {
        Assert.assertFalse(syntaxErrors("SELECT @@@ FROM;").isEmpty());
        Assert.assertFalse(syntaxErrors("SELECT 1 SELECT 2;").isEmpty());
    }

    private static List<String> syntaxErrors(final String sql) {
        final List<String> errors = new ArrayList<>();
        final BaseErrorListener listener = new BaseErrorListener() {
            @Override
            public void syntaxError(final Recognizer<?, ?> recognizer, final Object offendingSymbol,
                                    final int line, final int charPositionInLine,
                                    final String message, final RecognitionException exception) {
                errors.add(line + ":" + charPositionInLine + " " + message);
            }
        };
        final PostgreSQLLexer lexer = new PostgreSQLLexer(CharStreams.fromString(sql));
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);
        final PostgreSQLParser parser = new PostgreSQLParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(listener);
        parser.root();
        return errors;
    }
}
