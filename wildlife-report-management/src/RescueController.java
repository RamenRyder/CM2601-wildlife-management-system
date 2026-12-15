import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;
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

    public RescueIncident reportIncident(String location, String reporterContact, Animal animal) throws InvalidDataException {
        return reportIncident(location, reporterContact, animal, false);
    }

    public RescueIncident reportIncident(String location,
                                         String reporterContact,
                                         Animal animal,
                                         boolean humansInDanger) throws InvalidDataException {
        if (location == null || location.trim().isEmpty()) {
            throw new InvalidDataException("Location cannot be empty.");
        }
        if (reporterContact == null || reporterContact.trim().isEmpty()) {
            throw new InvalidDataException("Contact cannot be empty.");
        }
        if (animal == null) {
            throw new InvalidDataException("Animal cannot be null.");
        }

        String ID = String.format("INC-%03d", incidentCounter++);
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
                        .comparing((RescueIncident inc) -> priorityRank(inc.getPriorityLevel()), Comparator.reverseOrder())
                        .thenComparing((RescueIncident inc) -> inc.isHumansInDanger(), Comparator.reverseOrder())
                        .thenComparingInt((RescueIncident inc) -> inc.getAnimal() != null ? inc.getAnimal().getRiskScore() : 0)
                        .thenComparing(RescueIncident::getIncidentID))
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
        sb.append(String.format("%-18s: %d%n", "Total Incidents", incidents.size()));
        sb.append(String.format("%-18s: %d%n%n", "Total Teams", teams.size()));

        String incHeader = String.format("%-10s | %-12s | %-15s | %-10s | %-12s | %-14s | %-13s",
                "ID", "ANIMAL", "LOCATION", "PRIORITY", "STATUS", "PUBLIC DANGER", "ASSIGNED TEAM");
        String incDivider = "-".repeat(incHeader.length());

        sb.append("-- Incidents ").append("-".repeat(Math.max(0, incHeader.length() - 12))).append("\n");
        sb.append(incHeader).append("\n");
        sb.append(incDivider).append("\n");

        for (RescueIncident inc : incidents) {
            Animal animal = inc.getAnimal();
            String animalLabel = "UNKNOWN";
            if (animal != null) {
                animalLabel = animal.getAnimalType() != null
                        ? animal.getAnimalType().name()
                        : animal.getClass().getSimpleName().toUpperCase();
            }

            String assigned = (inc.getAssignedTeamID() == null || inc.getAssignedTeamID().isEmpty())
                    ? "NONE"
                    : inc.getAssignedTeamID();

            sb.append(String.format("%-10s | %-12s | %-15s | %-10s | %-12s | %-14s | %-13s%n",
                    inc.getIncidentID(),
                    animalLabel,
                    inc.getLocation(),
                    inc.getPriorityLevel(),
                    inc.getStatus(),
                    inc.isHumansInDanger(),
                    assigned));
        }

        String teamHeader = String.format("%-10s | %-12s | %-10s | %-8s",
                "TEAM ID", "STATUS", "WORKLOAD", "MEMBERS");
        String teamDivider = "-".repeat(teamHeader.length());

        sb.append("\n-- Teams ").append("-".repeat(Math.max(0, teamHeader.length() - 8))).append("\n");
        sb.append(teamHeader).append("\n");
        sb.append(teamDivider).append("\n");

        for (RescueTeam team : teams) {
            int memberCount = team.getMembers() != null ? team.getMembers().size() : 0;
            String workload = team.getCurrentWorkLoad() + "/" + team.getMaxSimulIncidents();

            sb.append(String.format("%-10s | %-12s | %-10s | %-8d%n",
                    team.getTeamID(),
                    team.getStatus(),
                    workload,
                    memberCount));
        }

        return sb.toString();
    }

    private Animal buildAnimal(AnimalType type, IncidentCondition cond, AnimalSize size, boolean b1, boolean b2) {
        switch (type) {
            case BIRD: return new Bird(cond, false, "CSV import", size, b1, b2);
            case MAMMAL: return new Mammal(cond, b1, "CSV import", size, b1, b2);
            case REPTILE: return new Reptile(cond, false, "CSV import", size, b1);
            default: throw new IllegalArgumentException("Unsupported type: " + type);
        }
    }

    private List<String> readLines(String filePath) throws StorageException {
        try {
            return java.nio.file.Files.readAllLines(java.nio.file.Paths.get(filePath));
        } catch (java.io.IOException e) {
            throw new StorageException("Failed reading file: " + filePath, e);
        }
    }

    private void writeLines(String filePath, List<String> lines) throws StorageException {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(filePath);
            if (path.getParent() != null) java.nio.file.Files.createDirectories(path.getParent());
            java.nio.file.Files.write(path, lines);
        } catch (java.io.IOException e) {
            throw new StorageException("Failed writing file: " + filePath, e);
        }
    }

    private List<String> splitPipeList(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        for (String s : raw.trim().split("\\|")) {
            if (!s.trim().isEmpty()) out.add(s.trim());
        }
        return out;
    }

    private String joinPipe(List<?> items) {
        if (items == null || items.isEmpty()) return "";
        List<String> str = new ArrayList<>();
        for (Object o : items) str.add(String.valueOf(o));
        return String.join("|", str);
    }

    private String escapeCsv(String val) {
        return val == null ? "" : val.replace(",", " ");
    }

    private void syncIncidentCounter(String id) {
        if (id == null) {
            return;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)$").matcher(id.trim());
        if (matcher.find()) {
            try {
                int num = Integer.parseInt(matcher.group(1));
                if (num >= incidentCounter) {
                    incidentCounter = num + 1;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public void loadTeamsFromCsv(String filePath) throws StorageException, InvalidDataException {
        List<String> lines =  readLines(filePath);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length < 7) {
                throw new InvalidDataException("Incorrect Team CSV row at line " + (i+1));
            }
            String teamID = p[0].trim();
            if (teamID.isEmpty() || findTeamById(teamID) != null) {
                throw new InvalidDataException("Invalid or duplicate team ID at line " + (i+1));
            }
            TeamStatus status;
            int maxSim, workload;
            try{
                status = TeamStatus.valueOf(p[1].trim().toUpperCase());
                maxSim = Integer.parseInt(p[2].trim());
                workload = Integer.parseInt(p[3].trim());
            } catch (IllegalArgumentException e) {
                throw new InvalidDataException("Invalid Team number/status at line " + (i+1),e);
            }
            if (maxSim <= 0 || workload < 0 || workload > maxSim) {
                throw new InvalidDataException("Invalid Team capacity/Workload at line " + (i+1));
            }
            List<AnimalType> types = new ArrayList<>();
            if (!p[4].trim().isEmpty()){
                for (String type : p[4].trim().split("\\|")) {
                    types.add(parseAnimalTypeStrict(type));
                }
            }
            List <String> caps =  splitPipeList(p[5]);
            List <String> members = splitPipeList(p[6]);
            teams.add(new RescueTeam(teamID, members, types, caps, new ArrayList<>(), status, maxSim, workload));
        }
    }


    public void loadIncidentsFromCsv(String filePath) throws StorageException, InvalidDataException {
        List<String> lines =  readLines(filePath);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] p = line.split(",", -1);
            if (p.length < 12) {
                throw new InvalidDataException("Incorrect Incident CSV row at line " + (i+1));
            }
            String ID = p[0].trim();
            String location = p[1].trim();
            String contact = p[2].trim();

            if (ID.isEmpty() || findIncidentByID(ID) != null) {
                throw new InvalidDataException("Invalid or Duplicate Incident ID at line " + (i+1));
            }
            if (location.isEmpty()) {
                throw new InvalidDataException("Missing location at line " + (i+1));
            }
            AnimalType animalType = parseAnimalTypeStrict(p[3]);
            IncidentCondition condition;
            AnimalSize size;
            PriorityLevel priority;
            IncidentStatus status;

            try{
                condition = IncidentCondition.valueOf(p[4].trim().toUpperCase());
                size = AnimalSize.valueOf(p[5].trim().toUpperCase());
                priority = PriorityLevel.valueOf(p[6].trim().toUpperCase());
                status = IncidentStatus.valueOf(p[7].trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new InvalidDataException("Invalid enum in Incident CSV at line " + (i+1), e);
            }
            String assignedTeamID = p[8].trim().isEmpty() ? "NONE" : p[8].trim();
            boolean danger = Boolean.parseBoolean(p[9].trim());
            boolean b1 =  Boolean.parseBoolean(p[10].trim());
            boolean b2 =  Boolean.parseBoolean(p[11].trim());

            Animal animal = buildAnimal(animalType, condition, size, b1, b2);
            RescueIncident inc = new RescueIncident(ID, location, contact, priority, status, assignedTeamID, animal, danger);
            incidents.add(inc);
            syncIncidentCounter(ID);
        }
    }

    public void saveAllToCsv(String incidentsPath, String teamsPath) throws StorageException {
        List<String> incLines = new ArrayList<>();
        incLines.add("incidentId,location,reporterContact,animalType,condition,size,priority,status,assignedTeamId,humansInDanger,trait1,trait2");
        for (RescueIncident inc : incidents) {
            Animal a = inc.getAnimal();
            String t1= "false", t2 = "false";

            if (a instanceof Bird) {
                t1 = String.valueOf(((Bird) a).isFlightCapable());
                t2 = String.valueOf(((Bird) a).isRaptor());
            } else if (a instanceof Mammal) {
                t1 = String.valueOf(((Mammal) a). isAggressive());
                t2 = String.valueOf(((Mammal) a).isNeedOfSedative());

            } else if (a instanceof Reptile) {
                t1 = String.valueOf(((Reptile) a).isVenomous());
            }
            incLines.add(String.join(",",
                    inc.getIncidentID(),
                    escapeCsv(inc.getLocation()),
                    escapeCsv(inc.getReporterContact()),
                    inc.getAnimal().getAnimalType().name(),
                    a.getCondition().name(),
                    a.getAnimalSize().name(),
                    inc.getPriorityLevel().name(),
                    inc.getStatus().name(),
                    inc.getAssignedTeamID() == null ? "NONE" : inc.getAssignedTeamID(),
                    String.valueOf(inc.isHumansInDanger()),
                    t1, t2
            ));
        }
        writeLines(incidentsPath, incLines);

        List<String> teamLines = new ArrayList<>();
        teamLines.add("teamId,status,maxSimulIncidents,currentWorkLoad,supportedTypes,capabilities,members");
        for (RescueTeam t : teams) {
            teamLines.add(String.join(",",
                    t.getTeamID(),
                    t.getStatus().name(),
                    String.valueOf(t.getMaxSimulIncidents()),
                    String.valueOf(t.getCurrentWorkLoad()),
                    joinPipe(t.getSupportedCategories()),
                    joinPipe(t.getSkills()),
                    joinPipe(t.getMembers())
            ));
        }
        writeLines(teamsPath, teamLines);
    }
    public String generateCompletedAndPendingReport() {
        StringBuilder sb = new StringBuilder("=== COMPLETED & PENDING INCIDENTS REPORT ===\n");
        sb.append("-- COMPLETED (DONE) --\n");
        for (RescueIncident inc : incidents) {
            if (inc.getStatus() == IncidentStatus.DONE) {
                sb.append(inc.getIncidentID()).append(" | ").append(inc.getLocation())
                        .append(" | ").append(inc.getPriorityLevel())
                        .append(" | Team: ").append(inc.getAssignedTeamID()).append("\n");
            }
        }
        sb.append("-- PENDING / ACTIVE --\n");
        for (RescueIncident inc : incidents) {
            if (inc.getStatus() != IncidentStatus.DONE) {
                sb.append(inc.getIncidentID()).append(" | ").append(inc.getLocation())
                        .append(" | ").append(inc.getPriorityLevel())
                        .append(" | ").append(inc.getStatus())
                        .append(" | Team: ").append(inc.getAssignedTeamID()).append("\n");
            }
        }
        return sb.toString();
    }


    //Validators
    private void validateIncidentInput(String location, Animal animal) throws InvalidDataException {
        if (location == null || location.trim().isEmpty()) {
            throw new InvalidDataException("Invalid: location is required and cannot be blank.");
        }
        if (animal ==  null) {
            throw new InvalidDataException("Invalid: animal detail is required for a rescue operation.");
        }
        if (animal.getCondition() == null || animal.getAnimalSize() ==  null) {
            throw new InvalidDataException("Invalid: animal condition and size must be specified.");
        }
    }

    public void registerTeamChecked(RescueTeam team) throws InvalidDataException {
        if (team == null) {
            throw new InvalidDataException("Invalid: Rescue Team name cannot be empty.");
        }
        if (team.getTeamID() == null || team.getTeamID().trim().isEmpty()) {
            throw new InvalidDataException("Team ID is required.");
        }
        if (team.getMaxSimulIncidents() <= 0) {
            throw new InvalidDataException("Team max simultaneous incidents must be greater than 0.");
        }
        if (findTeamById(team.getTeamID()) != null) {
            throw new InvalidDataException("Duplicate team ID detected: " + team.getTeamID());
        }
        teams.add(team);
    }

    public PriorityLevel parsePriorityStrict(String rawPriority) throws InvalidDataException {
        if (rawPriority == null || rawPriority.trim().isEmpty()) {
            throw new InvalidDataException("Invalid: Priority level cannot be empty.");
        }
        try {
            return PriorityLevel.valueOf(rawPriority.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("Invalil priority level: " + rawPriority, e);
        }
    }
    public AnimalType parseAnimalTypeStrict(String rawType)  throws InvalidDataException {
        if (rawType == null || rawType.trim().isEmpty()) {
            throw new InvalidDataException("Invalid: Animal type cannot be empty.");
        }
        try {
            return AnimalType.valueOf(rawType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("Invalid animal type: " + rawType, e);
        }
    }


    //Concurrency
    private final Object stateLock = new Object();
    public record IncidentRequest(String location, String contact, Animal animal, boolean humansInDanger) {}
    /**
     * Processes multiple incoming incident reports concurrently and returns created incidents
     */
    public List<RescueIncident> reportIncidentConcurrently (List<IncidentRequest> requests, int poolSize)
        throws InterruptedException, ExecutionException {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }
        int threads = Math.max(1, Math.min(poolSize, requests.size()));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<RescueIncident>> futures = new ArrayList<>();

        try{
            for (IncidentRequest req: requests) {
                Callable<RescueIncident> task = () -> {
                    RescueIncident created = reportIncident(
                            req.location(),
                            req.contact(),
                            req.animal(),
                            req.humansInDanger()
                    );
                    synchronized (stateLock) {
                        created.setPriorityLevel(calculatePriority(created));
                    }
                    return created;
                };
                futures.add(pool.submit(task));
            }
            List<RescueIncident> results = new ArrayList<>();
            for (Future<RescueIncident> future: futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            pool.shutdown();
        }
    }

    /**
     * Finds suitable teams concurrently across a list of incidents.
     */
    public List<List<RescueTeam>> findSuitableTeamsConcurrently(List<RescueIncident> targetIncidents, int poolSize)
    throws InterruptedException, ExecutionException {
        if (targetIncidents == null || targetIncidents.isEmpty()) {
            return new ArrayList<>();
        }
        int threads = Math.max(1, Math.min(poolSize, targetIncidents.size()));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<List<RescueTeam>>> futures = new ArrayList<>();

        try {
            for (RescueIncident inc : targetIncidents) {
                futures.add(pool.submit(() -> {
                    synchronized (stateLock) {
                        return findSuitableTeams(inc);
                    }
                }));
            }
            List<List<RescueTeam>> results = new ArrayList<>();
            for (Future<List<RescueTeam>> future: futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            pool.shutdown();
        }
    }

}
