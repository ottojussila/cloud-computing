package fi.vamk.cloudcomputing.group3.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javafx.scene.image.Image;
import org.springframework.web.client.RestClient;

import fi.vamk.cloudcomputing.group3.client.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final RestClient restClient = RestClient.builder().baseUrl(System.getProperty("companybrain.api.url","http://localhost:8080")).build();

    @Override
    public void start(Stage stage) throws IOException {
        Scene scene = new Scene(new MainView(executor, restClient), 1280, 720);

        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm());

        try (InputStream inputStream = getClass().getResourceAsStream("/fire.png")) {
            if (inputStream != null) {
                Image image = new Image(inputStream);
                stage.getIcons().add(image);
            }
        }

        stage.setTitle("Ember Island Company Brain");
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
