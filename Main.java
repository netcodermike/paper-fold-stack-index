import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public final class Main {
    private record Panel(int number, boolean faceUp) {
        Panel flipped() {
            return new Panel(number, !faceUp);
        }

        @Override public String toString() {
            return number + (faceUp ? "+" : "-");
        }
    }

    private static int count(String token, int maximum, String message) {
        try {
            int value = Integer.parseInt(token);
            if (value >= 1 && value <= maximum) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Report format and range errors together.
        }
        throw new IllegalArgumentException(message);
    }

    private static String simulate(List<String> lines) {
        if (lines.isEmpty() || lines.size() > 10001) {
            throw new IllegalArgumentException("Expected a panel count and at most 10,000 fold rows.");
        }
        String[] header = lines.get(0).strip().split("\\s+");
        if (header.length != 2 || !header[0].equals("panels")) {
            throw new IllegalArgumentException("The first row must be 'panels N'.");
        }
        int panelCount = count(header[1], 10000, "Panel count must be between 1 and 10,000.");
        var columns = new ArrayList<List<Panel>>();
        for (int panel = 1; panel <= panelCount; panel++) {
            columns.add(new ArrayList<>(List.of(new Panel(panel, true))));
        }
        var report = new StringBuilder("Starting panels: ").append(panelCount).append('\n');
        for (int i = 1; i < lines.size(); i++) {
            String row = lines.get(i).strip();
            if (row.isEmpty()) {
                continue;
            }
            String[] parts = row.split("\\s+");
            if (parts.length != 2 || (!parts[0].equals("left") && !parts[0].equals("right"))) {
                throw new IllegalArgumentException("Invalid fold at line " + (i + 1) + ".");
            }
            int width = columns.size();
            int moving = count(parts[1], width / 2, "Fold would overhang or is invalid at line " + (i + 1) + ".");
            boolean left = parts[0].equals("left");
            int crease = left ? moving : width - moving;
            for (int offset = 0; offset < moving; offset++) {
                int source = left ? crease - 1 - offset : crease + offset;
                int target = left ? crease + offset : crease - 1 - offset;
                List<Panel> folded = columns.get(source);
                List<Panel> remaining = columns.get(target);
                for (int depth = folded.size() - 1; depth >= 0; depth--) {
                    remaining.add(folded.get(depth).flipped());
                }
            }
            columns = new ArrayList<>(left ? columns.subList(crease, width) : columns.subList(0, crease));
            report.append("Fold ").append(parts[0]).append(' ').append(moving)
                    .append(" -> ").append(columns.size()).append(" columns\n");
        }
        report.append("Final stack (top to bottom)\n");
        for (int i = 0; i < columns.size(); i++) {
            List<Panel> column = columns.get(i);
            var stack = new StringJoiner(" ");
            for (int depth = column.size() - 1; depth >= 0; depth--) {
                stack.add(column.get(depth).toString());
            }
            report.append("Column ").append(i + 1).append(": ").append(stack).append('\n');
        }
        return report.toString();
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -cp bin Main folds.txt");
            System.exit(2);
        }
        try {
            System.out.print(simulate(Files.readAllLines(Path.of(args[0]))));
        } catch (IOException | IllegalArgumentException error) {
            System.err.println(error.getMessage());
            System.exit(2);
        }
    }
}
