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

    public boolean canHandle(RescueIncident incident) {
        if (incident == null || incident.getAnimal() == null || !isAvailable()) {
            return false;
        }

        Animal animal = incident.getAnimal();
        AnimalType animalType = animal.getAnimalType();
        if (animalType == null || supportedCategories == null || !supportedCategories.contains(animalType)) {
            return false;
        }

        if (animal instanceof Mammal mammal) {
            if (mammal.isNeedOfSedative() || mammal.isAggressive()) {
                boolean hasSedationSkill = hasSkill("Sedation");
                boolean hasSedationGear = equipment == null || equipment.isEmpty() || hasEquipmentCategory("Veterinary");
                if (!hasSedationSkill || !hasSedationGear) {
                    return false;
                }
            }
        } else if (animal instanceof Reptile reptile) {
            if (reptile.isVenomous()) {
                boolean hasVenomSkill = hasSkill("Venom Handling");
                boolean hasReptileGear = equipment == null || equipment.isEmpty() || hasEquipmentCategory("Reptile Handling");
                if (!hasVenomSkill || !hasReptileGear) {
                    return false;
                }
            }
        } else if (animal instanceof Bird bird) {
            if (bird.isFlightCapable() && !hasSkill("Climbing") && !hasSkill("Netting")) {
                return false;
            }
        }

        return currentWorkLoad < maxSimulIncidents;
    }

    private boolean hasSkill(String requiredSkill) {
        if (skills == null) return false;
        return skills.stream().anyMatch(s -> s.equalsIgnoreCase(requiredSkill));
    }

    private boolean hasEquipmentCategory(String requiredCategory) {
        if (equipment == null) return false;
        return equipment.stream().anyMatch(e -> e.getCategory() != null && e.getCategory().equalsIgnoreCase(requiredCategory));
    }

    public void incrementWorkLoad() {
        currentWorkLoad++;
        if (currentWorkLoad >= maxSimulIncidents) {
            status = TeamStatus.ASSIGNED;
        } else if (status == TeamStatus.ASSIGNED) {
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
