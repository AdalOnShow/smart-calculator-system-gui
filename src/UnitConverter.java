/**
 * UnitConverter class
 * -------------------
 * This class converts a value from one unit to another:
 * Celsius to Fahrenheit, Meter to Kilometer and KG to Gram.
 */
public class UnitConverter {

    // Converts temperature from Celsius to Fahrenheit
    // Formula: F = (C x 9/5) + 32
    public double celsiusToFahrenheit(double celsius) {
        return (celsius * 9 / 5) + 32;
    }

    // Converts length from Meter to Kilometer (1000 meter = 1 kilometer)
    public double meterToKilometer(double meter) {
        return meter / 1000;
    }

    // Converts weight from Kilogram to Gram (1 kg = 1000 gram)
    public double kgToGram(double kg) {
        return kg * 1000;
    }
}
