package readability;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws FileNotFoundException {
        String fileName = args[0];

        StringBuilder fullText = new StringBuilder();

        try {
            Scanner scanner = new Scanner(new File(fileName));
            while (scanner.hasNextLine()) {
                fullText.append(scanner.nextLine()).append(" ");
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        String fullTextString = fullText.toString();

        String[] sentences = fullTextString.split("[.!?]\\s*");

        int numOfSentences = sentences.length;
        int numOfWords = 0;
        int numOfCharacters = fullTextString.replaceAll("\\s+", "").length();
        int numOfSyllables = 0;
        int numOfPolysyllables = 0;

        for (String sentence : sentences) {
            String[] words = sentence.split("\\s+");
            numOfWords += words.length;
            for (String word : words) {
                int numOfVowels = getNumOfVowels(word);
                numOfSyllables += numOfVowels;
                if (numOfVowels > 2) numOfPolysyllables++;
            }
        }

        double L = numOfCharacters / 100.0;
        double S = numOfSentences / 100.0;

        double ARI = 4.71 * ((double) numOfCharacters / numOfWords) + 0.5 * ((double) numOfWords / numOfSentences) - 21.43;
        double FK = 0.39 * ((double) numOfWords / numOfSentences) + 11.8 * ((double) numOfSyllables / numOfWords) - 15.59;
        double SMOG = 1.043 * Math.sqrt(numOfPolysyllables * ((double) 30 / numOfSentences)) + 3.1291;
        double CL = 0.0588 * L - 0.296 * S - 15.8;

        double ARIage = Math.ceil(ARI)+ 4;
        double FKage = Math.ceil(FK)+ 4;
        double SMOGage = Math.ceil(SMOG)+ 4;
        double CLage = Math.ceil(CL)+ 4;
        double averageAge = (ARIage + FKage + SMOGage + CLage) / 4;

        System.out.println("Words: " + numOfWords);
        System.out.println("Sentences: " + numOfSentences);
        System.out.println("Characters: " + numOfCharacters);
        System.out.println("Syllables: " + numOfSyllables);
        System.out.println("Polysyllables: " + numOfPolysyllables);

        System.out.print("Enter the score you want to calculate (ARI, FK, SMOG, CL, all): ");
        Scanner scanner = new Scanner(System.in);
        String option = scanner.next();
        System.out.println();

        String ARImsg = "Automated Readability Index";
        String FKmsg = "Flesch–Kincaid readability tests";
        String SMOGmsg = "Simple Measure of Gobbledygook";
        String CLmsg = "Coleman–Liau index";

        if (option.equals("all")) option = "ARI FK SMOG CL";

        for (String o : option.split("\\s+")) {
            switch (o) {
                case "ARI" -> System.out.println(ARImsg + ": " + (Math.round(ARI * 100.0) / 100.0) + " (about " + ARIage + "-year-olds).");
                case "FK" -> System.out.println(FKmsg + ": " + (Math.round(FK * 100.0) / 100.0) + " (about " + FKage + "-year-olds).");
                case "SMOG" -> System.out.println(SMOGmsg + ": " + (Math.round(SMOG * 100.0) / 100.0) + " (about " + SMOGage + "-year-olds).");
                case "CL" -> System.out.println(CLmsg + ": " + (Math.round(CL * 100.0) / 100.0) + " (about " + CLage + "-year-olds).");
            }
        }
        System.out.println("This text should be understood in average by " + (Math.round(averageAge * 100.0) / 100.0) + "-year-olds.");
    }

    private static int getNumOfVowels(String word) {
        int numOfVowels = 0;
        boolean lastCharWasVowel = false;
        for (char c : word.toLowerCase().toCharArray()) {
            if (c =='a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y') {
                if (!lastCharWasVowel) numOfVowels++;
                lastCharWasVowel = true;
            } else lastCharWasVowel = false;
        }
        if (word.endsWith("e") || word.endsWith("E")) numOfVowels--;
        if (numOfVowels == 0) numOfVowels = 1;
        return numOfVowels;
    }
}
