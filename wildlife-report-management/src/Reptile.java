public class Reptile extends Animal{
    private boolean isVenomous;

    public Reptile() {
        setAnimalType(AnimalType.REPTILE);
    }

    public Reptile(IncidentCondition incidentCondition,
                   boolean immediateDanger,
                   String specialReq,
                   AnimalSize animalSize,
                   boolean isVenomous) {
        super(AnimalType.REPTILE, incidentCondition, immediateDanger, specialReq, animalSize);
        this.isVenomous = isVenomous;
    }

    public boolean isVenomous() {
        return isVenomous;
    }

    public void setVenomous(boolean venomous) {
        isVenomous = venomous;
    }

    @Override
    public int getRiskScore() {
        int score = baseRiskScore();
        if (isVenomous) {
            score += 35;
        }
        return score;
    }
}
