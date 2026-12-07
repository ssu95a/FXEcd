package ru.inversion.fxecd.load;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Standalone file safety regression; no TaskContext or database is created. */
public final class LoadContextFileSmoke {

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("fxecd-file-smoke-");
        try {
            Path input = dir.resolve("contract.xml");
            Path otherLog = dir.resolve("import.log");
            write(input, "original");
            write(otherLog, "old log");

            LoadContext.validateLogTarget(input, null);
            LoadContext.validateLogTarget(null, input);
            LoadContext.validateLogTarget(input, otherLog);
            LoadContext.validateLogTarget(input, dir.resolve("new.log"));
            expectRejected(input, input);
            expectRejected(input, dir.resolve(".").resolve("contract.xml"));

            Path hardLink = dir.resolve("hard.log");
            Path symLink = dir.resolve("sym.log");
            boolean hard = false, sym = false;
            try {
                Files.createLink(hardLink, input);
                hard = true;
            } catch (IOException | UnsupportedOperationException | SecurityException ex) {
                System.out.println("SKIP hard link: " + ex);
            }
            try {
                Files.createSymbolicLink(symLink, input);
                sym = true;
            } catch (IOException | UnsupportedOperationException | SecurityException ex) {
                System.out.println("SKIP symbolic link: " + ex);
            }
            if (hard)
                expectRejected(input, hardLink);
            if (sym)
                expectRejected(input, symLink);

            try (Writer a = LoadContext.openUniqueXml(dir, "contract");
                 Writer b = LoadContext.openUniqueXml(dir, "contract")) {
                a.write("second");
                b.write("third");
            }
            require("original".equals(read(input)), "input overwritten");
            require("second".equals(read(dir.resolve("contract_2.xml"))), "second XML lost");
            require("third".equals(read(dir.resolve("contract_3.xml"))), "third XML lost");

            if (sym) {
                Path alias = dir.resolve("alias.xml");
                Files.createSymbolicLink(alias, input);
                try (Writer w = LoadContext.openUniqueXml(dir, "alias")) {
                    w.write("diagnostic");
                }
                require(Files.isSymbolicLink(alias), "existing link replaced");
                require("original".equals(read(input)), "input overwritten through link");
                require("diagnostic".equals(read(dir.resolve("alias_2.xml"))), "diagnostic missing");
            }
            require("old log".equals(read(otherLog)), "validation modified unrelated file");
            System.out.println("LoadContextFileSmoke PASS");
        } finally {
            List<Path> paths = new ArrayList<>();
            try (Stream<Path> stream = Files.walk(dir)) {
                stream.sorted(Comparator.reverseOrder()).forEach(paths::add);
            }
            for (Path path : paths)
                Files.deleteIfExists(path);
        }
    }

    private static void expectRejected(Path input, Path log) {
        try {
            LoadContext.validateLogTarget(input, log);
            throw new AssertionError("unsafe log target accepted: " + log);
        } catch (IllegalStateException expected) {
            // Expected: no writer is opened.
        }
    }

    private static void write(Path file, String text) throws IOException {
        Files.write(file, text.getBytes(StandardCharsets.UTF_8));
    }

    private static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    private static void require(boolean value, String message) {
        if (!value)
            throw new AssertionError(message);
    }
}
