public abstract class Animal {
    private AnimalType animalType;
    private IncidentCondition condition;
    private boolean immediateDanger;
    private String specialReq;
    private AnimalSize  animalSize;

    public Animal() {
    }

    public Animal(AnimalType animalType,
                  IncidentCondition condition,
                  boolean immediateDanger,
                  String specialReq,
                  AnimalSize animalSize) {
        this.animalType = animalType;
        this.condition = condition;
        this.immediateDanger = immediateDanger;
        this.specialReq = specialReq;
        this.animalSize = animalSize;
    }

    public AnimalType getAnimalType() {
        return animalType;
    }
    public void setAnimalType(AnimalType animalType) {
        this.animalType = animalType;
    }

    public IncidentCondition getCondition() {
        return condition;
    }
    public void setCondition(IncidentCondition condition) {
        this.condition = condition;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }
    public void setImmediateDanger(boolean immediateDanger) {
        this.immediateDanger = immediateDanger;
    }

    public String getSpecialReq() {
        return specialReq;
    }
    public void setSpecialReq(String specialReq) {
        this.specialReq = specialReq;
    }

    public AnimalSize getAnimalSize() {
        return animalSize;
    }
    public void setAnimalSize(AnimalSize animalSize) {
        this.animalSize = animalSize;
    }

    protected int baseRiskScore() {
        int score = 0;
        if (condition != null) {
            switch (condition) {
                case INJURED:
                    score += 30;
                    break;
                case TRAPPED:
                    score += 25;
                    break;
                case DISPLACED:
                    score += 20;
                    break;
                case ABANDONED:
                    score += 10;
                    break;
            }
        }

        if (immediateDanger) {
            score += 30;

        }

        if (animalSize != null) {
            switch (animalSize) {
                case LARGE:
                    score += 20;
                    break;
                case MEDIUM:
                    score += 10;
                    break;
                case SMALL:
                    score += 5;
                    break;
            }
        }
        return score;
    }

    public abstract int getRiskScore();
}
