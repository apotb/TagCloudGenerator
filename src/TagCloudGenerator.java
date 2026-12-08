import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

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
    private static Map<String, Integer> createWordMap(String inputPath)
            throws IOException {
        Map<String, Integer> words = new HashMap<>();
        String separators = " \t\n\r,-.!?[];:/()";

        try (BufferedReader reader = new BufferedReader(new FileReader(inputPath))) {
            String line;
            while ((line = reader.readLine()) != null) {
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
        }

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
            List<Map.Entry<String, Integer>> alphabeticalList) throws IOException {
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

        try (BufferedWriter bufferedWriter = new BufferedWriter(
                new FileWriter(outputPath));
                PrintWriter writer = new PrintWriter(bufferedWriter)) {

            String heading = "Top " + alphabeticalList.size() + " words in " + inputPath
                    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

            writer.println("<!DOCTYPE html>");
            writer.println("<html>");
            writer.println("<head>");
            writer.println("<title>" + heading + "</title>");
            writer.println("<link href=\"https://cse22x1.engineering.osu.edu/2231/"
                    + "assignments/projects/tag-cloud-generator/data/tagcloud.css\""
                    + " rel=\"stylesheet\" type=\"text/css\">");
            writer.println("<link href=\"tagcloud.css\" rel=\"stylesheet\""
                    + " type=\"text/css\">");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<h2>" + heading + "</h2>");
            writer.println("<hr>");
            writer.println("<div class=\"cdiv\">");
            writer.println("<p class=\"cbox\">");
            final int minFont = 11;
            final int maxFont = 48;

            while (alphabeticalList.size() > 0) {
                Map.Entry<String, Integer> pair = alphabeticalList.removeFirst();
                int count = pair.getValue();
                int font = minFont;

                if (max > min) {
                    font += (int) ((long) (count - min) * (maxFont - minFont)
                            / (max - min));
                }

                String word = pair.getKey().replace("&", "&amp;").replace("<", "&lt;")
                        .replace(">", "&gt;");
                writer.println("<span class=\"f" + font + "\" title=\"count: " + count
                        + "\">" + word + "</span>");
            }

            writer.println("</p>");
            writer.println("</div>");
            writer.println("</body>");
            writer.println("</html>");

            writer.flush();
            if (writer.checkError()) {
                throw new IOException("Error writing HTML file");
            }
        }
    }

    /**
     * Main method.
     *
     * @param args
     *            the command line arguments
     * @throws IOException
     */
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.print("Input a file: ");
        String inputPath = in.nextLine();

        System.out.print("Input the desired output file: ");
        String outputPath = in.nextLine();

        int words = 0;
        while (words <= 0) {
            System.out.print("Input number of words in tag cloud: ");
            String input = in.nextLine();

            try {
                words = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a positive integer.");
                continue;
            }

            if (words <= 0) {
                System.out.println("Please enter a positive integer.");
            }
        }

        try {
            Map<String, Integer> wordMap = createWordMap(inputPath);
            List<Map.Entry<String, Integer>> countList = createCountList(wordMap);
            List<Map.Entry<String, Integer>> alphabeticalList = createAlphabeticalList(
                    countList, words);

            generateHTML(outputPath, inputPath, alphabeticalList);
        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        }

        in.close();
    }

}
