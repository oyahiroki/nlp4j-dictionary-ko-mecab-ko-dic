package nlp4j.dictionary.ko.mecabkodic.example;

import java.util.Arrays;
import java.util.List;

import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;
import opennlp.tools.tokenize.lattice.LatticeTokenizer;
import opennlp.tools.tokenize.lattice.MecabDictionary;
import opennlp.tools.tokenize.lattice.Morpheme;

/**
 * Apache OpenNLP 3.0 example. No dictionary path or charset at the call site.
 */
public class OpenNlpLatticeTokenizerExample {

    public static void main(String[] args) throws Exception {

        MecabDictionary dictionary = MecabKoDic.load(MecabDictionary::load);
        LatticeTokenizer tokenizer = new LatticeTokenizer(dictionary);

        String text = args.length == 0 ? "어제 저는 예쁜 꽃을 샀고 맛있는 음식을 먹었습니다." : args[0];

        System.out.println(Arrays.toString(tokenizer.tokenize(text)));
        System.out.println("表層形\t開始\t終了\t品詞\t読み\tタイプ\t分解表現\t未知語");

        for (Morpheme m : tokenizer.analyze(text)) {
            List<String> features = m.features();
            System.out.printf("%s\t%d\t%d\t%s\t%s\t%s\t%s\t%b%n",
                    m.surface(),
                    m.span().getStart(),
                    m.span().getEnd(),
                    feature(features, 0),
                    feature(features, 3),
                    feature(features, 4),
                    feature(features, 7),
                    m.unknown());
        }
    }

    private static String feature(List<String> features, int index) {
        return index < features.size() ? features.get(index) : "*";
    }
}
