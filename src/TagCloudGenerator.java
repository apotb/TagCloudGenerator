import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import components.simplereader.SimpleReader;
import components.simplereader.SimpleReader1L;
import components.simplewriter.SimpleWriter;
import components.simplewriter.SimpleWriter1L;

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
        Map<String, Integer> words = new HashMap<>();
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
                        if (words.containsKey(word)) {
                            int count = words.get(word);
                            words.replace(word, count + 1);
                        } else {
                            words.put(word, 1);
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
            implements Comparator<Map.Entry<String, Integer>> {
        @Override
        public int compare(Map.Entry<String, Integer> p1, Map.Entry<String, Integer> p2) {
            return p2.getValue().compareTo(p1.getValue());
        }
    }

    /**
     * Compares word-count pairs alphabetically by word.
     */
    private static final class AlphabeticalComparator
            implements Comparator<Map.Entry<String, Integer>> {
        @Override
        public int compare(Map.Entry<String, Integer> p1, Map.Entry<String, Integer> p2) {
            return p1.getKey().compareTo(p2.getKey());
        }
    }

    /**
     * Creates a sorted list containing the word-count pairs from the map,
     * ordered by decreasing word count.
     *
     * @param wordMap
     *            the map of words and their occurrence counts
     * @return a sorted list containing the word-count pairs
     */
    private static List<Map.Entry<String, Integer>> createCountList(
            Map<String, Integer> wordMap) {

        List<Map.Entry<String, Integer>> list = new ArrayList<>();
        for (Map.Entry<String, Integer> pair : wordMap.entrySet()) {
            list.add(pair);
        }
        list.sort(new CountComparator());
        return list;
    }

    /**
     * Creates a sorted list containing the most frequent words, ordered
     * alphabetically.
     *
     * @param countList
     *            the sorting machine ordered by decreasing word count
     * @param numberOfWords
     *            the number of words to include
     * @return a sorted list ordered alphabetically
     */
    private static List<Map.Entry<String, Integer>> createAlphabeticalList(
            List<Map.Entry<String, Integer>> countList, int numberOfWords) {

        List<Map.Entry<String, Integer>> alphabeticalList = new ArrayList<>();
        for (int i = 0; i < numberOfWords && countList.size() > 0; i++) {
            Map.Entry<String, Integer> pair = countList.removeFirst();
            alphabeticalList.add(pair);
        }
        alphabeticalList.sort(new AlphabeticalComparator());
        return alphabeticalList;
    }

    /**
     * Generates an HTML tag cloud containing the most frequent words.
     *
     * @param outputPath
     *            the path of the output HTML file
     * @param inputPath
     *            the path of the input text file
     * @param alphabeticalList
     *            the sorting machine containing the selected words
     */
    private static void generateHTML(String outputPath, String inputPath,
            List<Map.Entry<String, Integer>> alphabeticalList) {
        int min = Integer.MAX_VALUE;
        int max = 0;

        for (Map.Entry<String, Integer> pair : alphabeticalList) {
            int count = pair.getValue();

            if (count < min) {
                min = count;
            }
            if (count > max) {
                max = count;
            }
        }
        SimpleWriter fileOut = new SimpleWriter1L(outputPath);

        String heading = "Top " + alphabeticalList.size() + " words in " + inputPath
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

        while (alphabeticalList.size() > 0) {
            Map.Entry<String, Integer> pair = alphabeticalList.removeFirst();
            int count = pair.getValue();
            int font = minFont;

            if (max > min) {
                font += (int) ((long) (count - min) * (maxFont - minFont) / (max - min));
            }

            String word = pair.getKey().replace("&", "&amp;").replace("<", "&lt;")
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
        List<Map.Entry<String, Integer>> countList = createCountList(wordMap);
        List<Map.Entry<String, Integer>> alphabeticalList = createAlphabeticalList(
                countList, words);

        generateHTML(outputPath, inputPath, alphabeticalList);

        in.close();
        out.close();
    }

}
