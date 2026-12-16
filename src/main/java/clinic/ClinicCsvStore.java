package clinic;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class ClinicCsvStore {
    private static Path root() { return Path.of(System.getProperty("clinic.data.dir", "clinicq-data")).toAbsolutePath(); }
    private ClinicCsvStore() {}

    static synchronized List<List<String>> read(String file) {
        Path path = root().resolve(file);
        if (!Files.exists(path)) return List.of();
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            List<List<String>> rows = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) if (!lines.get(i).isBlank()) rows.add(parse(lines.get(i)));
            return rows;
        } catch (IOException ex) { throw new IllegalStateException("Unable to read " + path + ": " + ex.getMessage(), ex); }
    }

    static synchronized void write(String file, String header, List<List<String>> rows) {
        try {
            Files.createDirectories(root());
            List<String> lines = new ArrayList<>();
            lines.add(header);
            for (List<String> row : rows) lines.add(row.stream().map(ClinicCsvStore::quote).reduce((a,b) -> a + "," + b).orElse(""));
            Path target = root().resolve(file);
            Path temp = root().resolve(file + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try { Files.move(temp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException ex) { Files.move(temp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException ex) { throw new IllegalStateException("Unable to save " + file + ": " + ex.getMessage(), ex); }
    }

    private static String quote(String value) { String v = value == null ? "" : value; return "\"" + v.replace("\"", "\"\"") + "\""; }
    private static List<String> parse(String line) {
        List<String> values = new ArrayList<>(); StringBuilder value = new StringBuilder(); boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') { if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; } else quoted = !quoted; }
            else if (c == ',' && !quoted) { values.add(value.toString()); value.setLength(0); }
            else value.append(c);
        }
        values.add(value.toString()); return values;
    }
}
