package gov.iti.jets.ui.helpers;

public class StageCoordinator {
    private static final StageCoordinator stageCoordinator;
    static {
        stageCoordinator = new StageCoordinator();
    }

    public static StageCoordinator getInstance() {
        return  stageCoordinator;
    }
}
