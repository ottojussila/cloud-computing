package fi.vamk.cloudcomputing.group3.client.view;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import fi.vamk.cloudcomputing.group3.client.model.Laptop;
import fi.vamk.cloudcomputing.group3.client.model.LaptopDetailResponse;
import fi.vamk.cloudcomputing.group3.client.model.SupportTicket;
import fi.vamk.cloudcomputing.group3.client.service.LaptopService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DevicesPage extends BorderPane {

    public DevicesPage() {

        // Configure the backend connection
        RestClient restClient = RestClient.builder()
                .baseUrl(System.getProperty(
                        "companybrain.api.url",
                        "http://localhost:8080"
                ))
                .build();

        LaptopService laptopService = new LaptopService(restClient);

        // Page heading
        Label title = new Label("Devices");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label description = new Label("Find a laptop by its device ID.");

        // Search controls
        TextField searchField = new TextField();
        searchField.setPromptText("Enter device ID");

        Button searchButton = new Button("Search");

        HBox searchBar = new HBox(10, searchField, searchButton);

        Label resultLabel = new Label("Search for a device.");

        // Device information labels
        Label deviceId = new Label("-");
        Label customerId = new Label("-");
        Label customerName = new Label("-");
        Label manufacturer = new Label("-");
        Label model = new Label("-");
        Label serialNumber = new Label("-");
        Label operatingSystem = new Label("-");
        Label site = new Label("-");
        Label status = new Label("-");

        // Device information layout
        GridPane deviceDetails = new GridPane();

        deviceDetails.setHgap(20);
        deviceDetails.setVgap(10);

        deviceDetails.add(new Label("Device ID:"), 0, 0);
        deviceDetails.add(deviceId, 1, 0);

        deviceDetails.add(new Label("Customer ID:"), 0, 1);
        deviceDetails.add(customerId, 1, 1);

        deviceDetails.add(new Label("Customer name:"), 0, 2);
        deviceDetails.add(customerName, 1, 2);

        deviceDetails.add(new Label("Manufacturer:"), 0, 3);
        deviceDetails.add(manufacturer, 1, 3);

        deviceDetails.add(new Label("Model:"), 0, 4);
        deviceDetails.add(model, 1, 4);

        deviceDetails.add(new Label("Serial number:"), 0, 5);
        deviceDetails.add(serialNumber, 1, 5);

        deviceDetails.add(new Label("Operating system:"), 0, 6);
        deviceDetails.add(operatingSystem, 1, 6);

        deviceDetails.add(new Label("Site:"), 0, 7);
        deviceDetails.add(site, 1, 7);

        deviceDetails.add(new Label("Status:"), 0, 8);
        deviceDetails.add(status, 1, 8);

        // Support tickets section
        Label ticketsTitle = new Label("Related support tickets");
        ticketsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox ticketsContainer = new VBox(10);

        // Search functionality
        searchButton.setOnAction(event -> {

            String input = searchField.getText().trim();

            if (input.isEmpty()) {
                resultLabel.setText("Please enter a device ID.");
                return;
            }

            // Clear previous search results
            deviceId.setText("-");
            customerId.setText("-");
            customerName.setText("-");
            manufacturer.setText("-");
            model.setText("-");
            serialNumber.setText("-");
            operatingSystem.setText("-");
            site.setText("-");
            status.setText("-");

            ticketsContainer.getChildren().clear();

            resultLabel.setText("Searching for: " + input);

            searchButton.setDisable(true);

            // Create a background task
            Task<LaptopDetailResponse> searchTask = new Task<>() {

                @Override
                protected LaptopDetailResponse call() {
                    return laptopService.findLaptop(input);
                }
            };

            // Handle a successful request
            searchTask.setOnSucceeded(taskEvent -> {

                LaptopDetailResponse response = searchTask.getValue();

                if (response == null || response.laptop() == null) {
                    resultLabel.setText("No device information received.");
                    searchButton.setDisable(false);
                    return;
                }

                Laptop laptop = response.laptop();

                deviceId.setText(laptop.deviceId());
                customerId.setText(laptop.customerId());
                manufacturer.setText(laptop.manufacturer());
                model.setText(laptop.model());
                serialNumber.setText(laptop.serialNumber());
                operatingSystem.setText(laptop.operatingSystem());
                site.setText(laptop.site());
                status.setText(laptop.status());

                if (response.customer() != null) {
                    customerName.setText(
                            response.customer().organisationName()
                    );
                }

                // Display related support tickets
                if (response.tickets() == null
                        || response.tickets().isEmpty()) {

                    ticketsContainer.getChildren().add(
                            new Label("No related tickets.")
                    );

                } else {

                    for (SupportTicket ticket : response.tickets()) {

                        Label ticketLabel = new Label(
                                ticket.ticketId() + " - "
                                + ticket.title() + " ("
                                + ticket.status() + ")"
                        );

                        ticketLabel.setWrapText(true);

                        ticketsContainer.getChildren().add(ticketLabel);
                    }
                }

                resultLabel.setText("Device found.");
                searchButton.setDisable(false);
            });

            // Handle a failed request
            searchTask.setOnFailed(taskEvent -> {

                Throwable error = searchTask.getException();

                if (error instanceof HttpClientErrorException.NotFound) {

                    resultLabel.setText("Device not found: " + input);

                } else {

                    resultLabel.setText("Unable to retrieve device information.");
                    error.printStackTrace();
                }

                searchButton.setDisable(false);
            });

            // Start the background thread
            Thread thread = new Thread(searchTask);
            thread.setDaemon(true);
            thread.start();
        });

        // Allow searching by pressing Enter
        searchField.setOnAction(event -> searchButton.fire());

        // Main page layout
        VBox content = new VBox(15,
                title,
                description,
                searchBar,
                resultLabel,
                deviceDetails,
                ticketsTitle,
                ticketsContainer
        );

        content.setPadding(new Insets(20));

        // Allow scrolling when content exceeds window height
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);

        setCenter(scrollPane);
    }
}