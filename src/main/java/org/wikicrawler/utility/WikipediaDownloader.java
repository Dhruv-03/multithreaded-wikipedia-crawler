package org.wikicrawler.utility;

import org.jooq.util.derby.sys.Sys;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.wikicrawler.database.DatabaseManager;
import org.wikicrawler.metrics.CrawlerMetrics;
import org.wikicrawler.model.WikipediaArticle;

import java.sql.SQLException;
import java.time.LocalDateTime;


public class WikipediaDownloader implements Runnable {

    private String keyword;

    public WikipediaDownloader(String keyword){
        this.keyword = keyword;
    }

    public void run(){
        if(this.keyword==null || this.keyword.isEmpty()) return;


        //1. Clean the input keyword
        this.keyword = this.keyword.trim().replaceAll("[ ]+", "_");

        //2. Get the url
        String url = "https://en.wikipedia.org/wiki/"+this.keyword;

        //3. request to wikipedia
        long start = System.currentTimeMillis();

        //retry mechanism
        String response = "";

        int retries = 3;

        while(retries > 0){

            try{

                response =
                        HttpUrlConnection.sendGet(url);

                break;

            }

            catch(Exception e){

                retries--;

                if(retries == 0){

                    CrawlerMetrics.recordFailure();

                    System.out.println(
                            Thread.currentThread().getName()
                                    + " FAILED : "
                                    + keyword
                    );
                    return;
                }

                try{

                    Thread.sleep(500);

                }

                catch(Exception ignored){}

            }

        }

        long end = System.currentTimeMillis();
        long responseTime = end - start;

        String summary = "";

        Document doc = Jsoup.parse(response);
        Element titleElement = doc.selectFirst(".mw-page-title-main");
        String title = "";

        if(titleElement != null){
            title = titleElement.text();
        }
        Element content = (doc.selectFirst("div.mw-content-ltr"));
        if(content != null){
            Elements paragraphs = content.select("p");
            for(Element p : paragraphs){
                if (!p.text().trim().isEmpty()){
                    summary = p.text();
                    break;
                }
            }
        }



//        String imageUrl = (doc.selectFirst(".infobox-image a img").attr("src"));

        Element imageElement =
                doc.selectFirst(".infobox-image img");

        String imageUrl = "";

        if(imageElement != null){
            imageUrl = imageElement.attr("src");
        }

        WikipediaArticle article = new WikipediaArticle();
        article.setTitle(title);
        article.setSummary(summary);
        article.setImageUrl(imageUrl);
        article.setPageUrl(url);
        article.setResponseTime(responseTime);
        article.setCrawlTime(LocalDateTime.now());

        try {
            DatabaseManager.saveArticle(article);
            CrawlerMetrics.recordSuccess(responseTime);

            System.out.println(
                    Thread.currentThread().getName()+" Finished "+title+" ("+responseTime+" ms)"
            );
        } catch (Exception e) {
            CrawlerMetrics.recordFailure();

            System.out.println(
                    Thread.currentThread().getName()+" FAILED : "+keyword + " -> "+ e.getMessage());
        }


    }

}
