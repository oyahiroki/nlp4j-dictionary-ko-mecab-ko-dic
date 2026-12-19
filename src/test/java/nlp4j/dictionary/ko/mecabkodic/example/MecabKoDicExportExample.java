package nlp4j.dictionary.ko.mecabkodic.example;

import java.nio.file.Path;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;

/**
 * Exports original dictionary resources without transcoding.
 */
public class MecabKoDicExportExample {

    public static void main(String[] args) throws Exception {
        Path target = args.length == 0
                ? Path.of("target/mecab-ko-dic-export")
                : Path.of(args[0]);

        MecabKoDic.extractTo(target);
        System.out.println(target.toAbsolutePath());
    }
}
