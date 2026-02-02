package gov.iti.jets.ui.controllers;

import com.sun.jdi.VoidType;
import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.dto.StatisticsDto;
import gov.iti.jets.enums.Gender;
import gov.iti.jets.interfaces.admin.AdminServiceInt;
import gov.iti.jets.interfaces.admin.AnnouncementServiceInt;
import gov.iti.jets.rmiservices.AdminServiceGetter;
import gov.iti.jets.rmiservices.AnnouncementServiceGetter;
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
import java.time.LocalDateTime;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {
    @FXML
    private Label adminName;
    @FXML
    private Label adminRole;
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
    @FXML
    private Button announceBtn;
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
        adminName.setText(AdminSession.getInstance().getFirstName() + " " + AdminSession.getInstance().getLastName());
        if(AdminSession.getInstance().isSuperAdmin()) {
            adminRole.setText("Super Admin");
        }else {
            adminRole.setText("Admin");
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
            // Confirmation before stopping
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Stop Server");
            alert.setHeaderText("Are you sure you want to stop the server?");
            alert.setContentText("This will disconnect all current users.");

            alert.showAndWait().ifPresent(response -> {
                if (response == javafx.scene.control.ButtonType.OK) {
                    executeServerAction(false); // Call backend to stop
                }
            });
        } else {
            executeServerAction(true); // Call backend to start
        }
    }
    private void executeServerAction(boolean start) {
        // Disable button during the network call
        stopServerButton.setDisable(true);
        AdminServiceInt adminService = AdminServiceGetter.getAdminService();
        Task<Void> serverTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (start) {
                    adminService.startServer();
                } else {
                    adminService.stopServer();
                }
                return null;
            }
        };

        serverTask.setOnSucceeded(e -> {
            stopServerButton.setDisable(false);
            isServerRunning = start;
            updateServerStatusUI(start);
            System.out.println("Server " + (start ? "started" : "stopped") + " successfully.");
        });

        serverTask.setOnFailed(e -> {
            stopServerButton.setDisable(false);
            Throwable ex = serverTask.getException();
            showErrorPopup("Server Error", "Failed to " + (start ? "start" : "stop") + " the server: " + ex.getMessage());
            ex.printStackTrace();
        });

        new Thread(serverTask).start();
    }
    private void updateServerStatusUI(boolean running) {
        if (running) {
            stopServerButton.setText("Stop Server");
            stopServerButton.getStyleClass().removeAll("btn-server-off");
            stopServerButton.getStyleClass().add("btn-server-on");

            serverStatusLabel.setText("Running");
            serverStatusLabel.getStyleClass().remove("status-stopped");
            serverStatusLabel.getStyleClass().add("status-running");
            serverStatusCircle.setFill(javafx.scene.paint.Color.web("#2ecc71"));
        } else {
            stopServerButton.setText("Start Server");
            stopServerButton.getStyleClass().removeAll("btn-server-on");
            stopServerButton.getStyleClass().add("btn-server-off");

            serverStatusLabel.setText("Stopped");
            serverStatusLabel.getStyleClass().remove("status-running");
            serverStatusLabel.getStyleClass().add("status-stopped");
            serverStatusCircle.setFill(javafx.scene.paint.Color.web("#e74c3c"));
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
        AnnouncementDto announcementDto = new AnnouncementDto();
        announcementDto.setSentAt(LocalDateTime.now());
        announcementDto.setContent(content);
        announcementDto.setTitle(title);
        announcementDto.setAdminId(AdminSession.getInstance().getUserId());
        announceBtn.setDisable(true);
        Task<Void> announcementTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                AnnouncementServiceInt announcementService = AnnouncementServiceGetter.getAnnouncementService();
                announcementService.sendAnnounccement(announcementDto);
                return null;
            }
        };
        announcementTask.setOnSucceeded(e -> {
            announcementTitleField.clear();
            announcementContentArea.clear();
            announceBtn.setDisable(false);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Broadcast Sent");
            alert.setHeaderText(null);
            alert.setContentText("Announcement has been sent to all users.");
            alert.show();
        });
        announcementTask.setOnFailed(e->{
            System.err.println(announcementTask.getException());
            announceBtn.setDisable(false);
            showErrorPopup("Failure","Failed to send the announcement. check you connection");
        });

        System.out.println("Broadcasting: " + title);
        new Thread(announcementTask).start();
    }

    @FXML
    private void handleManageStaff(ActionEvent event) {
        ServerStageCoordinator.getInstance().switchToStaffManagement();
    }

    @FXML
    private void handleLogout(ActionEvent event) {

        AdminSession.getInstance().logout();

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
            System.out.println("Alo" + statisticsTask.getValue().getGenderStats());
            if(!statisticsTask.getValue().getGenderStats().containsKey(Gender.MALE)) {
                statisticsTask.getValue().getGenderStats().put(Gender.MALE,0L);
            }
            if(!statisticsTask.getValue().getGenderStats().containsKey(Gender.FEMALE)) {
                statisticsTask.getValue().getGenderStats().put(Gender.FEMALE,0L);
            }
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
        System.out.println(statisticsDto.getGenderStats());
        series.getData().add(new XYChart.Data<>(statisticsDto.getGenderStats().get(Gender.MALE), "MALE"));
        series.getData().add(new XYChart.Data<>(statisticsDto.getGenderStats().get(Gender.FEMALE), "FEMALE"));
        genderChart.getData().add(series);
    }
    private void showErrorPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null); // Keeps it clean
        alert.setContentText(message);


        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        dialogPane.getStyleClass().add("my-dialog");

        alert.showAndWait();
    }


    private void configureAxis() {

        NumberAxis xAxis = (NumberAxis) genderChart.getXAxis();

        xAxis.setMinorTickVisible(false);


        xAxis.setTickUnit(1);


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
