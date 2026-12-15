import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;




public class Main {
    public static void main(String[] args) {
        RescueController controller = new RescueController();

        Equipment netAndCage = new Equipment("EQ-01", "Trapping Net & Carrier", "Containment");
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

        final String incidentsCsv = "incident_data.csv";
        final String teamsCsv = "team_data.csv";

        try {
            controller.loadTeamsFromCsv(teamsCsv);
            System.out.println("Loaded teams from " + teamsCsv);
        } catch (Exception e) {
            System.out.println("Teams CSV not loaded (" + e.getMessage() + ") - using default teams.");
            controller.registerTeam(teamA);
            controller.registerTeam(teamB);
        }

        try {
            controller.loadIncidentsFromCsv(incidentsCsv);
            System.out.println("Loaded incidents from " + incidentsCsv);
        } catch (Exception e) {
            System.out.println("Incidents CSV not loaded (" + e.getMessage() + ").");
        }

        RescueCoordinator coordinator = new RescueCoordinator("U-02", "Scott", "071-2345678");
        SystemAdmin admin = new SystemAdmin("U-03", "Gideon", "070-3456789");

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            boolean isCoordinator = true;
            while(running) {
                printMenu();
                System.out.print("Choose an option (0-6): ");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1"->{
                        handleReportIncident(controller, scanner);
                    }
                    case "2" -> handlePendingWorkflow(controller, coordinator, scanner, isCoordinator);
                    case "3" -> handleUpdateStatus(controller,scanner);
                    case "4" -> System.out.println("\n" + admin.generateReport(controller));
                    case "5" -> handleConcurrencyDemo(controller);
                    case "6" -> {
                        isCoordinator = !isCoordinator;
                        System.out.println("Switcheroo! Active role: " + (isCoordinator ? "Coordinator" : "Rescue Team"));
                    }
                    case "0" -> {
                        running = false;
                        System.out.println("\nSaving lives today, everyday,,\nU.W.R.M.");
                    }
                    default -> System.out.println("Invalid choice, please enter 0-6");

                }
            }
        }


    }

    private static void printMenu() {
        System.out.println("\n----Urban Wildlife Rescue Management----");
        System.out.println("1:\tReport incident");
        System.out.println("2:\tBrowse pending incidents");
        System.out.println("3:\tUpdate incident status");
        System.out.println("4:\tGenerate summary report");
        System.out.println("5:\tRun concurrency batch test");
        System.out.println("6:\tSwitch Role");
        System.out.println("0:\tExit");
    }

    private static void handleReportIncident(RescueController controller, Scanner scanner) {
        try {
            System.out.println("\n=== REPORTING INCIDENT ===\n");

            System.out.print("Location: ");
            String location = scanner.nextLine();

            System.out.print("Animal Type (BIRD | REPTILE | MAMMAL): ");
            String typeInput = scanner.nextLine().trim().toUpperCase();

            System.out.print("Size (LARGE | MEDIUM | SMALL): ");
            AnimalSize size = AnimalSize.valueOf(scanner.nextLine().trim().toUpperCase());

            System.out.print("Condition (INJURED / TRAPPED / DISPLACED): ");
            IncidentCondition condition = IncidentCondition.valueOf(scanner.nextLine().trim().toUpperCase());

            System.out.print("People in danger? (true/false): ");
            boolean danger = Boolean.parseBoolean(scanner.nextLine().trim());

            System.out.print("Notes (additional information): ");
            String notes = scanner.nextLine();

            System.out.print("Reporter Contact: ");
            String contact = scanner.nextLine();

            System.out.print("Reporter Name: ");
            String name = scanner.nextLine();

            Animal animal = switch (typeInput) {
                case "MAMMAL" -> new Mammal(condition, false, notes, size, danger, true);
                case "BIRD" -> new Bird(condition, false, notes, size, danger, true);
                case "REPTILE" -> new Reptile(condition, false, notes, size, true);
                default -> throw new InvalidDataException("Invalid animal type: " + typeInput);
            };

            RescueIncident created =  controller.reportIncident(location, contact, animal, danger);
            System.out.println("\nCreated Incident: " + created.getIncidentID() + " (" + created.getPriorityLevel() + ")");
            pauseForMenu(scanner);

        }catch (IllegalArgumentException e) {
            System.out.println("Invalid enum value: " + e.getMessage());
        }catch (InvalidDataException ex) {
            System.out.println("Validation Error: " + ex.getMessage());
        }
    }


    private static void handlePendingWorkflow(RescueController controller,
                                              RescueCoordinator coordinator,
                                              Scanner scanner,
                                              boolean isCoordinator) {
        List<RescueIncident> pending = coordinator.ManageRequest(controller);
        if (pending.isEmpty()) {
            System.out.println("No pending incidents.");
            return;
        }

        System.out.println("\n=== BROWSE PENDING INCIDENTS ===\n");
        for (RescueIncident inc : pending) {
            System.out.println(inc.getIncidentID() + " | " + inc.getLocation()
                    + " | " + inc.getPriorityLevel() + " | " + inc.getStatus());
        }

        System.out.print("\nEnter Incident ID to inspect (or 0 to go back): ");
        String id = scanner.nextLine().trim();
        if (id.equals("0") || id.isEmpty()) {
            return;
        }

        RescueIncident selected = pending.stream()
                .filter(i -> i.getIncidentID().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);

        if (selected == null) {
            System.out.println("Incident not found in pending list.");
            return;
        }

        // Step 3: Read incident information
        System.out.println("\n--- Incident Details ---");
        System.out.println("ID: " + selected.getIncidentID());
        System.out.println("Location: " + selected.getLocation());
        System.out.println("Priority: " + selected.getPriorityLevel());
        System.out.println("Status: " + selected.getStatus());
        System.out.println("Public Danger: " + selected.isHumansInDanger());
        System.out.println("Animal: " + selected.getAnimal());

        // Step 4: RescueTeam stops here; Coordinator can accept & assign
        if (!isCoordinator) {
            System.out.println("(Rescue Team view: read-only details complete.)");
            pauseForMenu(scanner);
            return;
        }

        System.out.print("\nAccept request and assign a team? (y/n): ");
        String accept = scanner.nextLine().trim().toLowerCase();
        if (!accept.equals("y") && !accept.equals("yes")) {
            System.out.println("Request left as-is.");
            return;
        }

        List<RescueTeam> suitable = controller.findSuitableTeams(selected);
        if (suitable.isEmpty()) {
            System.out.println("No suitable teams available right now.");
            pauseForMenu(scanner);
            return;
        }

        System.out.println("\n=== ASSIGN TEAM ===\n");

        System.out.println("Suitable teams:");
        for (RescueTeam team : suitable) {
            System.out.println(" - " + team.getTeamID() + " (Workload: "
                    + team.getCurrentWorkLoad() + "/" + team.getMaxSimulIncidents() + ")");
        }

        System.out.print("Enter Team ID to assign: ");
        String teamId = scanner.nextLine().trim();
        boolean assigned = controller.assignTeam(selected.getIncidentID(), teamId);
        System.out.println(assigned ? "Assigned " + teamId + " to " + selected.getIncidentID() + "."
                : "Could not assign team.");
        pauseForMenu(scanner);
    }

    private static void handleUpdateStatus(RescueController controller, Scanner scanner) {
        try {
            System.out.println("\n^_____^ UPDATE INCIDENT DETAILS ^_____^\n");
            System.out.print("Enter Incident ID: ");
            String incidentID =  scanner.nextLine().trim();
            System.out.print("Enter new status (PENDING / ASSIGNED / IN_PROGRESS / DONE: ");
            IncidentStatus status = IncidentStatus.valueOf(scanner.nextLine().trim().toUpperCase());
            controller.updateIncidentStatus(incidentID, status);
            System.out.println("/nStatus update to " + status + ".");
            pauseForMenu(scanner);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status value.");
            pauseForMenu(scanner);
        } catch (Exception e) {
            System.out.println("Could not update status: " + e.getMessage());
            pauseForMenu(scanner);
        }
    }

    private static void handleConcurrencyDemo(RescueController controller) {
        List<RescueController.IncidentRequest> batch = new ArrayList<>();
        batch.add(new RescueController.IncidentRequest(
                "Colombo 03", "077-1112223",
                new Mammal(IncidentCondition.TRAPPED, true, "Concurrent test 1", AnimalSize.MEDIUM, true, false),
                true
        ));
        batch.add(new RescueController.IncidentRequest(
                "Colombo 07", "077-4445556",
                new Bird(IncidentCondition.INJURED, false, "Concurrent test 2", AnimalSize.SMALL, false, true),
                false
        ));

        try {
            List<RescueIncident> created = controller.reportIncidentConcurrently(batch, 2);
            System.out.println("Concurrently created " + created.size() + " incidents.");
            List<List<RescueTeam>> matches = controller.findSuitableTeamsConcurrently(created, 2);
            for (int i = 0; i < created.size(); i++) {
                System.out.println(created.get(i).getIncidentID() + " -> " + matches.get(i).size() + " suitable team(s)");
            }
        } catch (Exception e) {
            System.out.println("Concurrency error: " + e.getMessage());
        }
    }
    private static void pauseForMenu(Scanner scanner) {
        System.out.print("\nPress Enter to continue back to the main menu...");
        scanner.nextLine();
    }

}
