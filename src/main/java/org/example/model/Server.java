package org.example.model;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {
    private final BlockingQueue<Task> tasks;
    private final AtomicInteger waitingPeriod;
    private volatile boolean running;

    public Server() {
        this.tasks = new LinkedBlockingQueue<>();
        this.waitingPeriod = new AtomicInteger(0);
        this.running = true;
    }

    public void addTask(Task newTask) {
        tasks.add(newTask);
        waitingPeriod.addAndGet(newTask.getServiceTime());
    }

    @Override
    public void run() {
        while (running) {
            try {
                Task currentTask = tasks.peek();
                if (currentTask != null) {
                    Thread.sleep(1000);
                    currentTask.decrementServiceTime();
                    waitingPeriod.decrementAndGet();
                    if (currentTask.getServiceTime() <= 0) {
                        tasks.take();
                    } else {
                        Thread.sleep(100);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    public Task[] getTasks() {
        return tasks.toArray(Task[]::new);
    }

    public AtomicInteger getWaitingPeriod() {
        return waitingPeriod;
    }

    public void stop() {
        this.running = false;
    }
}

