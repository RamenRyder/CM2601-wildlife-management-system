import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class Main {
    public static void main(String[] args) {
        RescueController controller = new RescueController();

        Equipment netAndCage =  new Equipment("EQ-01", "Trapping Net & Carrier", "Containment");
        Equipment venomKit = new Equipment("EQ-02", "Snake Hook Kit", "Reptile Handling");
        Equipment sedationKit = new Equipment("EQ-03", "Nestle Sedation Kit", "Veterinary");

        RescueTeam teamA = new RescueTeam(
                "TEAM-A",
                Arrays.asList("Greg", "Wirt", "Beatrice"),
                Arrays.asList(AnimalType.MAMMAL, AnimalType.BIRD),
                Arrays.asList("Climbing", "Sedation"),
                Arrays.asList(netAndCage, sedationKit),
                TeamStatus.AVAILABLE,
                2,
                0
        );

        RescueTeam teamB = new RescueTeam(
                "TEAM-B",
                Collections.singletonList("Jeffrey"),
                Collections.singletonList(AnimalType.REPTILE),
                Collections.singletonList("Venom Handling"),
                Collections.singletonList(venomKit),
                TeamStatus.AVAILABLE,
                1,
                0
        );

        controller.registerTeam(teamA);
        controller.registerTeam(teamB);

        Reporter reporter = new Reporter("U-01", "Kimberly", "077-1234567");
        RescueCoordinator coordinator = new RescueCoordinator("U-02", "Scott", "071-2345678");
        SystemAdmin admin = new SystemAdmin("U-03", "Gideon", "070-3456789");

        Animal Owl = new Bird(
                IncidentCondition.INJURED,
                false,
                "Wing check",
                AnimalSize.SMALL,
                false,
                true
        );

        Animal Bison = new Mammal(
                IncidentCondition.TRAPPED,
                true,
                "Crowd control",
                AnimalSize.LARGE,
                true,
                true
        );

        Animal Cobra = new Reptile(
                IncidentCondition.DISPLACED,
                false,
                "Safe relocate",
                AnimalSize.MEDIUM,
                true
        );

        RescueIncident inc1 = reporter.reportIncident(controller, "Atlanta", Owl);
        RescueIncident inc2 = null;
        try {
            inc2 = controller.reportIncident("Chicago", "077-9998887", Bison, true);
        } catch (InvalidDataException e) {
            System.out.println("Invalid input: " + e.getMessage());
        }
        RescueIncident inc3 = reporter.reportIncident(controller, "Boston", Cobra);

        System.out.println("=== Sorted Pending Incidents ===");
        List<RescueIncident> pending = coordinator.ManageRequest(controller);
        for (RescueIncident inc : pending) {
            System.out.println(inc.getIncidentID() + " -> " + inc.getPriorityLevel()
                    + " (humansInDanger=" + inc.isHumansInDanger() + ")");
        }

        System.out.println("\n=== Suitable Teams for " + inc3.getIncidentID() + " ===");
        for (RescueTeam t : controller.findSuitableTeams(inc3)) {
            System.out.println("Suitable: " + t.getTeamID());
        }

        boolean assigned1 = controller.assignTeam(inc2.getIncidentID(), teamA.getTeamID());
        boolean assigned2 = controller.assignTeam(inc3.getIncidentID(), teamB.getTeamID());
        System.out.println("\nAssigned " + inc2.getIncidentID() + " to TEAM-A: " + assigned1);
        System.out.println("Assigned " + inc3.getIncidentID() + " to TEAM-B: " + assigned2);

        controller.updateIncidentStatus(inc2.getIncidentID(), IncidentStatus.IN_PROGRESS);
        controller.updateIncidentStatus(inc2.getIncidentID(), IncidentStatus.DONE);
        System.out.println("TEAM-A workload after completing " + inc2.getIncidentID()
                + ": " + teamA.getCurrentWorkLoad() + "/" + teamA.getMaxSimulIncidents()
                + " (" + teamA.getStatus() + ")");

        System.out.println("\n" + admin.generateReport(controller));
    }
}
