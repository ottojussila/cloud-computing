package fi.vamk.cloudcomputing.group3.client.view;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.scene.Node;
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

        ToggleGroup toggleGroup = new ToggleGroup();

        RadioButton firstPageButton = new RadioButton("First Page");
        firstPageButton.setToggleGroup(toggleGroup);

        toggleGroup.selectToggle(firstPageButton);

        RadioButton customersPageButton = new RadioButton("Customers");
        customersPageButton.setToggleGroup(toggleGroup);

        RadioButton devicesPageButton = new RadioButton("Devices");
        devicesPageButton.setToggleGroup(toggleGroup);

        RadioButton guidesPageButton = new RadioButton("Support guides");
        guidesPageButton.setToggleGroup(toggleGroup);

        drawer.getChildren().addAll(firstPageButton, customersPageButton, devicesPageButton, guidesPageButton);


        setLeft(drawer);

        ObjectBinding<Node> selectedPage = Bindings.createObjectBinding(() -> {
            Toggle selectedRadioButton = toggleGroup.selectedToggleProperty().get();

            if (firstPageButton.equals(selectedRadioButton)) {
                return new FirstPage(executor, restClient);
            } else if (customersPageButton.equals(selectedRadioButton)) {
                return new CustomersPage(executor, restClient);
            } else if (devicesPageButton.equals(selectedRadioButton)) {
                return new DevicesPage(executor, restClient);
            } else if (guidesPageButton.equals(selectedRadioButton)) {
                return new GuidesPage(executor, restClient);
            }

            return null;
        }, toggleGroup.selectedToggleProperty());

        centerProperty().bind(selectedPage);

        centerProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue instanceof FirstPage firstPage) {
                firstPage.deactivate();
            }
        });
    }
}
