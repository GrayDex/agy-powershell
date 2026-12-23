package com.agy.rider;

import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class AgyTerminalLauncher {

    public static final class LaunchException extends Exception {
        private static final long serialVersionUID = 1L;

        public LaunchException(String message) {
            super(message);
        }

        public LaunchException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private AgyTerminalLauncher() {
    }

    public static void launch(@NotNull Project project, @NotNull AgyTerminalSettings.State settings)
            throws LaunchException {
        Path workingDir = resolveWorkingDir(project);
        String wtExecutable = resolveWtExecutable(settings.wtPath);
        String pwshExecutable = resolvePwshExecutable(settings.pwshPath);
        String agyCommand = (settings.agyCommand == null || settings.agyCommand.isBlank())
                ? "agy"
                : settings.agyCommand.trim();
        String wtProfile = settings.wtProfile == null ? "" : settings.wtProfile.trim();
        String tabTitle = "agy - " + project.getName();

        List<String> command = buildCommand(
                wtExecutable,
                pwshExecutable,
                workingDir,
                tabTitle,
                wtProfile,
                agyCommand,
                settings.openInNewTab,
                settings.keepShellOpen
        );

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workingDir.toFile());
        try {
            processBuilder.start();
        } catch (IOException ex) {
            throw new LaunchException(
                    "Не удалось запустить Windows Terminal (" + wtExecutable + "): " + ex.getMessage(),
                    ex
            );
        }
    }

    static @NotNull List<String> buildCommand(
            @NotNull String wtExecutable,
            @NotNull String pwshExecutable,
            @NotNull Path workingDir,
            @NotNull String tabTitle,
            @NotNull String wtProfile,
            @NotNull String agyCommand,
            boolean openInNewTab,
            boolean keepShellOpen
    ) {
        List<String> cmd = new ArrayList<>();
        cmd.add(wtExecutable);
        cmd.add("-w");
        cmd.add(openInNewTab ? "0" : "new");
        cmd.add("new-tab");
        if (!wtProfile.isEmpty()) {
            cmd.add("-p");
            cmd.add(escapeWtSemicolons(wtProfile));
        }
        cmd.add("-d");
        cmd.add(escapeWtSemicolons(workingDir.toString()));
        cmd.add("--title");
        cmd.add(escapeWtSemicolons(tabTitle));
        cmd.add("--");
        cmd.add(pwshExecutable);
        cmd.add("-NoLogo");
        if (keepShellOpen) {
            cmd.add("-NoExit");
        }
        cmd.add("-Command");
        cmd.add(escapeWtSemicolons(agyCommand));
        return cmd;
    }

    private static @NotNull Path resolveWorkingDir(@NotNull Project project) throws LaunchException {
        String basePath = project.getBasePath();
        if (basePath == null || basePath.isBlank()) {
            throw new LaunchException("Не удалось определить корневую директорию текущего проекта.");
        }
        try {
            Path dir = Path.of(basePath).toAbsolutePath().normalize();
            if (!Files.isDirectory(dir)) {
                throw new LaunchException("Директория проекта не существует: " + dir);
            }
            return dir;
        } catch (InvalidPathException ex) {
            throw new LaunchException("Некорректный путь проекта: " + basePath, ex);
        }
    }

    private static @NotNull String resolveWtExecutable(@Nullable String configured) throws LaunchException {
        if (configured != null && !configured.isBlank()) {
            return configured.trim();
        }

        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            Path windowsAppsWt = Path.of(localAppData, "Microsoft", "WindowsApps", "wt.exe");
            if (executableExists(windowsAppsWt)) {
                return windowsAppsWt.toString();
            }
        }

        String fromPath = findInPath("wt.exe");
        if (fromPath != null) {
            return fromPath;
        }

        throw new LaunchException(
                "Windows Terminal (wt.exe) не найден. Установите Windows Terminal или укажите путь к wt.exe "
                        + "в Settings -> Tools -> Agy Terminal."
        );
    }

    private static @NotNull String resolvePwshExecutable(@Nullable String configured) throws LaunchException {
        if (configured != null && !configured.isBlank()) {
            return configured.trim();
        }

        String fromPath = findInPath("pwsh.exe");
        if (fromPath != null) {
            return fromPath;
        }

        List<Path> candidates = new ArrayList<>();
        String programFiles = System.getenv("ProgramFiles");
        if (programFiles != null && !programFiles.isBlank()) {
            candidates.add(Path.of(programFiles, "PowerShell", "7", "pwsh.exe"));
            candidates.add(Path.of(programFiles, "PowerShell", "7-preview", "pwsh.exe"));
        }
        candidates.add(Path.of("C:\\Program Files\\PowerShell\\7\\pwsh.exe"));

        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            candidates.add(Path.of(localAppData, "Microsoft", "WindowsApps", "pwsh.exe"));
            candidates.add(Path.of(localAppData, "Programs", "PowerShell", "7", "pwsh.exe"));
        }

        String userProfile = System.getenv("USERPROFILE");
        if (userProfile != null && !userProfile.isBlank()) {
            candidates.add(Path.of(userProfile, ".dotnet", "tools", "pwsh.exe"));
            candidates.add(Path.of(userProfile, "scoop", "shims", "pwsh.exe"));
        }

        for (Path candidate : candidates) {
            if (executableExists(candidate)) {
                return candidate.toString();
            }
        }

        String fromRegistry = queryAppPathsRegistry("pwsh.exe");
        if (fromRegistry != null) {
            return fromRegistry;
        }

        throw new LaunchException(
                "PowerShell 7 (pwsh.exe) не найден. Установите его (winget install Microsoft.PowerShell) "
                        + "или укажите путь к pwsh.exe в Settings -> Tools -> Agy Terminal."
        );
    }

    private static @Nullable String findInPath(@NotNull String executableName) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null || pathEnv.isBlank()) {
            return null;
        }
        String[] entries = pathEnv.split(File.pathSeparator);
        for (String rawEntry : entries) {
            String entry = rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }
            if (entry.startsWith("\"") && entry.endsWith("\"") && entry.length() > 1) {
                entry = entry.substring(1, entry.length() - 1);
            }
            try {
                Path candidate = Path.of(entry, executableName);
                if (executableExists(candidate)) {
                    return candidate.toString();
                }
            } catch (InvalidPathException ignored) {
                // Skip malformed PATH entries
            }
        }
        return null;
    }

    private static @Nullable String queryAppPathsRegistry(@NotNull String executableName) {
        Process process = null;
        try {
            process = new ProcessBuilder(
                    "reg.exe",
                    "query",
                    "HKLM\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\App Paths\\" + executableName,
                    "/ve"
            ).redirectErrorStream(true).start();

            if (!process.waitFor(2, TimeUnit.SECONDS) || process.exitValue() != 0) {
                return null;
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String token = null;
                    int idx = line.indexOf("REG_EXPAND_SZ");
                    if (idx >= 0) {
                        token = "REG_EXPAND_SZ";
                    } else {
                        idx = line.indexOf("REG_SZ");
                        if (idx >= 0) {
                            token = "REG_SZ";
                        }
                    }
                    if (token != null) {
                        String value = line.substring(idx + token.length()).trim();
                        if (value.startsWith("\"") && value.endsWith("\"") && value.length() > 1) {
                            value = value.substring(1, value.length() - 1);
                        }
                        if (!value.isEmpty() && executableExists(Path.of(value))) {
                            return value;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            return null;
        } finally {
            if (process != null) {
                process.destroyForcibly();
            }
        }
        return null;
    }

    private static boolean executableExists(@NotNull Path path) {
        return (Files.exists(path) && !Files.isDirectory(path))
                || (Files.exists(path, LinkOption.NOFOLLOW_LINKS) && !Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS));
    }

    private static @NotNull String escapeWtSemicolons(@NotNull String value) {
        return value.replace(";", "\\;");
    }
}
