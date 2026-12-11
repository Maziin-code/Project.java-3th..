package com.autodrive.services;

import com.autodrive.dao.DatabaseConnection;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class DatabaseBackupService {
    private static final DateTimeFormatter FILE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    public Path createBackup(Path directory) throws IOException, InterruptedException {
        if (!Files.isDirectory(directory)) {
            throw new IOException("Choose an existing folder for the backup.");
        }

        String database = DatabaseConnection.getSetting("DB_NAME", "autodrive");
        if (!database.matches("[A-Za-z0-9_]+")) {
            throw new IOException("DB_NAME may contain only letters, numbers, and underscores.");
        }

        Path dumpExecutable = findDumpExecutable();
        Path optionsFile = Files.createTempFile("autodrive-mysql-", ".cnf");
        Path errorFile = null;
        Path backupFile = null;
        boolean completed = false;

        try {
            errorFile = Files.createTempFile("autodrive-mysqldump-", ".log");
            backupFile = uniqueBackupPath(directory);
            Files.writeString(optionsFile, mysqlOptions(), StandardCharsets.UTF_8);
            List<String> command = new ArrayList<>();
            command.add(dumpExecutable.toString());
            command.add("--defaults-extra-file=" + optionsFile);
            command.add("--single-transaction");
            command.add("--routines");
            command.add("--triggers");
            command.add("--events");
            command.add("--databases");
            command.add(database);

            Process process = new ProcessBuilder(command)
                    .redirectOutput(backupFile.toFile())
                    .redirectError(errorFile.toFile())
                    .start();
            try {
                if (!process.waitFor(2, TimeUnit.MINUTES)) {
                    process.destroyForcibly();
                    process.waitFor();
                    throw new IOException("The backup timed out after two minutes.");
                }
            } catch (InterruptedException ex) {
                process.destroyForcibly();
                Thread.currentThread().interrupt();
                throw ex;
            }

            String diagnostics = Files.readString(errorFile, StandardCharsets.UTF_8).trim();
            if (process.exitValue() != 0) {
                throw new IOException("mysqldump failed with exit code " + process.exitValue()
                        + (diagnostics.isEmpty() ? "." : ":\n" + diagnostics));
            }
            if (!Files.exists(backupFile) || Files.size(backupFile) == 0) {
                throw new IOException("mysqldump completed but produced an empty backup.");
            }
            completed = true;
            return backupFile;
        } finally {
            Files.deleteIfExists(optionsFile);
            if (errorFile != null) {
                Files.deleteIfExists(errorFile);
            }
            if (!completed && backupFile != null) {
                Files.deleteIfExists(backupFile);
            }
        }
    }

    private String mysqlOptions() throws IOException {
        String host = DatabaseConnection.getSetting("DB_HOST", "localhost");
        String port = DatabaseConnection.getSetting("DB_PORT", "3306");
        String user = DatabaseConnection.getSetting("DB_USER", "root");
        String password = DatabaseConnection.getSetting("DB_PASSWORD", "");
        return "[client]\n"
                + "host=" + optionValue(host) + "\n"
                + "port=" + optionValue(port) + "\n"
                + "user=" + optionValue(user) + "\n"
                + (password.isEmpty() ? "" : "password=" + optionValue(password) + "\n");
    }

    private String optionValue(String value) throws IOException {
        if (value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0 || value.indexOf('\0') >= 0) {
            throw new IOException("Database connection settings cannot contain line breaks.");
        }
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private Path findDumpExecutable() throws IOException {
        String configuredPath = System.getenv("MYSQLDUMP_PATH");
        if (configuredPath != null && !configuredPath.trim().isEmpty()) {
            Path executable = Path.of(configuredPath.trim()).toAbsolutePath().normalize();
            if (Files.isRegularFile(executable)) {
                return executable;
            }
            throw new IOException("MYSQLDUMP_PATH does not point to a file: " + executable);
        }

        List<Path> candidates = new ArrayList<>();
        String xamppHome = System.getenv("XAMPP_HOME");
        if (xamppHome != null && !xamppHome.trim().isEmpty()) {
            candidates.add(Path.of(xamppHome.trim(), "mysql", "bin", "mysqldump.exe"));
        }
        candidates.add(Path.of("C:\\xampp\\mysql\\bin\\mysqldump.exe"));
        candidates.add(Path.of("D:\\xampp\\mysql\\bin\\mysqldump.exe"));
        candidates.add(Path.of("C:\\Program Files\\xampp\\mysql\\bin\\mysqldump.exe"));

        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }

        String path = System.getenv("PATH");
        if (path != null) {
            for (String directory : path.split(java.util.regex.Pattern.quote(
                    System.getProperty("path.separator")))) {
                Path candidate = Path.of(directory, "mysqldump.exe");
                if (Files.isRegularFile(candidate)) {
                    return candidate;
                }
            }
        }
        throw new IOException("Could not find mysqldump.exe. Set MYSQLDUMP_PATH to your XAMPP "
                + "mysql\\bin\\mysqldump.exe file.");
    }

    private Path uniqueBackupPath(Path directory) {
        String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP);
        Path candidate = directory.resolve("autodrive_backup_" + timestamp + ".sql");
        int suffix = 1;
        while (Files.exists(candidate)) {
            candidate = directory.resolve("autodrive_backup_" + timestamp + "_" + suffix + ".sql");
            suffix++;
        }
        return candidate;
    }
}
