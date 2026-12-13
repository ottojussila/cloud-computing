package fi.vamk.cloudcomputing.group3.client.view;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;

public class MainView extends BorderPane {

    public MainView(ExecutorService executor, RestClient restClient) {
        VBox drawer = new VBox();
        drawer.setId("drawer");

        Label menuLabel = new Label("Menu");

        ToggleGroup toggleGroup = new ToggleGroup();

        RadioButton customersPageButton = new RadioButton("Customers");
        customersPageButton.setToggleGroup(toggleGroup);
        customersPageButton.prefWidthProperty().bind(drawer.widthProperty());

        RadioButton devicesPageButton = new RadioButton("Devices");
        devicesPageButton.setToggleGroup(toggleGroup);
        devicesPageButton.prefWidthProperty().bind(drawer.widthProperty());

        RadioButton guidesPageButton = new RadioButton("Support guides");
        guidesPageButton.setToggleGroup(toggleGroup);
        guidesPageButton.prefWidthProperty().bind(drawer.widthProperty());

        drawer.getChildren().addAll(menuLabel, customersPageButton, devicesPageButton, guidesPageButton);

        setLeft(drawer);

        ObjectBinding<Node> selectedPage = Bindings.createObjectBinding(() -> {
            Toggle selectedRadioButton = toggleGroup.selectedToggleProperty().get();

            if (customersPageButton.equals(selectedRadioButton)) {
                return new CustomersPage(executor, restClient);
            } else if (devicesPageButton.equals(selectedRadioButton)) {
                return new DevicesPage(executor, restClient);
            } else if (guidesPageButton.equals(selectedRadioButton)) {
                return new GuidesPage(executor, restClient);
            }

            return null;
        }, toggleGroup.selectedToggleProperty());

        centerProperty().bind(selectedPage);

        toggleGroup.selectToggle(customersPageButton);
    }
}
