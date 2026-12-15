public class Bird extends Animal {
    private boolean flightCapable;
    private boolean isRaptor;

    public Bird() {
        setAnimalType(AnimalType.BIRD);
    }

    public Bird(IncidentCondition condition,
                boolean immediateDanger,
                String specialReq,
                AnimalSize animalSize,
                boolean flightCapable,
                boolean isRaptor) {
        super(AnimalType.BIRD, condition, immediateDanger, specialReq, animalSize);
        this.flightCapable = flightCapable;
        this.isRaptor = isRaptor;
    }

    public boolean isFlightCapable() {
        return flightCapable;
    }

    public void setFlightCapable(boolean flightCapable) {
        this.flightCapable = flightCapable;
    }

    public boolean isRaptor() {
        return isRaptor;
    }

    public void setRaptor(boolean raptor) {
        isRaptor = raptor;
    }

    @Override
    public int getRiskScore() {
        int score = baseRiskScore();
        if (isRaptor) {
            score += 20;
        }
        if (flightCapable) {
            score += 10;
        }
        return score;
    }

}
