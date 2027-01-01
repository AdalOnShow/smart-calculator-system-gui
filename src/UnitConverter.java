/**
 * UnitConverter class
 * -------------------
 * This class converts values between different units:
 * Celsius to Fahrenheit (temperature), meter to kilometer
 * (distance) and kilogram to gram (weight).
 *
 * Why a separate class:
 * Unit conversion is a different responsibility from arithmetic.
 * Keeping it in its own class follows the project requirement
 * and keeps the Calculator class focused on managing the window.
 * The Converter tab of the GUI calls these methods when the user
 * presses the Convert button.
 *
 * Each method contains exactly one conversion formula, so the
 * formulas are easy to find, check and explain.
 */
public class UnitConverter {

    /**
     * Converts a temperature from Celsius to Fahrenheit.
     * Formula: F = (C x 9 / 5) + 32.
     * Example: 100 degrees Celsius is 212 degrees Fahrenheit,
     * which is the boiling point of water.
     */
    public double celsiusToFahrenheit(double celsius) {
        return (celsius * 9 / 5) + 32;
    }

    /**
     * Converts a distance from meters to kilometers.
     * One kilometer is 1000 meters, so the value is divided
     * by 1000. Example: 1500 meters is 1.5 kilometers.
     */
    public double meterToKilometer(double meter) {
        return meter / 1000;
    }

    /**
     * Converts a weight from kilograms to grams.
     * One kilogram is 1000 grams, so the value is multiplied
     * by 1000. Example: 2.5 kilograms is 2500 grams.
     */
    public double kgToGram(double kg) {
        return kg * 1000;
    }
}
