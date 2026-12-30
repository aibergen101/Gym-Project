package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the CSV files in the "data" folder. Values are separated by ';'.
 *
 * @author TODO_NAME_SURNAME
 */
public class FileManager {

    private static final Path MEMBERSHIP_FILE = Path.of("data", "memberships.csv");
    private static final Path TRAINING_FILE = Path.of("data", "trainings.csv");

    public void saveMemberships(List<Membership> memberships) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Membership membership : memberships) {
            lines.add(membership.toCsv());
        }
        writeLines(MEMBERSHIP_FILE, lines);
    }

    public void saveTrainings(List<Training> trainings) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Training training : trainings) {
            lines.add(training.toCsv());
        }
        writeLines(TRAINING_FILE, lines);
    }

    /** Wrong lines are skipped and described in the problems list. */
    public List<Membership> loadMemberships(List<String> problems) {
        List<Membership> memberships = new ArrayList<>();
        for (String line : readLines(MEMBERSHIP_FILE, problems)) {
            try {
                memberships.add(parseMembership(line));
            } catch (InvalidMembershipException | NumberFormatException e) {
                problems.add("Skipped line \"" + line + "\": " + e.getMessage());
            }
        }
        return memberships;
    }

    /** Wrong lines are skipped and described in the problems list. */
    public List<Training> loadTrainings(List<String> problems) {
        List<Training> trainings = new ArrayList<>();
        for (String line : readLines(TRAINING_FILE, problems)) {
            try {
                trainings.add(parseTraining(line));
            } catch (InvalidTrainingException | NumberFormatException e) {
                problems.add("Skipped line \"" + line + "\": " + e.getMessage());
            }
        }
        return trainings;
    }

    private Membership parseMembership(String line) throws InvalidMembershipException {
        String[] parts = line.split(";");
        if (parts.length == 4 && parts[0].equals("UNLIMITED")) {
            return new UnlimitedMembership(parts[1], Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        }
        if (parts.length == 4 && parts[0].equals("VISITPACK")) {
            return new VisitPackMembership(parts[1], Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        }
        throw new InvalidMembershipException("Unknown membership format.");
    }

    private Training parseTraining(String line) throws InvalidTrainingException {
        String[] parts = line.split(";");
        if (parts.length == 5 && parts[0].equals("PERSONAL")) {
            return new PersonalTraining(parts[1], parts[2], Integer.parseInt(parts[3]),
                    Double.parseDouble(parts[4]));
        }
        if (parts.length == 6 && parts[0].equals("GROUP")) {
            return new GroupTraining(parts[1], parts[2], Integer.parseInt(parts[3]),
                    Double.parseDouble(parts[4]), Integer.parseInt(parts[5]));
        }
        throw new InvalidTrainingException("Unknown training format.");
    }

    private void writeLines(Path file, List<String> lines) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, lines);
    }

    /** A missing file is not an error: the program starts with an empty list. */
    private List<String> readLines(Path file, List<String> problems) {
        List<String> lines = new ArrayList<>();
        if (!Files.exists(file)) {
            return lines;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            problems.add("Cannot read file " + file + ".");
        }
        return lines;
    }
}
