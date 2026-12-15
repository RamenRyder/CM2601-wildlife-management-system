public class Mammal extends Animal {
    private boolean isAggressive;
    private boolean needSedative;

    public Mammal() {
        setAnimalType(AnimalType.MAMMAL);
    }

    public Mammal(IncidentCondition incidentCondition,
                  boolean immediateDanger,
                  String specialReq,
                  AnimalSize animalSize,
                  boolean isAggressive,
                  boolean needSedative) {
        super(AnimalType.MAMMAL, incidentCondition, immediateDanger, specialReq, animalSize);
        this.isAggressive = isAggressive;
        this.needSedative = this.needSedative;
    }

    public boolean isAggressive() {
        return isAggressive;
    }

    public void setAggressive(boolean aggressive) {
        isAggressive = aggressive;
    }

    public boolean isNeedOfSedative() {
        return needSedative;
    }

    public void setNeedOfSedative(boolean needOfSedative) {
        needSedative = needOfSedative;
    }

    @Override
    public int getRiskScore() {
        int score =  baseRiskScore();
        if (isAggressive) {
            score += 25;
        }
        if (needSedative) {
            score += 15;
        }
        return score;
    }

}
