package org.wikicrawler.utility;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class FileUtility {
    public static boolean createFile(String fileNameWithPath) {
        File file = new File(fileNameWithPath);
        boolean fileCreated = false;
        try {
            fileCreated = file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return fileCreated;
    }

    public static ArrayList<String> readFile(String filename) {
        File file = new File(filename);
        Scanner scanner = null;
        ArrayList<String> data = new ArrayList<String>();
        try {
            scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                data.add(line);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
        return data;
    }

    public static void writeFile(String filename, String content) {
        File file = new File(filename);
        try (
                FileWriter fw = new FileWriter(file.getAbsoluteFile());
                BufferedWriter bw = new BufferedWriter(fw)
        ) {
            bw.write(content);
            bw.newLine();
        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    public static void appendToFile(String filename, String content) {
        File file = new File(filename);

        try (
                FileWriter fw = new FileWriter(file.getAbsoluteFile(), true);
                BufferedWriter bw = new BufferedWriter(fw)
        ) {
            bw.append(content);
            bw.newLine();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String deleteFile(String filename){
        File file = new File(filename);
        boolean result = file.delete();
        return result?"File Deleted successfully!":"Some error Occurred!!";
    }




}
