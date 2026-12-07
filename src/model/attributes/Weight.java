package model.attributes;
import exceptions.InvalidAttributeException;

public class Weight {
    private double value;

    public Weight(double value) {
        setValue(value);
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        if (value < 0) {
            throw new InvalidAttributeException("вес не может быть отрицательным");
        }
        this.value = value;
    }

    @Override
    public String toString() {
        return String.format("%.2f кг", value);
    }
}
