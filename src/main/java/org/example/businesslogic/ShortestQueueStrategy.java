package org.example.businesslogic;

import org.example.model.Server;
import org.example.model.Task;

import java.util.List;

public class ShortestQueueStrategy implements Strategy {
    @Override
    public void addTask(List<Server> servers, Task t) {
        if (servers == null || servers.isEmpty()) {
            throw new IllegalArgumentException("Servers list must not be empty.");
        }

        Server minServer = servers.get(0);
        for (Server s : servers) {
            if (s.getTasks().length < minServer.getTasks().length) {
                minServer = s;
            }
        }
        minServer.addTask(t);
    }
}

