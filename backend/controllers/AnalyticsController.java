package backend.controllers;

import backend.services.AnalyticsService;
import backend.services.SessionService;
import backend.services.TaskService;

import com.google.gson.Gson;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AnalyticsController implements HttpHandler {

    private final AnalyticsService analyticsService;
    private final TaskService taskService;
    private final SessionService sessionService;

    private final Gson gson = new Gson();

    public AnalyticsController(
            AnalyticsService analyticsService,
            TaskService taskService,
            SessionService sessionService) {

        this.analyticsService = analyticsService;
        this.taskService = taskService;
        this.sessionService = sessionService;
    }

    @Override
    public void handle(HttpExchange exchange)
            throws IOException {

        Map<String, Object> analytics = new HashMap<>();

        analytics.put(
                "totalPomodoros",
                analyticsService.calculateTotalPomodoros(
                        sessionService.getAllSessionLogs()));

        analytics.put(
                "completedTasks",
                analyticsService.calculateCompletedTasks(
                        taskService.getAllTasks()));

        analytics.put(
                "dailyFocusTime",
                analyticsService.calculateDailyFocusTime(
                        sessionService.getAllSessionLogs()));

        analytics.put(
                "weeklyFocusTime",
                analyticsService.calculateWeeklyFocusTime(
                        sessionService.getAllSessionLogs()));

        analytics.put(
                "studyStreak",
                analyticsService.calculateStudyStreak(
                        sessionService.getAllSessionLogs()));

        analytics.put(
                "completionPercentage",
                analyticsService.calculateCompletionPercentage(
                        taskService.getAllTasks()));

        analytics.put(
                "subjectWiseTime",
                analyticsService.calculateSubjectWiseTime(
                        sessionService.getAllSessionLogs()));

        String response = gson.toJson(analytics);

        exchange.getResponseHeaders().add(
                "Content-Type",
                "application/json");

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin",
                "*");

        exchange.sendResponseHeaders(
                200,
                response.getBytes().length);

        exchange.getResponseBody()
                .write(response.getBytes());

        exchange.close();
    }
}