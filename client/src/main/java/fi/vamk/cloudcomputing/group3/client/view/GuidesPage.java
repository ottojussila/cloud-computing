package fi.vamk.cloudcomputing.group3.client.view;

import com.vladsch.flexmark.ext.yaml.front.matter.YamlFrontMatterExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Node;
import com.vladsch.flexmark.util.data.MutableDataSet;
import fi.vamk.cloudcomputing.group3.client.model.SupportGuide;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

public class GuidesPage extends BorderPane {

    private static final MutableDataSet PARSER_OPTIONS =
            new MutableDataSet().set(Parser.EXTENSIONS, List.of(YamlFrontMatterExtension.create()));
    private static final Parser PARSER = Parser.builder(PARSER_OPTIONS).build();
    private static final MutableDataSet HTML_RENDERER_OPTIONS =
            new MutableDataSet().set(HtmlRenderer.DO_NOT_RENDER_LINKS, true);
    private static final HtmlRenderer HTML_RENDERER = HtmlRenderer.builder(HTML_RENDERER_OPTIONS).build();
    private static final String GUIDE_TEMPLATE;

    static {
        try (InputStream inputStream = Objects.requireNonNull(GuidesPage.class.getResourceAsStream("/guide-template.html"))) {
            GUIDE_TEMPLATE = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private final ExecutorService executorService;
    private final RestClient restClient;
    private final ObservableList<SupportGuide> supportGuides = FXCollections.observableArrayList();
    private final ListView<SupportGuide> supportGuideListView = new ListView<>(supportGuides);
    private final WebView webView = new WebView();
    private final TextField searchField = new TextField();
    private final StringProperty resultProperty = new SimpleStringProperty("");
    private final BooleanProperty canSearchProperty = new SimpleBooleanProperty(true);

    public GuidesPage(ExecutorService executorService, RestClient restClient) {
        this.executorService = executorService;
        this.restClient = restClient;

        Label title = new Label("Support guides");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        searchField.setPromptText("Search term");

        Button searchButton = new Button("Search");
        searchButton.setOnAction(_ -> getSupportGuides(searchField.getText()));
        searchButton.disableProperty().bind(canSearchProperty.not());

        HBox searchBar = new HBox(10, searchField, searchButton);

        Label resultLabel = new Label();
        resultLabel.textProperty().bind(resultProperty);


        supportGuideListView.setMinHeight(100);
        supportGuideListView.setMaxHeight(100);
        supportGuideListView.setCellFactory(_ -> new GuideCell());
        supportGuideListView.getSelectionModel()
                .selectedItemProperty()
                .addListener((_, _, newValue) -> {
                    if (newValue != null && newValue.markdownContent() != null) {
                        Node node = PARSER.parse(newValue.markdownContent());
                        String html = HTML_RENDERER.render(node);
                        webView.getEngine().loadContent(GUIDE_TEMPLATE.replace("CONTENT", html));
                    }  else {
                        webView.getEngine().load("about:blank");
                    }
                });

        VBox.setVgrow(webView, Priority.ALWAYS);
        webView.setContextMenuEnabled(false);

        VBox content = new VBox(15, title, searchBar, resultLabel, supportGuideListView, webView);

        content.setPadding(new Insets(20));

        setCenter(content);

        getSupportGuides("");
    }

    private void getSupportGuides(String searchTerm) {
        canSearchProperty.set(false);

        Task<List<SupportGuide>> task = new Task<>() {
            @Override
            protected List<SupportGuide> call() {
                return restClient.get()
                        .uri("/api/guides?q={searchTerm}", searchTerm)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(new ParameterizedTypeReference<>() {
                        });
            }
        };

        task.setOnSucceeded(_ -> {
            List<SupportGuide> guides = task.getValue();

            if (guides != null) {
                if (guides.size() == 1) {
                    resultProperty.setValue("Found 1 guide");
                } else {
                    resultProperty.setValue(String.format("Found %d guides", guides.size()));
                }
            }

            supportGuideListView.getSelectionModel().clearSelection();
            supportGuides.setAll(guides);
            canSearchProperty.set(true);
        });

        task.setOnFailed(_ -> {
            resultProperty.setValue("Error! Cannot get support guides");
            canSearchProperty.set(true);
        });

        resultProperty.setValue("Searching..");

        executorService.execute(task);
    }

    private static class GuideCell extends ListCell<SupportGuide> {

        @Override
        protected void updateItem(SupportGuide item, boolean empty) {
            super.updateItem(item, empty);

            String text = item == null ? "" : item.title();

            setText(text);
        }
    }
}
