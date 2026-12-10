package backend.services;

import backend.controllers.AnalyticsController;
import backend.controllers.TaskController;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

public class Server {

    public static void startServer(
            TaskService taskService,
            AnalyticsService analyticsService) {

        try {

            HttpServer server = HttpServer.create(
                    new InetSocketAddress(8080),
                    0);

            server.createContext(
                    "/tasks",
                    new TaskController(taskService));

            server.createContext(
                    "/analytics",
                    new AnalyticsController(
                            analyticsService,
                            taskService,
                            sessionService));

            server.setExecutor(null);

            server.start();

            System.out.println(
                    "Server started on http://localhost:8080");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}