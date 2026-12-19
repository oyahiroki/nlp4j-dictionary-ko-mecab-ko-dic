package nlp4j.dictionary.ko.mecabkodic;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;

final class RealDictionarySupport {

    private RealDictionarySupport() {
    }

    static void requireOrSkip() {
        boolean available = MecabKoDic.isAvailable();
        String message = "Install the original mecab-ko-dic files as described in README.md. "
                + "Missing: " + MecabKoDic.missingFiles();

        if (Boolean.getBoolean("requireMecabKoDic")) {
            assertTrue(available, message);
        } else {
            assumeTrue(available, message);
        }
    }
}
