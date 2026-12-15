public class Reporter extends User{
    public Reporter() {
    }

    public Reporter(String ID, String name, String contact) {
        super(ID, name, contact);
    }

    public RescueIncident reportIncident(RescueController controller,
                                         String location,
                                         Animal animal){
        return controller.reportIncident(location, getContact(), animal);
    }

    public boolean updateIncident(RescueController controller,
                                  String incidentID,
                                  IncidentStatus status) {
        return controller.updateIncidentStatus(incidentID, status);
    }
}
