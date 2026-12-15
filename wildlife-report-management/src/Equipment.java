public class Equipment {
    private String equipmentID;
    private String name;
    private String category;

    public Equipment() {
    }

    public Equipment(String equipmentID, String name, String category) {
        this.equipmentID = equipmentID;
        this.name = name;
        this.category = category;
    }


    //Equipment ID
    public String getEquipmentID() {
        return equipmentID;
    }
    public void setEquipmentID(String equipmentID) {
        this.equipmentID = equipmentID;
    }

    //Equipment Name
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    //Equipment Category
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
}
