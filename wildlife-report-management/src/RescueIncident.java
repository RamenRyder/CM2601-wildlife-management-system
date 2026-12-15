public class RescueIncident {
    private String incidentID;
    private String location;
    private String reporterContact;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private String assignedTeamID;
    private Animal animal;
    private boolean humansInDanger;

    public RescueIncident() {
        this.status = IncidentStatus.PENDING;
        this.priorityLevel = PriorityLevel.LOW;
    }

    public RescueIncident(String incidentId,
                          String location,
                          String reporterContact,
                          PriorityLevel priorityLevel,
                          IncidentStatus status,
                          String assignedTeamID,
                          Animal animal,
                          boolean humansInDanger) {
        this.incidentID = incidentId;
        this.location = location;
        this.reporterContact = reporterContact;
        this.priorityLevel = priorityLevel != null ? priorityLevel : PriorityLevel.LOW ;
        this.status = status != null ? status : IncidentStatus.PENDING;
        this.assignedTeamID = assignedTeamID;
        this.animal = animal;
        this.humansInDanger = humansInDanger;
    }

    // Incident ID
    public String getIncidentID() {
        return incidentID;
    }
    public void setIncidentID(String incidentID) {
        this.incidentID = incidentID;
    }

    // Location
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    //Reporter Contact
    public String getReporterContact() {
        return reporterContact;
    }
    public void setReporterContact(String reporterContact) {
        this.reporterContact = reporterContact;
    }

    // Priority Level
    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }
    public void setPriorityLevel(PriorityLevel priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    // Incident Status
    public IncidentStatus getStatus() {
        return status;
    }
    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    // Assigned Team ID
    public String getAssignedTeamID() {
        return assignedTeamID;
    }
    public void setAssignedTeamID(String assignedTeamID) {
        this.assignedTeamID = assignedTeamID;
    }

    // Animal
    public Animal getAnimal() {
        return animal;
    }
    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    // Are people in danger?
    public boolean isHumansInDanger() {
        return humansInDanger;
    }
    public void setHumansInDanger(boolean humansInDanger) {
        this.humansInDanger = humansInDanger;
    }

    public void assignTeam(String teamID) {
        this.assignedTeamID = teamID;
        this.status = IncidentStatus.ASSIGNED;
    }
}
