package nlp4j.dictionary.ko.mecabkodic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;
import opennlp.tools.tokenize.lattice.LatticeTokenizer;
import opennlp.tools.tokenize.lattice.MecabDictionary;

class OpenNlpIntegrationTest {

    @BeforeAll
    static void checkDictionary() {
        RealDictionarySupport.requireOrSkip();
    }

    @Test
    void loadsAndTokenizesAfterTemporaryDirectoryWasRemoved() throws Exception {
        MecabDictionary dictionary = MecabKoDic.load(MecabDictionary::load);
        LatticeTokenizer tokenizer = new LatticeTokenizer(dictionary);

        String text = "저는 책을 읽습니다.";
        String[] tokens = tokenizer.tokenize(text);

        assertEquals(text.replace(" ", ""), String.join("", tokens));
        assertTrue(Arrays.asList(tokens).contains("책"));
        for (var morpheme : tokenizer.analyze(text)) {
            assertEquals(morpheme.surface(), text.substring(
                    morpheme.span().getStart(), morpheme.span().getEnd()));
        }
        assertFalse(tokenizer.analyze(text).isEmpty());
    }
}
