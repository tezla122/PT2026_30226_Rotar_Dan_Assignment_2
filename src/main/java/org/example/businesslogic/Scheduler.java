package org.example.businesslogic;

import org.example.model.Server;
import org.example.model.Task;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private final List<Server> servers;
    private Strategy strategy;
    private int totalWaitTime = 0;
    private SelectionPolicy selectionPolicy = SelectionPolicy.SHORTEST_TIME;

    // These are part of the design scheme; not strictly needed by current implementation.
    private final int maxNoServers;
    private final int maxTasksPerServer;

    public Scheduler(int numberOfQueues) {
        this(numberOfQueues, Integer.MAX_VALUE, Integer.MAX_VALUE, SelectionPolicy.SHORTEST_TIME);
    }

    public Scheduler(int numberOfQueues, int maxNoServers, int maxTasksPerServer, SelectionPolicy selectionPolicy) {
        this.maxNoServers = maxNoServers;
        this.maxTasksPerServer = maxTasksPerServer;

        this.servers = new ArrayList<>();
        for (int i = 0; i < numberOfQueues; i++) {
            Server server = new Server();
            servers.add(server);
            new Thread(server).start();
        }
        changeStrategy(selectionPolicy);
    }

    public void changeStrategy(SelectionPolicy selectionPolicy) {
        if (selectionPolicy == null) {
            selectionPolicy = SelectionPolicy.SHORTEST_TIME;
        }
        this.selectionPolicy = selectionPolicy;
        this.strategy = switch (selectionPolicy) {
            case SHORTEST_QUEUE -> new ShortestQueueStrategy();
            case SHORTEST_TIME -> new ShortestTimeStrategy();
        };
    }

    public void dispatchTask(Task t) {
        Server chosen = chooseServerForStats();
        totalWaitTime += chosen.getWaitingPeriod().get();
        strategy.addTask(servers, t);
    }

    private Server chooseServerForStats() {
        if (servers.isEmpty()) {
            throw new IllegalStateException("No servers configured.");
        }

        if (selectionPolicy == SelectionPolicy.SHORTEST_QUEUE) {
            Server minServer = servers.get(0);
            for (Server s : servers) {
                if (s.getTasks().length < minServer.getTasks().length) {
                    minServer = s;
                }
            }
            return minServer;
        }

        Server minServer = servers.get(0);
        for (Server s : servers) {
            if (s.getWaitingPeriod().get() < minServer.getWaitingPeriod().get()) {
                minServer = s;
            }
        }
        return minServer;
    }

    public List<Server> getServers() {
        return servers;
    }

    public int getTotalWaitTime() {
        return totalWaitTime;
    }

    public int getTotalClientsInQueues() {
        int total = 0;
        for (Server s : servers) {
            total += s.getTasks().length;
        }
        return total;
    }

    public void stopAllServers() {
        for (Server s : servers) {
            s.stop();
        }
    }

    public int getMaxNoServers() {
        return maxNoServers;
    }

    public int getMaxTasksPerServer() {
        return maxTasksPerServer;
    }
}

