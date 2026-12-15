public class Reporter extends User{
    public Reporter() {
    }

    public Reporter(String ID, String name, String contact) {
        super(ID, name, contact);
    }

    public RescueIncident reportIncident(RescueController controller,
                                         String location,
                                         Animal animal) {
        try {
            return controller.reportIncident(location, getContact(), animal);
        } catch (InvalidDataException e) {
            System.out.println("Error reporting incident: " + e.getMessage());
            return null;
        }
    }

    public boolean updateIncident(RescueController controller,
                                  String incidentID,
                                  IncidentStatus status) {
        return controller.updateIncidentStatus(incidentID, status);
    }
}
