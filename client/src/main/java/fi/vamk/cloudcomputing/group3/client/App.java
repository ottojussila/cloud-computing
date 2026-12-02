package fi.vamk.cloudcomputing.group3.client;

import fi.vamk.cloudcomputing.group3.client.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.web.client.RestClient;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class App extends Application {
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final RestClient restClient = RestClient.builder().baseUrl("https://jsonplaceholder.typicode.com").build();

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new MainView(executor, restClient), 640, 480);

        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        executor.close();
    }

    static void main() {
        launch();
    }
}
