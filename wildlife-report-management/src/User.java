public class User {
    private String ID;
    private String name;
    private String contact;

    public User(){
    }

    public User(String ID, String name, String contact) {
        this.ID = ID;
        this.name = name;
        this.contact = contact;
    }

    // ID
    public String getID() {
        return ID;
    }
    public void setID(String ID) {
        this.ID = ID;
    }

    // Name
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    //Contact
    public String getContact() {
        return contact;
    }
    public void setContact(String contact) {
        this.contact = contact;
    }
}
