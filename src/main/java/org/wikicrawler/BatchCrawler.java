package org.wikicrawler;

import org.wikicrawler.metrics.CrawlerMetrics;
import org.wikicrawler.utility.FileUtility;
import org.wikicrawler.utility.TaskManager;
import org.wikicrawler.utility.WikipediaDownloader;

import java.util.List;

public class BatchCrawler {

    public static void main(String[] args){

        int THREAD_COUNT = 20;

        List<String> keywords =
                FileUtility.readFile(
                        "dataset/keywords1000.txt"
                );

        System.out.println(
                "Keywords Loaded : "
                        + keywords.size());

        TaskManager taskManager =
                new TaskManager(THREAD_COUNT);

        long start =
                System.currentTimeMillis();

        for(String keyword : keywords){

            taskManager.addTask(
                    new WikipediaDownloader(keyword)
            );

        }

        taskManager.shutdown();

        taskManager.awaitCompletion();

        long end =
                System.currentTimeMillis();

        long totalTime = end-start;

        double throughput = CrawlerMetrics.getSuccess()/(totalTime/1000.0);

        int totalPages = CrawlerMetrics.getSuccess() + CrawlerMetrics.getFailure();

        double successRate = (totalPages==0) ? 0 : 100.0 * CrawlerMetrics.getSuccess()/totalPages;
        System.out.println();

        System.out.println(
                "Finished Crawling "
                        + keywords.size()
                        + " pages");

        System.out.println(
                "Total Time : "
                        + (end-start)
                        + " ms");


        System.out.println();

        System.out.println("===================================");

        System.out.println("CRAWLER BENCHMARK");

        System.out.println("===================================");

        System.out.println("Threads : " + THREAD_COUNT);

        System.out.println("Keywords : " + keywords.size());

        System.out.println("Success : " + CrawlerMetrics.getSuccess());

        System.out.println("Failed : " + CrawlerMetrics.getFailure());

        System.out.println("Average Response : " + CrawlerMetrics.getAverageResponseTime() + " ms");

        System.out.println("Minimum Response : " + CrawlerMetrics.getMinResponseTime() + " ms");

        System.out.println("Maximum Response : " + CrawlerMetrics.getMaxResponseTime() + " ms");

        System.out.println("Total Crawl Time : " + totalTime + " ms");

        System.out.println("Throughput : "+String.format("%.2f",throughput)+" pages/sec");

        System.out.println("Success Rate : " + String.format("%.2f",successRate) + "%");

        System.out.println("===================================");

    }



}