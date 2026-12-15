public class Bird extends Animal {
    private boolean flightCapable;
    private boolean raptor;

    public Bird() {
        setAnimalType(AnimalType.BIRD);
    }

    public Bird(IncidentCondition condition,
                boolean immediateDanger,
                String specialReq,
                AnimalSize animalSize,
                boolean flightCapable,
                boolean raptor) {
        super(AnimalType.BIRD, condition, immediateDanger, specialReq, animalSize);
        this.flightCapable = flightCapable;
        this.raptor = raptor;
    }

    public boolean isFlightCapable() {
        return flightCapable;
    }

    public void setFlightCapable(boolean flightCapable) {
        this.flightCapable = flightCapable;
    }

    public boolean isRaptor() {
        return raptor;
    }

    public void setRaptor(boolean raptor) {
        this.raptor = raptor;
    }

    @Override
    public int getRiskScore() {
        int score = baseRiskScore();
        if (raptor) {
            score += 20;
        }
        if (!flightCapable) {
            score += 10;
        }
        return score;
    }
}