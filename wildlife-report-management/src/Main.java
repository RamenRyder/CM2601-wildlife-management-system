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


        final String incidentsCsv = "incident_data.csv";
        final String teamsCsv = "team_data.csv";

        try {
            controller.loadTeamsFromCsv(teamsCsv);
            System.out.println("Loaded teams from " + teamsCsv);
        } catch (Exception e) {
            System.out.println("Teams CSV not loaded (" + e.getMessage() + ") - using default teams.");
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
                    case "4" -> {System.out.println("\n" + admin.generateReport(controller));
                    pauseForMenu(scanner);}
                    case "5" -> handleConcurrencyDemo(controller);
                    case "6" -> {
                        isCoordinator = !isCoordinator;
                        System.out.println("Switcheroo! Active role: " + (isCoordinator ? "Coordinator" : "Rescue Team"));
                    }
                    case "0" -> {
                        try {
                            controller.saveAllToCsv(incidentsCsv, teamsCsv);
                            System.out.println("\nSaved data to " + incidentsCsv + " and " + teamsCsv);
                        } catch (StorageException e) {
                            System.out.println("Failed saving CSVs: " + e.getMessage());
                        }
                        running = false;
                        System.out.println("----------------------------------\nU.W.R.M. +_+_+_+_+_+_+_+_+_+_+_+_+\n\"Saving lives today, everyday\"");
                    }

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
        System.out.println("0:\tSave and Exit");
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

            Animal animal;
            switch (typeInput) {
                case "MAMMAL" -> {
                    System.out.print("Is the mammal aggressive? (true/false): ");
                    boolean aggressive = Boolean.parseBoolean(scanner.nextLine().trim());
                    System.out.print("Does it need a sedative? (true/false): ");
                    boolean needSedative = Boolean.parseBoolean(scanner.nextLine().trim());
                    animal = new Mammal(condition, danger, notes, size, aggressive, needSedative);
                }
                case "BIRD" -> {
                    System.out.print("Is the bird flight-capable? (true/false): ");
                    boolean flightCapable = Boolean.parseBoolean(scanner.nextLine().trim());
                    System.out.print("Is it a raptor? (true/false): ");
                    boolean raptor = Boolean.parseBoolean(scanner.nextLine().trim());
                    animal = new Bird(condition, danger, notes, size, flightCapable, raptor);
                }
                case "REPTILE" -> {
                    System.out.print("Is the reptile venomous? (true/false): ");
                    boolean venomous = Boolean.parseBoolean(scanner.nextLine().trim());
                    animal = new Reptile(condition, danger, notes, size, venomous);
                }
                default -> throw new InvalidDataException("Invalid animal type: " + typeInput);
            }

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
        String header = String.format("%-10s | %-12s | %-14s | %-10s | %-10s",
                "ID", "ANIMAL", "LOCATION", "PRIORITY", "STATUS");
        String divider = "-".repeat(header.length());

        System.out.println(header);
        System.out.println(divider);

        for (RescueIncident inc : pending) {
            System.out.printf("%-10s | %-12s | %-14s | %-10s | %-10s%n",
                    inc.getIncidentID(),
                    formatAnimalColumn(inc),
                    inc.getLocation(),
                    inc.getPriorityLevel(),
                    inc.getStatus());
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
        Animal animal = selected.getAnimal();
        String extraTraits = "";
        if (animal instanceof Mammal m) {
            extraTraits = String.format(" | Aggressive: %s | Sedative: %s", m.isAggressive(), m.isNeedOfSedative());
        } else if (animal instanceof Bird b) {
            extraTraits = String.format(" | Flight-Capable: %s | Raptor: %s", b.isFlightCapable(), b.isRaptor());
        } else if (animal instanceof Reptile r) {
            extraTraits = String.format(" | Venomous: %s", r.isVenomous());
        }
        String animalSummary = (animal == null)
                ? "UNKNOWN"
                : String.format("%s | Size: %s | Condition: %s",
                animal.getAnimalType() != null ? animal.getAnimalType().name() : animal.getClass().getSimpleName().toUpperCase(),
                animal.getAnimalSize(),
                animal.getCondition());


        System.out.println("\n--- Incident Details ---");
        System.out.printf("%-15s: %s%n", "ID", selected.getIncidentID());
        System.out.printf("%-15s: %s%n", "Animal", animalSummary);
        System.out.printf("%-15s: %s%n", "Location", selected.getLocation());
        System.out.printf("%-15s: %s%n", "Priority", selected.getPriorityLevel());
        System.out.printf("%-15s: %s%n", "Status", selected.getStatus());
        System.out.printf("%-15s: %s%n", "Public Danger", selected.isHumansInDanger());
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

        String teamHeader = String.format("%-10s | %-10s | %-8s | %-21s | %-30s | %-24s",
                "TEAM ID", "WORKLOAD", "MEMBERS", "CATEGORIES", "SKILLS", "EQUIPMENT");
        String teamDivider = "-".repeat(teamHeader.length());

        System.out.println(teamHeader);
        System.out.println(teamDivider);

        for (RescueTeam team : suitable) {
            int memberCount = team.getMembers() != null ? team.getMembers().size() : 0;

            String categories = (team.getSupportedCategories() == null || team.getSupportedCategories().isEmpty())
                    ? "None"
                    : String.join(", ", team.getSupportedCategories().stream()
                    .map(Enum::name)
                    .toList());

            String skills = (team.getSkills() == null || team.getSkills().isEmpty())
                    ? "None"
                    : String.join(", ", team.getSkills());

            String equipmentList = (team.getEquipment() == null || team.getEquipment().isEmpty())
                    ? "None"
                    : String.join(", ", team.getEquipment().stream()
                    .map(eq -> eq.getName() != null ? eq.getName() : eq.toString())
                    .toList());

            String workload = team.getCurrentWorkLoad() + "/" + team.getMaxSimulIncidents();

            System.out.printf("%-10s | %-10s | %-8d | %-21s | %-30s | %-24s%n",
                    team.getTeamID(),
                    workload,
                    memberCount,
                    categories,
                    skills,
                    equipmentList);
        }

        System.out.print("\nEnter Team ID to assign: ");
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

    private static String formatAnimalColumn(RescueIncident inc) {
        if (inc.getAnimal() == null) {
            return "UNKNOWN";
        }
        if (inc.getAnimal().getAnimalType() != null) {
            return inc.getAnimal().getAnimalType().name();
        }
        return inc.getAnimal().getClass().getSimpleName().toUpperCase();
    }

}
