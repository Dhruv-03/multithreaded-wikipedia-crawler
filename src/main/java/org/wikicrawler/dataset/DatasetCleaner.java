package org.wikicrawler.dataset;



import org.wikicrawler.utility.FileUtility;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.*;

public class DatasetCleaner {
    private final String dumpFile;

    private final String blockedWordsFile;

    public DatasetCleaner(String dumpFile, String blockedWordsFile) {
        this.dumpFile = dumpFile;
        this.blockedWordsFile = blockedWordsFile;
    }

    private Set<String> loadBlockedWords() {

        Set<String> blocked = new HashSet<>();

        try (BufferedReader reader =
                     new BufferedReader(
                             new FileReader(blockedWordsFile))) {

            String word;

            while ((word = reader.readLine()) != null) {

                word = word.trim().toLowerCase();

                if (!word.isEmpty()) {
                    blocked.add(word);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return blocked;
    }



    public List<String> cleanTitles() {

        final int SAMPLE_SIZE = 5000;

        Set<String> blocked = loadBlockedWords();

        ArrayList<String> reservoir = new ArrayList<>(SAMPLE_SIZE);

        HashSet<String> seen = new HashSet<>();

        Random random = new Random();

        int processed = 0;

        int validTitles = 0;

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(dumpFile))) {

            String title;

            while ((title = reader.readLine()) != null) {

                processed++;

                if (processed % 100000 == 0) {

                    System.out.println(
                            "Processed : "
                                    + processed
                                    + " | Reservoir : "
                                    + reservoir.size());

                }

                title = title.trim();

                if (title.isEmpty())
                    continue;

                if (title.length() < 3)
                    continue;

                if (Character.isDigit(title.charAt(0)))
                    continue;

                if (title.contains("(disambiguation)"))
                    continue;

                if (title.startsWith("List of "))
                    continue;

                if (title.startsWith("Outline of "))
                    continue;

                if (title.startsWith("Timeline of "))
                    continue;

                String lower = title.toLowerCase();

                boolean reject = false;

                String[] words =
                        lower.split("[ _()\\-]+");

                for (String word : words) {

                    if (blocked.contains(word)) {

                        reject = true;

                        break;

                    }

                }

                if (reject)
                    continue;

                title = title.replace('_', ' ');

                if (!seen.add(title))
                    continue;

                validTitles++;

                //reservoir sampling algorithm

                if (reservoir.size() < SAMPLE_SIZE) {

                    reservoir.add(title);

                } else {

                    int randomIndex =
                            random.nextInt(validTitles);

                    if (randomIndex < SAMPLE_SIZE) {

                        reservoir.set(randomIndex, title);

                    }

                }

            }

        }

        catch (Exception e) {

            e.printStackTrace();

        }

        System.out.println();

        System.out.println("Processed : " + processed);

        System.out.println("Valid Titles : " + validTitles);

        System.out.println("Reservoir Size : " + reservoir.size());

        return reservoir;

    }

    private void saveDataset(List<String> list, int size, String filename){

        File file = new File(filename);

        if(file.exists())
            file.delete();

        for(int i=0;i<size && i<list.size();i++){

            FileUtility.appendToFile(
                    filename,
                    list.get(i));

        }

    }

    public void generateDatasets() {

        List<String> cleaned = cleanTitles();

        Collections.shuffle(cleaned);

        saveDataset(cleaned,
                100,
                "dataset/keywords100.txt");

        saveDataset(cleaned,
                1000,
                "dataset/keywords1000.txt");

        saveDataset(cleaned,
                5000,
                "dataset/keywords5000.txt");

        System.out.println("Datasets Generated Successfully.");

    }

    public static void main(String[] args) {

        DatasetCleaner cleaner =
                new DatasetCleaner(
                        "dataset/enwiki-latest-all-titles-in-ns0",
                        "dataset/blocked_keywords"
                );

        cleaner.generateDatasets();
    }
}
