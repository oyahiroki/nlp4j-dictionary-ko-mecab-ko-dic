# NLP4J Dictionary — MeCab Korean Dictionary

**mecab-ko-dic 2.1.1-20180720 packaged for Java and Apache OpenNLP 3.0.**

This NLP4J library makes the Korean morphological dictionary `mecab-ko-dic` available on the Java classpath. With Apache OpenNLP 3.0’s `LatticeTokenizer`, you can analyze Korean text without installing native MeCab libraries or downloading the dictionary separately.

- [Maven Central — 0.1.0.0](https://repo1.maven.org/maven2/org/nlp4j/nlp4j-mecab-ko-dic/0.1.0.0/)
- [GitHub](https://github.com/oyahiroki/nlp4j-dictionary-ko-mecab-ko-dic)
- [NLP4J](https://nlp4j.org/)

## 1. Maven

Use Java 21. Add the following dependency to your `pom.xml` to get the published JAR, which includes the dictionary.

```xml
<dependency>
    <groupId>org.nlp4j</groupId>
    <artifactId>nlp4j-dictionary-ko-mecab-ko-dic</artifactId>
    <version>0.1.0.0</version>
</dependency>
```

To analyze Korean text with Apache OpenNLP 3.0, add this dependency as well.

```xml
<dependency>
    <groupId>org.apache.opennlp</groupId>
    <artifactId>opennlp-runtime</artifactId>
    <version>3.0.0</version>
</dependency>
```

The Java API is independent of any morphological analyzer. You only need the OpenNLP dependency if your application uses OpenNLP.

| Setting | Value |
|---|---|
| GitHub repository | nlp4j-dictionary-ko-mecab-ko-dic |
| Maven artifactId | nlp4j-dictionary-ko-mecab-ko-dic |
| Library version | 0.1.0.0 |
| Dictionary version | 2.1.1-20180720 |
| Java package | nlp4j.dictionary.ko.mecabkodic |
| Encoding | UTF-8 |

## 2. Quick start with Apache OpenNLP 3.0

```java
import java.util.Arrays;
import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;
import opennlp.tools.tokenize.lattice.LatticeTokenizer;
import opennlp.tools.tokenize.lattice.MecabDictionary;

public class KoreanExample {
    public static void main(String[] args) throws Exception {
        MecabDictionary dictionary = MecabKoDic.load(MecabDictionary::load);
        LatticeTokenizer tokenizer = new LatticeTokenizer(dictionary);

        String text = "어제 저는 예쁜 꽃을 샀고 맛있는 음식을 먹었습니다.";

        System.out.println(Arrays.toString(tokenizer.tokenize(text)));

        for (var m : tokenizer.analyze(text)) {
            System.out.printf("%s\t%d\t%d\t%s\t%b%n",
                    m.surface(),
                    m.span().getStart(),
                    m.span().getEnd(),
                    m.features(),
                    m.unknown());
        }
    }
}
```

The example sentence means “Yesterday, I bought some pretty flowers and ate some delicious food.”

The tokenizer returns these tokens.

```text
[어제, 저, 는, 예쁜, 꽃, 을, 샀, 고, 맛있, 는, 음식, 을, 먹, 었, 습니다, .]
```

The full `OpenNlpLatticeTokenizerExample` sample displays the following fields for each token.

| Surface | Start | End | POS | Reading | Type | Expression | Unknown |
|---|---:|---:|---|---|---|---|---|
| 어제 | 0 | 2 | NNG | 어제 | `*` | `*` | false |
| 저 | 3 | 4 | NP | 저 | `*` | `*` | false |
| 는 | 4 | 5 | JX | 는 | `*` | `*` | false |
| 예쁜 | 6 | 8 | VA+ETM | 예쁜 | Inflect | `예쁘/VA/*+ᆫ/ETM/*` | false |
| 꽃 | 9 | 10 | NNG | 꽃 | `*` | `*` | false |
| 을 | 10 | 11 | JKO | 을 | `*` | `*` | false |
| 샀 | 12 | 13 | VV+EP | 샀 | Inflect | `사/VV/*+ㅏㅆ/EP/*` | false |
| 고 | 13 | 14 | EC | 고 | `*` | `*` | false |
| 맛있 | 15 | 17 | VA | 맛있 | `*` | `*` | false |
| 는 | 17 | 18 | ETM | 는 | `*` | `*` | false |
| 음식 | 19 | 21 | NNG | 음식 | `*` | `*` | false |
| 을 | 21 | 22 | JKO | 을 | `*` | `*` | false |
| 먹 | 23 | 24 | VV | 먹 | `*` | `*` | false |
| 었 | 24 | 25 | EP | 었 | `*` | `*` | false |
| 습니다 | 25 | 28 | EF | 습니다 | `*` | `*` | false |
| . | 28 | 29 | SF | `*` | `*` | `*` | false |

The **Surface** column shows the text as it appears in the sentence. The **Expression** column shows how the dictionary decomposes an inflected form.
For example, the entry for `예쁜` contains the adjective stem `예쁘`, and the entry for `샀` contains the verb stem `사`.

For repeated analysis, load the dictionary once and reuse the tokenizer.

## 3. Accessing the dictionary directly

You can read the original CSV files directly without a morphological analyzer. This example prints the first ten lines of `NNG.csv`.

```java
import nlp4j.dictionary.ko.mecabkodic.MecabKoDic;

public class DictionaryExample {
    public static void main(String[] args) throws Exception {
        System.out.println("mecab-ko-dic version: " + MecabKoDic.version());

        if (!MecabKoDic.isAvailable()) {
            throw new IllegalStateException(
                    "Missing files: " + MecabKoDic.missingFiles());
        }

        try (var reader = MecabKoDic.openReader("NNG.csv")) {
            reader.lines().limit(10).forEach(System.out::println);
        }
    }
}
```

The library handles UTF-8 decoding automatically.

## 4. Java API

`MecabKoDic` exposes the same methods as the NLP4J library for the Japanese IPADIC dictionary.

| Method | Description |
|---|---|
| `version()` | Returns the upstream dictionary version. |
| `csvFiles()` | Returns an immutable list of all 40 CSV filenames. |
| `dictionaryFiles()` | Returns an immutable list of all 47 required filenames. |
| `missingFiles()` | Lists the missing resources. |
| `isAvailable()` | Returns `true` if all required resources are present. |
| `openReader(String)` | Opens a UTF-8 `BufferedReader`. The caller must close it. |
| `forEachCsvLine(Consumer)` | Visits each physical line of every CSV file in order. |
| `extractTo(Path)` | Copies the original bytes without overwriting existing files. |
| `load(DictionaryLoader<T>)` | Extracts the files temporarily and passes the directory and character encoding to the loader. |

`forEachCsvLine` reads physical lines without parsing CSV fields or joining multiline records. `isAvailable` and `missingFiles` check only for the presence of resources. They do not verify the contents or authenticity of the dictionary.

With `extractTo`, the caller manages the destination directory. An I/O error may leave some files in the directory.

`load` extracts the dictionary to a temporary directory and passes a `Path` and a `Charset` to the loader. It deletes the directory when the loader returns or throws an exception. Use this method only with loaders that read the entire dictionary into memory. If the loader needs the files later, use `extractTo` and keep the directory available.

## 5. Dictionary features and scope

For mecab-ko-dic, the list returned by `Morpheme.features()` uses the following zero-based indices.

| Index | Feature |
|---:|---|
| 0 | Part of speech (POS) |
| 1 | Semantic category |
| 2 | Whether the final syllable has a final consonant (jongseong) |
| 3 | Reading |
| 4 | Entry type |
| 5 | Part of speech of the first morpheme |
| 6 | Part of speech of the last morpheme |
| 7 | Expression (morpheme decomposition) |

Unlike IPADIC, mecab-ko-dic has no dedicated lemma field. Version 0.1.0.0 preserves the original dictionary features.

- The library does not further split inflected forms or compounds, or append `-다` to stems to produce dictionary forms.
- It does not map dictionary tags to Universal Part-of-Speech (UPOS) tags.
- A consistent approach to lemmas and POS tags across Korean and Japanese dictionaries remains an open design question.

## 6. Examples

The examples are in `src/test/java/nlp4j/dictionary/ko/mecabkodic/example/`.

| Class | Description |
|---|---|
| MecabKoDicReadExample | Reads the dictionary CSV files directly. |
| MecabKoDicExportExample | Extracts the original dictionary files. |
| OpenNlpLatticeTokenizerExample | Analyzes Korean text and prints dictionary features. |

In Eclipse, import the Maven project and choose **Run As > Java Application** on an example class. If you are running from source, first add the dictionary resources as described below.

## 7. Building from source (for developers)

Skip this section if you use the published JAR from Maven Central.

### Dictionary resources

Download and extract the upstream release archive `mecab-ko-dic-2.1.1-20180720.tar.gz`. The development repository ZIP containing `seed/`, `final/`, and `utils/` lacks the trained dictionary files needed here.

- [Upstream release](https://bitbucket.org/eunjeon/mecab-ko-dic/downloads/mecab-ko-dic-2.1.1-20180720.tar.gz)
- [Upstream download folder (Google Drive)](https://drive.google.com/drive/folders/1STH9WUG7_flOjFuGIKqnmebhSfQaHbzM)

Copy the following 47 files from the root of the extracted dictionary into the directory specified by `RESOURCE_PATH` in `MecabKoDic.java`, relative to `src/main/resources/`.

- All 40 CSV files
- `char.def`, `matrix.def`, `unk.def`, `dicrc`
- The original `AUTHORS`, `README`, and `COPYING` files

Check both `RESOURCE_PATH` and the resource configuration in `pom.xml` to determine the destination. The Java package name alone does not determine the resource path.

Preserve the original UTF-8 bytes, line endings, and filenames. Copy the files directly into the destination without adding another directory level or resaving them in an editor.

The library does not require `model.def`, `left-id.def`, `right-id.def`, the native MeCab build scripts, `tools/`, or the sample files in `user-dic/`.

### Build and test

Use Java 21 and Maven 3.9.x. Run the following command to build the project and run the tests.

```bash
mvn -Pwith-mecab-ko-dic clean verify
```

The `with-mecab-ko-dic` profile makes the integration tests fail if any required dictionary resources are missing. To install the JAR with the dictionary in your local Maven repository, run the following command.

```bash
mvn -Pwith-mecab-ko-dic clean install
```

The build produces `target/nlp4j-mecab-ko-dic-0.1.0.0.jar`. Inspect its contents with the following command.

```bash
jar tf target/nlp4j-mecab-ko-dic-0.1.0.0.jar
```

Verify that the JAR contains the dictionary files and `COPYING` before publishing it. Do not publish a JAR built without the dictionary as a dictionary bundle.

## 8. License and attribution

The Java code and the mecab-ko-dic dictionary data are each distributed under the Apache License 2.0. The original dictionary license and copyright notices are preserved. See `LICENSE`, `NOTICE`, and the upstream dictionary’s `COPYING` and `AUTHORS` files for details.

[Upstream project on Bitbucket — eunjeon/mecab-ko-dic](https://bitbucket.org/eunjeon/mecab-ko-dic/)

This project does not include the corpus used to train the upstream dictionary.

## 9. References

- [Apache OpenNLP 3.0 Developer Documentation](https://opennlp.apache.org/docs/3.0.0/manual/opennlp.html)
- [Apache OpenNLP CJK dictionary guide](https://github.com/apache/opennlp/blob/main/dev/README-mecab-dictionaries.md)
- [mecab-ko-dic upstream](https://bitbucket.org/eunjeon/mecab-ko-dic/)
- [Lindera mecab-ko-dic reference](https://github.com/lindera/mecab-ko-dic)
