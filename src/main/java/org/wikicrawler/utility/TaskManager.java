package org.wikicrawler.utility;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class TaskManager {

    private final ExecutorService executorService;
    private final int threadCount;

    public TaskManager(int threadCount){

        this.threadCount = threadCount;

        executorService =
                Executors.newFixedThreadPool(threadCount);
    }

    public void addTask(Runnable runnable){

        executorService.submit(runnable);

    }

    public void waitTillQueueIsFreeAndAddTask(Runnable runnable){

        while(getQueueSize() >= threadCount){

            try{

                Thread.sleep(100);

            }

            catch (InterruptedException e){

                e.printStackTrace();

            }

        }

        addTask(runnable);

    }

    private int getQueueSize(){

        ThreadPoolExecutor executor =
                (ThreadPoolExecutor) executorService;

        return executor.getQueue().size();

    }

    public void shutdown(){

        executorService.shutdown();

    }

    public void awaitCompletion(){

        try{

            executorService.awaitTermination(
                    Long.MAX_VALUE,
                    TimeUnit.NANOSECONDS);

        }

        catch (InterruptedException e){

            e.printStackTrace();

        }

    }

}