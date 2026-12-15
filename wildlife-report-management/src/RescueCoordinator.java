import java.util.List;

public class RescueCoordinator extends User {
    public RescueCoordinator() {
    }

    public RescueCoordinator(String ID, String name, String contact) {
        super(ID, name, contact);
    }

    public List<RescueIncident> ManageRequest(RescueController controller) {
        return controller.sortPendingIncidents();
    }
}
