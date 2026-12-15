import java.util.ArrayList;
import java.util.List;

public class RescueController {
    private List<RescueIncident> incidents;
    private List<RescueTeam> teams;
    private int incidentCounter;

    public RescueController() {
        this.incidents = new ArrayList<>();
        this.teams = new ArrayList<>();
        this.incidentCounter = 1;
    }

    public List<RescueIncident> getIncidents() {
        return incidents;
    }
    public List<RescueTeam> getTeams() {
        return teams;
    }

    // Register Rescue Team
    public void registerTeam(RescueTeam team) {
        if (team != null && !teams.contains(team)) {
            teams.add(team);
        }
    }

    public RescueIncident reportIncident(String location, String reporterContact, Animal animal) {
        return reportIncident(location, reporterContact, animal, false);
    }

    public RescueIncident reportIncident(String location,
                                         String reporterContact,
                                         Animal animal,
                                         boolean humansInDanger) {
        String ID = String.format("INC-03%d", incidentCounter++);
        RescueIncident incident = new RescueIncident(
                ID,
                location,
                reporterContact,
                PriorityLevel.LOW,
                IncidentStatus.PENDING,
                null,
                animal,
                humansInDanger
        );
        incident.setPriorityLevel(calculatePriority(incident));
        incidents.add(incident);
        return incident;
    }

}
