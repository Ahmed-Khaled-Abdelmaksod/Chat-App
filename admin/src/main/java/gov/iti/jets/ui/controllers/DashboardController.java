package gov.iti.jets.ui.controllers;

import gov.iti.jets.dto.StatisticsDto;
import gov.iti.jets.enums.Gender;
import gov.iti.jets.interfaces.admin.AdminServiceInt;
import gov.iti.jets.rmiservices.AdminServiceGetter;
import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import gov.iti.jets.ui.helpers.AdminSession;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;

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
        configureAxis();
        boolean isSuperAdmin = AdminSession.getInstance().isSuperAdmin();

        if (!isSuperAdmin) {
            manageStaffButton.setVisible(false);
            manageStaffButton.setManaged(false);
        }
    }

    private void initCharts() {
        loadDashboardData();
        genderChart.setBarGap(10);
        genderChart.setCategoryGap(20);
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadDashboardData();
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
    private void loadDashboardData() {
        totalUsersLabel.setText("...");
        totalGroupsLabel.setText("...");
        onlineUsersLabel.setText("...");
        Task<StatisticsDto> statisticsTask = new Task<StatisticsDto>() {
            AdminServiceInt adminService = AdminServiceGetter.getAdminService();
            @Override
            protected StatisticsDto call() throws Exception {
                return adminService.getStatistics();
            }
        };
        statisticsTask.setOnSucceeded(e->{
            updateUI(statisticsTask.getValue());
        });
        statisticsTask.setOnFailed(e-> {
            statisticsTask.getException().printStackTrace();
            showErrorPopup("Data Failure","Failed to load the statistics from server");
        });
        new Thread(statisticsTask).start();
    }
    private void updateUI(StatisticsDto statisticsDto) {
        totalUsersLabel.setText(String.valueOf(statisticsDto.getAllUsersCount()));
        onlineUsersLabel.setText(String.valueOf(statisticsDto.getAllOnlineUserCount()));
        totalGroupsLabel.setText(String.valueOf(statisticsDto.getAllGroupCount()));
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        statisticsDto.getCountriesStats().forEach(
                (country,count) -> {
                    pieData.add(new PieChart.Data(country+" (" +count+ ")",count));
                }
        );
        countryChart.setData(pieData);

        genderChart.getData().clear();
        XYChart.Series<Number, String> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>(statisticsDto.getGenderStats().get(Gender.MALE), "Male"));
        series.getData().add(new XYChart.Data<>(statisticsDto.getGenderStats().get(Gender.FEMALE), "Female"));
        genderChart.getData().add(series);
    }
    private void showErrorPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null); // Keeps it clean
        alert.setContentText(message);

        // Optional: Add your custom CSS to the popup
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        dialogPane.getStyleClass().add("my-dialog");

        alert.showAndWait(); // Pauses execution until admin clicks 'OK'
    }


    private void configureAxis() {
        // Get the NumberAxis (usually the X-axis for horizontal bars)
        NumberAxis xAxis = (NumberAxis) genderChart.getXAxis();

        // 1. Disable minor ticks (the small lines between numbers)
        xAxis.setMinorTickVisible(false);

        // 2. Set the space between numbers to 1 (or 10, 100 depending on your data scale)
        xAxis.setTickUnit(1);

        // 3. This is the secret: force the axis to only show integers
        xAxis.setTickLabelFormatter(new StringConverter<Number>() {
            @Override
            public String toString(Number object) {
                if (object.intValue() != object.doubleValue()) {
                    return ""; // Hide the label if it's a decimal
                }
                return String.format("%d", object.intValue());
            }

            @Override
            public Number fromString(String string) {
                return Integer.parseInt(string);
            }
        });
    }

}
