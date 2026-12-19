package nlp4j.dictionary.ko.mecabkodic;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;

/**
 * Integration tests run only when the user installs the real dictionary.
 * The with-mecab-ko-dic profile makes it mandatory.
 */
class MecabKoDicIntegrationTest {

    @BeforeAll
    static void checkDictionary() {
        RealDictionarySupport.requireOrSkip();
    }

    @Test
    void everyCsvCanBeOpened() throws Exception {
        for (String name : MecabKoDic.csvFiles()) {
            try (var reader = MecabKoDic.openReader(name)) {
                assertNotNull(reader.readLine(), name);
            }
        }
    }

    @Test
    void extractsAllFiles(@TempDir Path directory) throws Exception {
        MecabKoDic.extractTo(directory);
        for (String name : MecabKoDic.dictionaryFiles()) {
            assertTrue(Files.isRegularFile(directory.resolve(name)), name);
        }
        assertTrue(Files.size(directory.resolve("matrix.def")) > 0);
    }
}
