import java.util.Comparator;

import components.map.Map;
import components.map.Map1L;
import components.simplereader.SimpleReader;
import components.simplereader.SimpleReader1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;
import components.sortingmachine.SortingMachine;
import components.sortingmachine.SortingMachine1L;

/**
 * Tag Cloud Generator.
 *
 * @author Andrew Pavel
 * @author Kaleb Agbobli
 *
 */
public final class TagCloudGenerator {

    /**
     * No argument constructor--private to prevent instantiation.
     */
    private TagCloudGenerator() {
    }

    /**
     * Reads the input file and counts the occurrences of each word, storing the
     * words and their counts in a map. Words are separated by the specified
     * separator characters.
     *
     * @param inputPath
     *            the path of the input file
     * @return a map containing each distinct word and its occurrence count
     * @requires inputPath is a valid path to an existing input file
     * @ensures the returned map contains all distinct words from the input file
     *          as keys, with their respective occurrence counts as values
     */
    private static Map<String, Integer> createWordMap(String inputPath) {
        Map<String, Integer> words = new Map1L<>();
        SimpleReader reader = new SimpleReader1L(inputPath);
        String separators = " \t\n\r,-.!?[];:/()";

        while (!reader.atEOS()) {
            String line = reader.nextLine();
            int start = 0;
            for (int i = 0; i <= line.length(); i++) {
                if (i == line.length() || Character.isWhitespace(line.charAt(i))
                        || separators.indexOf(line.charAt(i)) >= 0) {
                    if (start < i) {
                        String word = line.substring(start, i).toLowerCase();
                        if (words.hasKey(word)) {
                            int count = words.value(word);
                            words.replaceValue(word, count + 1);
                        } else {
                            words.add(word, 1);
                        }
                    }
                    start = i + 1;
                }
            }
        }

        reader.close();
        return words;
    }

    /**
     * Compares word-count pairs by decreasing word count.
     */
    private static final class CountComparator
            implements Comparator<Map.Pair<String, Integer>> {
        @Override
        public int compare(Map.Pair<String, Integer> p1, Map.Pair<String, Integer> p2) {
            return p2.value().compareTo(p1.value());
        }
    }

    /**
     * Compares word-count pairs alphabetically by word.
     */
    private static final class AlphabeticalComparator
            implements Comparator<Map.Pair<String, Integer>> {
        @Override
        public int compare(Map.Pair<String, Integer> p1, Map.Pair<String, Integer> p2) {
            return p1.key().compareTo(p2.key());
        }
    }

    /**
     * Creates a sorting machine containing the word-count pairs from the map,
     * ordered by decreasing word count.
     *
     * @param wordMap
     *            the map of words and their occurrence counts
     * @return a sorting machine containing the word-count pairs
     */
    private static SortingMachine<Map.Pair<String, Integer>> createCountSortingMachine(
            Map<String, Integer> wordMap) {

        SortingMachine<Map.Pair<String, Integer>> machine = new SortingMachine1L<>(
                new CountComparator());
        for (Map.Pair<String, Integer> pair : wordMap) {
            machine.add(pair);
        }
        machine.changeToExtractionMode();
        return machine;
    }

    /**
     * Creates a sorting machine containing the most frequent words, ordered
     * alphabetically.
     *
     * @param countMachine
     *            the sorting machine ordered by decreasing word count
     * @param numberOfWords
     *            the number of words to include
     * @return a sorting machine ordered alphabetically
     */
    private static SortingMachine<Map.Pair<String, Integer>> createAlphabeticalSortingMachine(
            SortingMachine<Map.Pair<String, Integer>> countMachine, int numberOfWords) {

        SortingMachine<Map.Pair<String, Integer>> alphabeticalMachine = new SortingMachine1L<>(
                new AlphabeticalComparator());
        for (int i = 0; i < numberOfWords && countMachine.size() > 0; i++) {
            Map.Pair<String, Integer> pair = countMachine.removeFirst();
            alphabeticalMachine.add(pair);
        }
        alphabeticalMachine.changeToExtractionMode();
        return alphabeticalMachine;
    }

    /**
     * Generates an HTML tag cloud containing the most frequent words.
     *
     * @param outputPath
     *            the path of the output HTML file
     * @param inputPath
     *            the path of the input text file
     * @param alphabeticalMachine
     *            the sorting machine containing the selected words
     */
    private static void generateHTML(String outputPath, String inputPath,
            SortingMachine<Map.Pair<String, Integer>> alphabeticalMachine) {
        int min = Integer.MAX_VALUE;
        int max = 0;

        for (Map.Pair<String, Integer> pair : alphabeticalMachine) {
            int count = pair.value();

            if (count < min) {
                min = count;
            }
            if (count > max) {
                max = count;
            }
        }
        SimpleWriter fileOut = new SimpleWriter1L(outputPath);

        String heading = "Top " + alphabeticalMachine.size() + " words in " + inputPath
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

        fileOut.println("<!DOCTYPE html>");
        fileOut.println("<html>");
        fileOut.println("<head>");
        fileOut.println("<title>" + heading + "</title>");
        fileOut.println("<link href=\"https://cse22x1.engineering.osu.edu/2231/"
                + "assignments/projects/tag-cloud-generator/data/tagcloud.css\""
                + " rel=\"stylesheet\" type=\"text/css\">");
        fileOut.println(
                "<link href=\"tagcloud.css\" rel=\"stylesheet\"" + " type=\"text/css\">");
        fileOut.println("</head>");
        fileOut.println("<body>");
        fileOut.println("<h2>" + heading + "</h2>");
        fileOut.println("<hr>");
        fileOut.println("<div class=\"cdiv\">");
        fileOut.println("<p class=\"cbox\">");
        final int minFont = 11;
        final int maxFont = 48;

        while (alphabeticalMachine.size() > 0) {
            Map.Pair<String, Integer> pair = alphabeticalMachine.removeFirst();
            int count = pair.value();
            int font = minFont;

            if (max > min) {
                font += (int) ((long) (count - min) * (maxFont - minFont) / (max - min));
            }

            String word = pair.key().replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;");
            fileOut.println("<span class=\"f" + font + "\" title=\"count: " + count
                    + "\">" + word + "</span>");
        }

        fileOut.println("</p>");
        fileOut.println("</div>");
        fileOut.println("</body>");
        fileOut.println("</html>");
        fileOut.close();
    }

    /**
     * Main method.
     *
     * @param args
     *            the command line arguments
     */
    public static void main(String[] args) {
        SimpleReader in = new SimpleReader1L();
        SimpleWriter out = new SimpleWriter1L();

        out.print("Input a file: ");
        String inputPath = in.nextLine();

        out.print("Input the desired output file: ");
        String outputPath = in.nextLine();

        int words = 0;
        while (words <= 0) {
            out.print("Input number of words in tag cloud: ");
            String input = in.nextLine();

            try {
                words = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                out.println("Please enter a positive integer.");
                continue;
            }

            if (words <= 0) {
                out.println("Please enter a positive integer.");
            }
        }

        Map<String, Integer> wordMap = createWordMap(inputPath);
        SortingMachine<Map.Pair<String, Integer>> countMachine = createCountSortingMachine(
                wordMap);
        SortingMachine<Map.Pair<String, Integer>> alphabeticalMachine = createAlphabeticalSortingMachine(
                countMachine, words);

        generateHTML(outputPath, inputPath, alphabeticalMachine);

        in.close();
        out.close();
    }

}
