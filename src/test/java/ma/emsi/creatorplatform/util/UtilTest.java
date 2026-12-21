package ma.emsi.creatorplatform.util;

import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {

    @Test
    void passwordIsHashedWithSaltAndVerified() {
        String h1 = PasswordHasher.hash("Demo1234!");
        String h2 = PasswordHasher.hash("Demo1234!");
        assertNotEquals(h1, h2, "deux haches du meme mot de passe doivent differer (sel)");
        assertFalse(h1.contains("Demo1234!"));
        assertTrue(PasswordHasher.verify("Demo1234!", h1));
        assertFalse(PasswordHasher.verify("mauvais", h1));
        assertFalse(PasswordHasher.verify("Demo1234!", "texte-en-clair"));
    }

    @Test
    void csvEscapesSeparatorsQuotesAndFormulas() {
        StringWriter sw = new StringWriter();
        CsvWriter.writeRow(new PrintWriter(sw, true), List.of("a;b", "dit \"oui\"", "=SOMME(A1)", "-12.50"));
        assertEquals("\"a;b\";\"dit \"\"oui\"\"\";'=SOMME(A1);-12.50\r\n", sw.toString());
    }

    @Test
    void jsonArraysAreSafeForScriptTags() {
        assertEquals("[\"a\",\"\\u003c/script\\u003e\"]", Json.strings(List.of("a", "</script>")));
        assertEquals("[1,2.5]", Json.numbers(List.of(1, 2.5)));
    }
}
