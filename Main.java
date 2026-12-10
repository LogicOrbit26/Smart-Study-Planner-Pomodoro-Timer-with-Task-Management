import backend.services.AnalyticsService;
import backend.services.Server;
import backend.services.TaskService;

public class Main {

    public static void main(String[] args) {

        TaskService taskService = new TaskService();

        AnalyticsService analyticsService = new AnalyticsService();

        Server.startServer(
                taskService,
                analyticsService);
    }
}