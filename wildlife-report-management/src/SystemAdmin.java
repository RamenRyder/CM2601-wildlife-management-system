public class SystemAdmin extends User{
    public SystemAdmin() {
    }

    public SystemAdmin(String ID, String name, String contact) {
        super(ID, name, contact);
    }

    public String generateReport(RescueController controller) {
        return controller.generateReport();
    }
}
