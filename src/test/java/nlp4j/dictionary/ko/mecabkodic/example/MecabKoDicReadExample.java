package nlp4j.dictionary.ko.mecabkodic.example;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;

/**
 * Reads the original dictionary from the classpath, decoding it internally.
 */
public class MecabKoDicReadExample {

    public static void main(String[] args) throws Exception {
        System.out.println("mecab-ko-dic version: " + MecabKoDic.version());

        if (!MecabKoDic.isAvailable()) {
            throw new IllegalStateException("Missing files: " + MecabKoDic.missingFiles());
        }

        try (var reader = MecabKoDic.openReader("NNG.csv")) {
            reader.lines().limit(10).forEach(System.out::println);
        }
    }
}
