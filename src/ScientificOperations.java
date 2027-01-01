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

    // Returns the percentage value of a number (50 becomes 0.5)
    public double percent(double a) {
        return a / 100;
    }

    // Returns the factorial of a whole number: 5! = 5 x 4 x 3 x 2 x 1 = 120.
    // A loop multiplies all the numbers from 1 up to the given number.
    public double factorial(double a) {
        if (a < 0 || a != Math.rint(a)) {
            throw new IllegalArgumentException(
                    "Factorial needs a whole number that is not negative.");
        }
        double result = 1;
        for (int i = 2; i <= a; i++) {
            result = result * i;
        }
        return result;
    }

    // Returns the logarithm of a number with base 10 (log of 100 is 2)
    public double log(double a) {
        if (a <= 0) {
            throw new IllegalArgumentException(
                    "Logarithm needs a number greater than zero.");
        }
        return Math.log10(a);
    }

    // Returns the natural logarithm of a number (base e)
    public double ln(double a) {
        if (a <= 0) {
            throw new IllegalArgumentException(
                    "Logarithm needs a number greater than zero.");
        }
        return Math.log(a);
    }

    // Returns the reciprocal of a number, that is 1 divided by the number
    public double reciprocal(double a) {
        if (a == 0) {
            throw new IllegalArgumentException(
                    "Cannot divide 1 by zero.");
        }
        return 1 / a;
    }
}
