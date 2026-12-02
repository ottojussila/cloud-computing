package fi.vamk.cloudcomputing.group3.client.view;

import fi.vamk.cloudcomputing.group3.client.model.TestModel;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class FirstPage extends BorderPane {
    private final Future<?> future;
    private boolean active = true;

    public FirstPage(ExecutorService executor, RestClient restClient) {

        future = executor.submit(() -> {
            try {
                TestModel response = restClient.get()
                        .uri("/posts/{id}", new Random().nextInt(100) + 1)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(TestModel.class);

                if (new Random().nextBoolean()) {
                    throw new RuntimeException("Simulated error");
                }

                if (response == null) {
                    return;
                }

                Platform.runLater(() -> {
                    if (active) {
                        VBox vBox = new VBox();
                        Label id = new Label("ID: " + response.getId());
                        Label userId = new Label("User ID: " + response.getUserId());
                        Label title = new Label("Title: " + response.getTitle());
                        Label body = new Label("Body: " + response.getBody());

                        vBox.getChildren().addAll(id, userId, title, body);

                        setCenter(vBox);
                    }
                });
            } catch (RuntimeException e) {
                Platform.runLater(() -> {
                    if (active) {
                        setCenter(new Label("Request failed"));
                    }
                });
            }
        });
    }

    public void deactivate() {
        active = false;

        if (future != null) {
            future.cancel(true);
        }
    }


}
