package fi.vamk.cloudcomputing.group3.client.view;

import java.awt.Desktop;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.ExecutorService;

import org.springframework.web.client.RestClient;

import fi.vamk.cloudcomputing.group3.client.model.Customer;
import fi.vamk.cloudcomputing.group3.client.model.CustomerDetailResponse;
import fi.vamk.cloudcomputing.group3.client.model.Laptop;
import fi.vamk.cloudcomputing.group3.client.model.SupportAgreement;
import fi.vamk.cloudcomputing.group3.client.model.SupportTicket;
import fi.vamk.cloudcomputing.group3.client.service.CustomerService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class CustomersPage extends BorderPane {

    private final ExecutorService executor;
    private final CustomerService customerService;

    private final ObservableList<Customer> masterCustomers = FXCollections.observableArrayList();
    private final FilteredList<Customer> filteredCustomers = new FilteredList<>(masterCustomers, c -> true);

    private final Label statusLabel = new Label("Loading customers...");
    private final Label customerIdValue = new Label("-");
    private final Label organisationNameValue = new Label("-");
    private final Label supportEmailValue = new Label("-");
    private final Label siteValue = new Label("-");

    private final VBox laptopsContainer = new VBox(8);
    private final VBox agreementsContainer = new VBox(8);
    private final VBox ticketsContainer = new VBox(8);

    public CustomersPage(ExecutorService executor, RestClient restClient) {
        this.executor = executor;
        this.customerService = new CustomerService(restClient);

        // Left panel: Search & Customer list
        Label title = new Label("Customers");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField filterField = new TextField();
        filterField.setPromptText("Filter by ID or organisation...");
        filterField.textProperty().addListener((obs, oldVal, newVal) -> {
            String query = newVal == null ? "" : newVal.trim().toLowerCase();
            filteredCustomers.setPredicate(customer -> {
                if (query.isEmpty()) {
                    return true;
                }
                boolean matchesId = customer.customerId() != null
                        && customer.customerId().toLowerCase().contains(query);
                boolean matchesOrg = customer.organisationName() != null
                        && customer.organisationName().toLowerCase().contains(query);
                return matchesId || matchesOrg;
            });
        });

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> loadCustomers());

        HBox filterBar = new HBox(8, filterField, refreshButton);
        HBox.setHgrow(filterField, Priority.ALWAYS);

        ListView<Customer> customerListView = new ListView<>(filteredCustomers);
        customerListView.setPrefWidth(280);
        VBox.setVgrow(customerListView, Priority.ALWAYS);

        customerListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.customerId() + " — " + item.organisationName());
                }
            }
        });

        customerListView.getSelectionModel().selectedItemProperty().addListener((obs, oldCustomer, selected) -> {
            if (selected != null) {
                loadCustomerDetails(selected.customerId());
            }
        });

        VBox leftPane = new VBox(10, title, filterBar, statusLabel, customerListView);
        leftPane.setPadding(new Insets(20));
        leftPane.setPrefWidth(320);
        setLeft(leftPane);

        // Right panel: Selected customer details, laptops, agreements, tickets
        Label detailsTitle = new Label("Customer Details");
        detailsTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(20);
        infoGrid.setVgap(8);
        infoGrid.add(new Label("Customer ID:"), 0, 0);
        infoGrid.add(customerIdValue, 1, 0);
        infoGrid.add(new Label("Organisation:"), 0, 1);
        infoGrid.add(organisationNameValue, 1, 1);
        infoGrid.add(new Label("Support email:"), 0, 2);
        infoGrid.add(supportEmailValue, 1, 2);
        infoGrid.add(new Label("Site:"), 0, 3);
        infoGrid.add(siteValue, 1, 3);

        Label laptopsTitle = new Label("Laptops");
        laptopsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label agreementsTitle = new Label("Support Agreements");
        agreementsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label ticketsTitle = new Label("Support Tickets");
        ticketsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        clearDetails();

        VBox rightContent = new VBox(14,
                detailsTitle,
                infoGrid,
                new Separator(),
                laptopsTitle,
                laptopsContainer,
                new Separator(),
                agreementsTitle,
                agreementsContainer,
                new Separator(),
                ticketsTitle,
                ticketsContainer
        );
        rightContent.setPadding(new Insets(20));

        ScrollPane rightScroll = new ScrollPane(rightContent);
        rightScroll.setFitToWidth(true);
        setCenter(rightScroll);

        // Initial load
        loadCustomers();
    }

    private void loadCustomers() {
        statusLabel.setText("Loading customers...");
        Task<List<Customer>> task = new Task<>() {
            @Override
            protected List<Customer> call() {
                return customerService.getAllCustomers();
            }
        };

        task.setOnSucceeded(e -> {
            List<Customer> customers = task.getValue();
            masterCustomers.setAll(customers != null ? customers : List.of());
            statusLabel.setText("Loaded " + masterCustomers.size() + " customer(s).");
        });

        task.setOnFailed(e -> {
            statusLabel.setText("Failed to load customers.");
            task.getException().printStackTrace();
        });

        executor.submit(task);
    }

    private void loadCustomerDetails(String customerId) {
        statusLabel.setText("Loading details for " + customerId + "...");
        Task<CustomerDetailResponse> task = new Task<>() {
            @Override
            protected CustomerDetailResponse call() {
                return customerService.getCustomerDetail(customerId);
            }
        };

        task.setOnSucceeded(e -> {
            CustomerDetailResponse detail = task.getValue();
            if (detail == null || detail.customer() == null) {
                statusLabel.setText("No details returned for " + customerId);
                return;
            }

            Customer c = detail.customer();
            customerIdValue.setText(c.customerId());
            organisationNameValue.setText(c.organisationName());
            supportEmailValue.setText(c.supportEmail());
            siteValue.setText(c.site());

            // Laptops
            laptopsContainer.getChildren().clear();
            if (detail.laptops() == null || detail.laptops().isEmpty()) {
                laptopsContainer.getChildren().add(new Label("No laptops registered."));
            } else {
                for (Laptop laptop : detail.laptops()) {
                    Label label = new Label(
                            laptop.deviceId() + " — " + laptop.manufacturer() + " " + laptop.model()
                            + " (S/N: " + laptop.serialNumber() + ", OS: " + laptop.operatingSystem()
                            + ", Status: " + laptop.status() + ")"
                    );
                    label.setWrapText(true);
                    laptopsContainer.getChildren().add(label);
                }
            }

            // Support Agreements
            agreementsContainer.getChildren().clear();
            if (detail.agreements() == null || detail.agreements().isEmpty()) {
                agreementsContainer.getChildren().add(new Label("No support agreements found."));
            } else {
                for (SupportAgreement agreement : detail.agreements()) {
                    Label info = new Label(
                            agreement.agreementId() + " — " + agreement.title()
                            + " [" + agreement.supportPlan() + "] (Valid: "
                            + agreement.validFrom() + " to " + agreement.validUntil() + ")"
                    );
                    info.setWrapText(true);

                    Button downloadBtn = new Button("Download PDF");
                    downloadBtn.setOnAction(ev -> handleDownloadAgreement(agreement));

                    HBox row = new HBox(10, info, downloadBtn);
                    row.setAlignment(Pos.CENTER_LEFT);
                    agreementsContainer.getChildren().add(row);
                }
            }

            // Support Tickets
            ticketsContainer.getChildren().clear();
            if (detail.tickets() == null || detail.tickets().isEmpty()) {
                ticketsContainer.getChildren().add(new Label("No support tickets found."));
            } else {
                for (SupportTicket ticket : detail.tickets()) {
                    Label label = new Label(
                            ticket.ticketId() + " — " + ticket.title() + " (" + ticket.status() + ")"
                    );
                    label.setWrapText(true);
                    ticketsContainer.getChildren().add(label);
                }
            }

            statusLabel.setText("Showing " + c.organisationName());
        });

        task.setOnFailed(e -> {
            statusLabel.setText("Failed to load details for " + customerId);
            task.getException().printStackTrace();
        });

        executor.submit(task);
    }

    private void handleDownloadAgreement(SupportAgreement agreement) {
        String defaultFileName = agreement.pdfPath() != null && !agreement.pdfPath().isBlank()
                ? Paths.get(agreement.pdfPath()).getFileName().toString()
                : agreement.agreementId() + ".pdf";

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Support Agreement PDF");
        fileChooser.setInitialFileName(defaultFileName);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        File chosenFile = fileChooser.showSaveDialog(getScene().getWindow());
        if (chosenFile == null) {
            return;
        }

        statusLabel.setText("Downloading " + defaultFileName + "...");
        Task<Path> downloadTask = new Task<>() {
            @Override
            protected Path call() throws Exception {
                return customerService.downloadAgreementPdf(agreement.agreementId(), chosenFile.toPath());
            }
        };

        downloadTask.setOnSucceeded(e -> {
            Path savedPath = downloadTask.getValue();
            statusLabel.setText("Saved PDF to " + savedPath.toAbsolutePath());
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(savedPath.toFile());
                }
            } catch (Exception ex) {
                // File is saved even if the OS has no default PDF viewer configured
                ex.printStackTrace();
            }
        });

        downloadTask.setOnFailed(e -> {
            statusLabel.setText("Failed to download PDF.");
            downloadTask.getException().printStackTrace();
        });

        executor.submit(downloadTask);
    }

    private void clearDetails() {
        customerIdValue.setText("-");
        organisationNameValue.setText("-");
        supportEmailValue.setText("-");
        siteValue.setText("-");
        laptopsContainer.getChildren().setAll(new Label("Select a customer to view laptops."));
        agreementsContainer.getChildren().setAll(new Label("Select a customer to view support agreements."));
        ticketsContainer.getChildren().setAll(new Label("Select a customer to view support tickets."));
    }
}
