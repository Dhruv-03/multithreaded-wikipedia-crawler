package org.wikicrawler.utility;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpUrlConnection {

    public static String sendGet(String urlstr) throws Exception{

        StringBuilder res = new StringBuilder();
        URL url = new URL(urlstr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestMethod("GET");
        // Add these headers
        conn.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/137.0 Safari/537.36"
        );

        conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");

        int responseCode = conn.getResponseCode();

        if(responseCode != HttpURLConnection.HTTP_OK){
            throw new RuntimeException(
                    "Failed to fetch page. HTTP Response Code: "
                            + responseCode);
        }

        try (BufferedReader rd =
                     new BufferedReader(
                             new InputStreamReader(
                                     conn.getInputStream()))) {

            String line;

            while ((line = rd.readLine()) != null) {
                res.append(line);
            }

        }
        conn.disconnect();
        return res.toString();

    }

    public static void main(String[] args) {
        try{
            System.out.println(sendGet("https://en.wikipedia.org/wiki/Albert_Einstein"));
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
}
