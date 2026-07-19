package org.wikicrawler.metrics;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class CrawlerMetrics {

    private static AtomicInteger successCount =
            new AtomicInteger(0);

    private static AtomicInteger failureCount =
            new AtomicInteger(0);

    private static AtomicLong totalResponseTime =
            new AtomicLong(0);

    private static AtomicLong minResponseTime =
            new AtomicLong(Long.MAX_VALUE);

    private static AtomicLong maxResponseTime =
            new AtomicLong(0);

    public static void recordSuccess(long responseTime){

        successCount.incrementAndGet();

        totalResponseTime.addAndGet(responseTime);

        updateMin(responseTime);

        updateMax(responseTime);
    }

    public static void recordFailure(){

        failureCount.incrementAndGet();

    }

    private static void updateMin(long responseTime){

        while(true){

            long current = minResponseTime.get();

            if(responseTime >= current)
                break;

            if(minResponseTime.compareAndSet(current,responseTime))
                break;

        }

    }

    private static void updateMax(long responseTime){

        while(true){

            long current = maxResponseTime.get();

            if(responseTime <= current)
                break;

            if(maxResponseTime.compareAndSet(current,responseTime))
                break;

        }

    }

    public static int getSuccess(){

        return successCount.get();

    }

    public static int getFailure(){

        return failureCount.get();

    }

    public static long getAverageResponseTime(){

        if(successCount.get()==0)
            return 0;

        return totalResponseTime.get()/successCount.get();

    }

    public static long getMinResponseTime(){

        return minResponseTime.get();

    }

    public static long getMaxResponseTime(){

        return maxResponseTime.get();

    }

}