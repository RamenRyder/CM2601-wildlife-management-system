import java.util.ArrayList;
import java.util.List;

public class RescueTeam {
    private String teamID;
    private List<String> members;
    private List<AnimalType> supportedCategories;
    private List<String> skills;
    private List<Equipment> equipment;
    private TeamStatus status;
    private int maxSimulIncidents;
    private int currentWorkLoad;

    public RescueTeam() {
        this.members = new ArrayList<>();
        this.supportedCategories = new ArrayList<>();
        this.skills = new ArrayList<>();
        this.equipment = new ArrayList<>();
        this.status = TeamStatus.AVAILABLE;
        this.maxSimulIncidents = 1;
        this.currentWorkLoad = 0;
    }

    public  RescueTeam(String teamID,
                       List<String> members,
                       List<AnimalType> supportedCategories,
                       List<String> skills,
                       List<Equipment> equipment,
                       TeamStatus status,
                       int maxSimulIncidents,
                       int currentWorkLoad) {
        this.teamID = teamID;
        this.members = members;
        this.supportedCategories = supportedCategories;
        this.skills = skills;
        this.equipment = equipment;
        this.status = status;
        this.maxSimulIncidents = maxSimulIncidents;
        this.currentWorkLoad = currentWorkLoad;
    }

    //Team ID
    public String getTeamID() {
        return teamID;
    }
    public void setTeamID(String teamID) {
        this.teamID = teamID;
    }

    //Members
    public List<String> getMembers() {
        return members;
    }
    public void setMembers(List<String> members) {
        this.members = members;
    }

    //Supported Categories
    public List<AnimalType> getSupportedCategories() {
        return supportedCategories;
    }
    public void setSupportedCategories(List<AnimalType> supportedCategories) {
        this.supportedCategories = supportedCategories;
    }

    //Skills
    public List<String> getSkills() {
        return skills;
    }
    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    //Equipment
    public List<Equipment> getEquipment() {
        return equipment;
    }
    public void setEquipment(List<Equipment> equipment) {
        this.equipment = equipment;
    }

    //Team Status
    public TeamStatus getStatus() {
        return status;
    }
    public void setStatus(TeamStatus status) {
        this.status = status;
    }

    //Maximum Simultaneous Incidents
    public int getMaxSimulIncidents() {
        return maxSimulIncidents;
    }
    public void setMaxSimulIncidents(int maxSimulIncidents) {
        this.maxSimulIncidents = maxSimulIncidents;
    }

    //Current Workload
    public int getCurrentWorkLoad() {
        return currentWorkLoad;
    }
    public void setCurrentWorkLoad(int currentWorkLoad) {
        this.currentWorkLoad = currentWorkLoad;
    }

    public boolean isAvailable() {
        return status != TeamStatus.UNAVAILABLE && currentWorkLoad < maxSimulIncidents;
    }

    //Need to make RescueIncident getAnimal Method shortly
    public boolean canHandle(RescueIncident incident) {
        if (incident == null || incident.getAnimal() == null || !isAvailable()){
            return false;
        }
        AnimalType animalType = incident.getAnimal().getType();
        return animalType != null && supportedCategories.contains(animalType);
    }

    public void incrementWorkLoad() {
        currentWorkLoad ++;
        if (currentWorkLoad > maxSimulIncidents) {
            status = TeamStatus.ASSIGNED;
        } else if (status == TeamStatus.AVAILABLE){
            status = TeamStatus.AVAILABLE;
        }
    }

    public void decrementWorkLoad() {
        if (currentWorkLoad > 0) {
            currentWorkLoad --;
        }
        if (currentWorkLoad < maxSimulIncidents && status != TeamStatus.AVAILABLE) {
            status = TeamStatus.AVAILABLE;
        }
    }
}
