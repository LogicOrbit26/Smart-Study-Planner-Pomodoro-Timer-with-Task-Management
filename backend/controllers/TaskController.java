package backend.controllers;

import backend.services.TaskService;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import models.StudyTask;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class TaskController implements HttpHandler {

    private final TaskService taskService;
    private final Gson gson;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();

        exchange.getResponseHeaders().add(
                "Content-Type",
                "application/json");

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin",
                "*");

        switch (method) {

            case "GET":
                handleGet(exchange);
                break;

            case "POST":
                handlePost(exchange);
                break;

            case "DELETE":
                handleDelete(exchange);
                break;

            default:
                exchange.sendResponseHeaders(
                        405,
                        -1);
        }
    }

    private void handleGet(
            HttpExchange exchange)
            throws IOException {

        String response = gson.toJson(
                taskService.getAllTasks());

        exchange.sendResponseHeaders(
                200,
                response.getBytes().length);

        exchange.getResponseBody()
                .write(response.getBytes());

        exchange.close();
    }

    private void handlePost(
            HttpExchange exchange)
            throws IOException {

        InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8);

        StudyTask task = gson.fromJson(
                reader,
                StudyTask.class);

        taskService.addTask(task);

        String response = "{\"message\":\"Task added\"}";

        exchange.sendResponseHeaders(
                201,
                response.getBytes().length);

        exchange.getResponseBody()
                .write(response.getBytes());

        exchange.close();
    }

    private void handleDelete(
            HttpExchange exchange)
            throws IOException {

        String query = exchange.getRequestURI()
                .getQuery();

        if (query == null ||
                !query.startsWith("id=")) {

            exchange.sendResponseHeaders(
                    400,
                    -1);

            return;
        }

        int id = Integer.parseInt(
                query.substring(3));

        taskService.deleteTask(id);

        String response = "{\"message\":\"Task deleted\"}";

        exchange.sendResponseHeaders(
                200,
                response.getBytes().length);

        exchange.getResponseBody()
                .write(response.getBytes());

        exchange.close();
    }
}