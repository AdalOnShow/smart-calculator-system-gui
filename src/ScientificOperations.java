/**
 * ScientificOperations class
 * --------------------------
 * This class contains scientific operations: square, square root,
 * power, and the trigonometric functions sin, cos and tan.
 * It uses Java's built-in Math class for these calculations.
 * Angles are taken in degrees, because that is what we use in class.
 */
public class ScientificOperations {

    // Returns the square of a number (number x number)
    public double square(double a) {
        return a * a;
    }

    // Returns the square root of a number.
    // A negative number has no real square root, so it throws an exception.
    public double squareRoot(double a) {
        if (a < 0) {
            throw new IllegalArgumentException(
                    "Cannot find the square root of a negative number.");
        }
        return Math.sqrt(a);
    }

    // Returns base raised to the power of exponent (base ^ exponent)
    public double power(double base, double exponent) {
        return Math.pow(base, exponent);
    }

    // Returns the sine of an angle given in degrees.
    // Math.sin() works with radians, so we convert degrees to radians first.
    public double sin(double degrees) {
        return Math.sin(Math.toRadians(degrees));
    }

    // Returns the cosine of an angle given in degrees
    public double cos(double degrees) {
        return Math.cos(Math.toRadians(degrees));
    }

    // Returns the tangent of an angle given in degrees
    public double tan(double degrees) {
        return Math.tan(Math.toRadians(degrees));
    }
}
