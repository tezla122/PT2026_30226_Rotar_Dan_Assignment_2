package org.example.businesslogic;

import org.example.gui.SimulationFrame;
import org.example.model.Server;
import org.example.model.Task;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class SimulationManager implements Runnable {
    private final int timeLimit;
    private final int numClients;
    private final int numServers;
    private final int minArrival;
    private final int maxArrival;
    private final int minService;
    private final int maxService;

    private final Scheduler scheduler;
    private List<Task> generatedTasks;
    private final SimulationFrame frame;
    private final SelectionPolicy selectionPolicy;

    public SimulationManager(
            SimulationFrame frame,
            int clients,
            int servers,
            int timeLimit,
            int minArr,
            int maxArr,
            int minServ,
            int maxServ,
            SelectionPolicy selectionPolicy
    ) {
        this.frame = frame;
        this.numClients = clients;
        this.numServers = servers;
        this.timeLimit = timeLimit;
        this.minArrival = minArr;
        this.maxArrival = maxArr;
        this.minService = minServ;
        this.maxService = maxServ;
        this.selectionPolicy = selectionPolicy == null ? SelectionPolicy.SHORTEST_TIME : selectionPolicy;

        this.scheduler = new Scheduler(numServers, Integer.MAX_VALUE, Integer.MAX_VALUE, this.selectionPolicy);
        generateRandomTasks();
    }

    private void generateRandomTasks() {
        generatedTasks = new ArrayList<>();
        Random rand = new Random();
        for (int i = 1; i <= numClients; i++) {
            int arrival = rand.nextInt(maxArrival - minArrival + 1) + minArrival;
            int service = rand.nextInt(maxService - minService + 1) + minService;
            generatedTasks.add(new Task(i, arrival, service));
        }
        Collections.sort(generatedTasks);
    }

    @Override
    public void run() {
        int currentTime = 0;
        int peakHour = 0;
        int maxClientsSimultaneously = 0;

        int totalServiceTime = generatedTasks.stream().mapToInt(Task::getServiceTime).sum();

        try (PrintWriter writer = new PrintWriter(new FileWriter("log.txt"))) {
            while (currentTime <= timeLimit) {
                Iterator<Task> it = generatedTasks.iterator();
                while (it.hasNext()) {
                    Task t = it.next();
                    if (t.getArrivalTime() == currentTime) {
                        scheduler.dispatchTask(t);
                        it.remove();
                    }
                }

                int currentActiveClients = scheduler.getTotalClientsInQueues();
                if (currentActiveClients > maxClientsSimultaneously) {
                    maxClientsSimultaneously = currentActiveClients;
                    peakHour = currentTime;
                }

                String logStep = buildLog(currentTime);
                writer.println(logStep);
                frame.updateLog(logStep);

                if (generatedTasks.isEmpty() && currentActiveClients == 0) {
                    break;
                }

                currentTime++;
                Thread.sleep(1000);
            }

            double avgWaitTime = (double) scheduler.getTotalWaitTime() / numClients;
            double avgServiceTime = (double) totalServiceTime / numClients;

            int hours = peakHour / 3600;
            int minutes = (peakHour % 3600) / 60;
            int seconds = peakHour % 60;
            String clockFormat = String.format("%02d:%02d:%02d", hours, minutes, seconds);

            String finalStats = String.format(
                    "\nAverage waiting time: %.2f\nAverage service time: %.2f\nPeak hour: %s\nSelection policy: %s",
                    avgWaitTime,
                    avgServiceTime,
                    clockFormat,
                    selectionPolicy
            );

            writer.println(finalStats);
            frame.updateLog(finalStats);

        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        } finally {
            scheduler.stopAllServers();
        }
    }

    private String buildLog(int time) {
        StringBuilder sb = new StringBuilder();
        sb.append("Time ").append(time).append("\nWaiting clients: ");
        for (Task t : generatedTasks) {
            sb.append(t).append(" ");
        }
        sb.append("\n");

        List<Server> servers = scheduler.getServers();
        for (int i = 0; i < servers.size(); i++) {
            sb.append("Queue ").append(i + 1).append(": ");
            Task[] tasks = servers.get(i).getTasks();
            if (tasks.length == 0) {
                sb.append("closed");
            } else {
                for (Task t : tasks) sb.append(t).append(" ");
            }
            sb.append("\n");
        }
        sb.append("----------------------------\n");
        return sb.toString();
    }
}

