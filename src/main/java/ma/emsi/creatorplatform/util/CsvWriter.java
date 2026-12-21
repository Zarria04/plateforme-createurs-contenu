package ma.emsi.creatorplatform.util;

import java.io.PrintWriter;
import java.util.List;

/** Ecriture CSV minimale (separateur ';' pour Excel en francais, echappement des guillemets). */
public final class CsvWriter {

    private CsvWriter() {
    }

    public static void writeRow(PrintWriter out, List<?> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sb.append(';');
            sb.append(escape(values.get(i)));
        }
        out.print(sb);
        out.print("\r\n");
    }

    static String escape(Object value) {
        if (value == null) return "";
        String s = value.toString();
        // Protection contre l'injection de formules dans un tableur
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0 && !s.matches("-?[0-9.,]+")) {
            s = "'" + s;
        }
        if (s.contains(";") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
