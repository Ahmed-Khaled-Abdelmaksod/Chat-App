package gov.iti.jets.ui.controllers;

import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import gov.iti.jets.ui.helpers.AdminSession;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML
    private Label totalUsersLabel;
    @FXML
    private Label onlineUsersLabel;
    @FXML
    private Label totalGroupsLabel;
    @FXML
    private Button stopServerButton;
    @FXML
    private PieChart countryChart;
    @FXML
    private BarChart<Number, String> genderChart;
    @FXML
    private TextField announcementTitleField;
    @FXML
    private TextArea announcementContentArea;
    @FXML
    private Button manageStaffButton;
    @FXML
    private Circle serverStatusCircle;
    @FXML
    private Label serverStatusLabel;
    private boolean isServerRunning = true;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initCharts();

        // Mock check for super admin
        // In reality, check Session.getCurrentUser().getRole()
        boolean isSuperAdmin = AdminSession.getInstance().isSuperAdmin(); // Assuming super admin for demo

        if (!isSuperAdmin) {
            manageStaffButton.setVisible(false);
            manageStaffButton.setManaged(false);
        }
    }

    private void initCharts() {
        // Pie Chart Data
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                new PieChart.Data("United States 35%", 35),
                new PieChart.Data("United Kingdom 18%", 18),
                new PieChart.Data("Germany 14%", 14),
                new PieChart.Data("Japan 11%", 11),
                new PieChart.Data("Others 21%", 21));
        countryChart.setData(pieData);
        // Note: Making it a true donut chart in JavaFX is tricky (requires overlay or
        // custom node).
        // For now standard PieChart.

        // Bar Chart Data (Horizontal)
        XYChart.Series<Number, String> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>(7500, "Male"));
        series.getData().add(new XYChart.Data<>(5500, "Female"));

        genderChart.getData().add(series);
        genderChart.setBarGap(10);
        genderChart.setCategoryGap(20);
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        initCharts();
        // You could also add animation or specific data reloading here
        System.out.println("Dashboard refreshed");
    }
    @FXML
    private void handleStopServer(ActionEvent event) {
        if (isServerRunning) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Stop Server");
            alert.setHeaderText("Are you sure you want to stop the server?");
            alert.setContentText("This will disconnect all current users.");

            alert.showAndWait().ifPresent(response -> {
                if (response == javafx.scene.control.ButtonType.OK) {
                    stopServerButton.setText("Start Server");
                    stopServerButton.getStyleClass().removeAll("btn-danger", "btn-success", "btn-server-on");
                    stopServerButton.getStyleClass().add("btn-server-off");
                    stopServerButton.setStyle(""); // Ensure no inline style interference

                    serverStatusLabel.setText("Stopped");
                    serverStatusLabel.getStyleClass().remove("status-running");
                    serverStatusLabel.getStyleClass().add("status-stopped");
                    serverStatusCircle.setFill(javafx.scene.paint.Color.web("#e74c3c"));

                    isServerRunning = false;
                    System.out.println("Server stopped");
                }
            });
        } else {
            stopServerButton.setText("Stop Server");
            stopServerButton.getStyleClass().removeAll("btn-danger", "btn-success", "btn-server-off");
            stopServerButton.getStyleClass().add("btn-server-on");
            stopServerButton.setStyle("");

            serverStatusLabel.setText("Running");
            serverStatusLabel.getStyleClass().remove("status-stopped");
            serverStatusLabel.getStyleClass().add("status-running");
            serverStatusCircle.setFill(javafx.scene.paint.Color.web("#2ecc71"));

            isServerRunning = true;
            System.out.println("Server started");
        }
    }

    @FXML
    private void handleBroadcast(ActionEvent event) {
        String title = announcementTitleField.getText();
        String content = announcementContentArea.getText();

        if (title.isEmpty() || content.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Broadcast Error");
            alert.setHeaderText(null);
            alert.setContentText("Please enter both title and content.");
            alert.showAndWait();
            return;
        }

        // Implement actual broadcast logic here
        System.out.println("Broadcasting: " + title);

        announcementTitleField.clear();
        announcementContentArea.clear();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Broadcast Sent");
        alert.setHeaderText(null);
        alert.setContentText("Announcement has been sent to all users.");
        alert.show();
    }

    @FXML
    private void handleManageStaff(ActionEvent event) {
        ServerStageCoordinator.getInstance().switchToStaffManagement();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        // Clear session (if session logic implemented fully)
        // com.jconnect.admin.session.AdminSession.getInstance().logout();

        ServerStageCoordinator.getInstance().switchToLogin();
    }
}
