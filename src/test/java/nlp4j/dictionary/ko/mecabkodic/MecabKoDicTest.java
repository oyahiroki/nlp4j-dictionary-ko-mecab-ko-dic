package nlp4j.dictionary.ko.mecabkodic;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;
import nlp4j.dictionary.ko.mecabkodic.MecabKoDicResources;

/**
 * Unit tests use synthetic Korean text only, not any real mecab-ko-dic entries.
 */
class MecabKoDicTest {

    private static final Charset UTF_8 = StandardCharsets.UTF_8;
    private static final String TEST_TEXT = "테스트용 문자열";
    private static final byte[] TEST_BYTES =
            (TEST_TEXT + "\n").getBytes(UTF_8);

    @TempDir Path work;
    private URLClassLoader fixtureLoader;
    private MecabKoDicResources fixture;
    private Path fixtureDir;

    @BeforeEach
    void setUp() throws IOException {
        Path root = Files.createDirectory(work.resolve("fixture"));
        fixtureDir = root.resolve(MecabKoDic.RESOURCE_PATH);
        Files.createDirectories(fixtureDir);

        for (String name : MecabKoDic.dictionaryFiles()) {
            Files.write(fixtureDir.resolve(name), TEST_BYTES);
        }

        fixtureLoader = new URLClassLoader(
                new URL[]{root.toUri().toURL()}, null);

        fixture = new MecabKoDicResources(fixtureLoader, MecabKoDic.RESOURCE_PATH,
                UTF_8, MecabKoDic.dictionaryFiles());
    }

    @AfterEach
    void tearDown() throws IOException {
        if (fixtureLoader != null) {
            fixtureLoader.close();
        }
    }

    @Test
    void dictionaryMetadata() {
        assertEquals("2.1.1-20180720", MecabKoDic.version());
        assertEquals(40, MecabKoDic.csvFiles().size());
        assertEquals(47, MecabKoDic.dictionaryFiles().size());
        assertTrue(MecabKoDic.dictionaryFiles().contains("matrix.def"));
        assertTrue(MecabKoDic.dictionaryFiles().contains("COPYING"));
        assertThrows(UnsupportedOperationException.class,
                () -> MecabKoDic.csvFiles().add("invalid.csv"));
    }

    @Test
    void readsUtf8WithoutCallerSpecifyingEncoding() throws IOException {
        try (var reader = fixture.openReader("NNG.csv")) {
            assertEquals(TEST_TEXT, reader.readLine());
            assertNull(reader.readLine());
        }
    }

    @Test
    void visitsAllCsvFiles() throws IOException {
        List<String> lines = new ArrayList<>();
        fixture.forEachLine(MecabKoDic.csvFiles(), lines::add);
        assertEquals(40, lines.size());
        assertTrue(lines.stream().allMatch(TEST_TEXT::equals));
    }

    @Test
    void rejectsUnrecognizedFileName() {
        assertThrows(IllegalArgumentException.class,
                () -> fixture.openReader("../secret.txt"));
    }

    @Test
    void reportsMissingResource() throws IOException {
        Files.delete(fixtureDir.resolve("matrix.def"));
        assertEquals(List.of("matrix.def"), fixture.missingFiles());
        assertThrows(FileNotFoundException.class,
                () -> fixture.openReader("matrix.def"));
        Path target = work.resolve("missing");
        assertThrows(FileNotFoundException.class, () -> fixture.extractTo(target));
        assertFalse(Files.exists(target));
    }

    @Test
    void extractsAllBytesUnchanged() throws IOException {
        Path target = work.resolve("extracted");
        fixture.extractTo(target);
        for (String name : MecabKoDic.dictionaryFiles()) {
            assertArrayEquals(TEST_BYTES, Files.readAllBytes(target.resolve(name)));
        }
    }

    @Test
    void refusesToOverwriteAnyExistingFile() throws IOException {
        Path target = Files.createDirectory(work.resolve("existing"));
        Path existingFile = target.resolve("matrix.def");
        Files.writeString(existingFile, "keep");
        assertThrows(FileAlreadyExistsException.class,
                () -> fixture.extractTo(target));
        assertEquals("keep", Files.readString(existingFile));
        assertFalse(Files.exists(target.resolve("CoinedWord.csv")));
    }

    @Test
    void passesCharsetAndDirectoryAndDeletesAfterSuccess() throws IOException {
        AtomicReference<Path> extractedDir = new AtomicReference<>();
        String result = fixture.load((path, charset) -> {
            extractedDir.set(path);
            assertEquals(UTF_8, charset);
            return Files.readString(path.resolve("NNG.csv"), charset).strip();
        });

        assertEquals(TEST_TEXT, result);
        assertFalse(Files.exists(extractedDir.get()));
    }

    @Test
    void deletesTemporaryDirectoryAfterLoaderFails() {
        AtomicReference<Path> extractedDir = new AtomicReference<>();
        IOException error = assertThrows(IOException.class,
                () -> fixture.load((path, charset) -> {
                    extractedDir.set(path);
                    throw new IOException("loader test");
                }));
        assertEquals("loader test", error.getMessage());
        assertNotNull(extractedDir.get());
        assertFalse(Files.exists(extractedDir.get()));
    }

    @Test
    void rejectsMalformedEncodingInsteadOfSubstituting() throws IOException {
        // A single incomplete UTF-8 lead byte.
        Files.write(fixtureDir.resolve("NNG.csv"), new byte[]{(byte) 0xC3});
        try (var reader = fixture.openReader("NNG.csv")) {
            assertThrows(IOException.class, reader::readLine);
        }
    }
}
