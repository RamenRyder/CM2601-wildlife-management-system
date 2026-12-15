import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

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

    private RescueIncident findIncidentByID(String incidentID) {
        if (incidentID == null) {
            return null;
        }
        for (RescueIncident inc : incidents) {
            if (incidentID.equals(inc.getIncidentID())) {
                return inc;
            }
        }
        return null;
    }

    private RescueTeam findTeamById(String teamID) {
        if (teamID == null) {
            return null;
        }
        for (RescueTeam team : teams) {
            if (teamID.equals(team.getTeamID())) {
                return team;
            }
        }
        return null;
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

    public PriorityLevel calculatePriority(RescueIncident incident) {
        if (incident == null) {
            return PriorityLevel.LOW;
        }

        if (incident.isHumansInDanger()) {
            return PriorityLevel.CRITICAL;
        }

        int score = 0;
        Animal animal = incident.getAnimal();
        if (animal != null) {
            score += animal.getRiskScore();

            if (animal instanceof Reptile && ((Reptile) animal).isVenomous()) {
                score += 15;
            } else if (animal instanceof Mammal && ((Mammal) animal).isAggressive()) {
                score += 10;
            }
        }

        if (score >= 85) {
            return PriorityLevel.CRITICAL;
        } else if (score >= 60) {
            return PriorityLevel.HIGH;
        } else if (score >= 35) {
            return PriorityLevel.MEDIUM;
        } else {
            return PriorityLevel.LOW;
        }
    }

    //Sorting Pending Request
    private int priorityRank(PriorityLevel level) {
        if (level == null) {
            return 0;
        }
        switch (level) {
            case CRITICAL:
                return 4;
            case HIGH:
                return 3;
            case MEDIUM:
                return 2;
            case LOW:
            default:
                return 1;
        }
    }

    public List<RescueIncident> sortPendingIncidents() {
        return incidents.stream()
                .filter(inc -> inc.getStatus() == IncidentStatus.PENDING)
                .sorted(Comparator
                        .comparing((RescueIncident inc) -> inc.isHumansInDanger()).reversed()
                        .thenComparing(inc -> priorityRank(inc.getPriorityLevel()))
                        .thenComparingInt(inc -> inc.getAnimal() != null ? inc.getAnimal().getRiskScore() : 0)
                        .reversed())
                .collect(Collectors.toList());
    }

    //Find Suitable Teams
    public List<RescueTeam> findSuitableTeams(RescueIncident incident) {
        List<RescueTeam> suitable = new ArrayList<>();
        if (incident == null) {
            return suitable;
        }
        for (RescueTeam team : teams) {
            if (team.canHandle(incident)) {
                suitable.add(team);
            }
        }
        return suitable;
    }

    public boolean assignTeam(String incidentID, String teamID) {
        RescueIncident incident = findIncidentByID(incidentID);
        RescueTeam team = findTeamById(teamID);

        if (incident == null || team == null || !team.canHandle(incident)) {
            return false;
        }

        incident.assignTeam(team.getTeamID());
        team.incrementWorkLoad();
        return true;
    }

    public boolean updateIncidentStatus(String incidentID, IncidentStatus newStatus) {
        RescueIncident incident = findIncidentByID(incidentID);
        if (incident == null) {
            return false;
        }

        IncidentStatus oldStatus = incident.getStatus();
        incident.setStatus(newStatus);

        boolean wasActiveWithTeam = incident.getAssignedTeamID() != null
                 && (oldStatus == IncidentStatus.ASSIGNED || oldStatus == IncidentStatus.IN_PROGRESS);
        boolean isNowFinished = newStatus ==  IncidentStatus.DONE || newStatus ==  IncidentStatus.CLOSED;

        if (wasActiveWithTeam && isNowFinished) {
            RescueTeam assignedTeam = findTeamById(incident.getAssignedTeamID());
            if (assignedTeam != null) {
                assignedTeam.decrementWorkLoad();
            }
        }
        return true;
    }

    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== WILD-LIFE RESCUE SYSTEM REPORT ===\n");
        sb.append("Total Incidents: ").append(incidents.size()).append("\n");
        sb.append("Total Teams: ").append(teams.size()).append("\n\n");

        sb.append("-- Incidents -------------------------------------------------------------\n");
        for (RescueIncident inc : incidents) {
            sb.append(inc.getIncidentID())
                    .append("   | Location: ").append(inc.getLocation())
                    .append("   | Priority: ").append(inc.getPriorityLevel())
                    .append("   | Status: ").append(inc.getStatus())
                    .append("   | Public Danger: ").append(inc.isHumansInDanger())
                    .append("   | Assigned Team: ").append(inc.getAssignedTeamID() != null ? inc.getAssignedTeamID() : "None")
                    .append("\n");
        }

        sb.append("-- Teams   ----------------------------------------------------------------\n");
        for (RescueTeam team : teams) {
            sb.append(team.getTeamID())
                    .append("   | Status: ").append(team.getStatus())
                    .append("   | Workload: ").append(team.getCurrentWorkLoad())
                    .append("/").append(team.getMaxSimulIncidents()).append("\n");
        }

        return sb.toString();
    }

    public void loadData() {
        // Inserting csv data here - incident and team records
    }

    public void saveData() {
        // Saving incident, reports and team records here
    }

}
