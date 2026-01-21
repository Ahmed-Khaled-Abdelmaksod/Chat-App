package gov.iti.jets.ui.helpers;

public class ServerStageCoordinator {
    private static final ServerStageCoordinator stageCoordinator;
    static {
        stageCoordinator = new ServerStageCoordinator();
    }

    public static ServerStageCoordinator getInstance() {
        return  stageCoordinator;
    }
}
