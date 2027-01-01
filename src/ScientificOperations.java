/**
 * ScientificOperations class
 * --------------------------
 * This class contains the scientific operations of the
 * calculator: square, square root, power, the trigonometric
 * functions sin, cos and tan, and the extra operations percent,
 * factorial, log, ln and reciprocal.
 *
 * Why a separate class:
 * Scientific operations are a different responsibility from
 * basic arithmetic, so the project requirement keeps them in
 * their own class. The Calculator class calls these methods
 * when the user presses a scientific button.
 *
 * How the calculations are done:
 * Most methods use Java's built-in Math class, which already
 * provides correct and fast implementations of sqrt, pow, sin,
 * cos, tan and logarithms. There is no need to write these
 * formulas by hand.
 *
 * Angles are taken in degrees, because that is what we use in
 * class and on a normal calculator. The Math class works with
 * radians, so sin, cos and tan first convert degrees to radians
 * with Math.toRadians().
 *
 * Invalid inputs, such as the square root of a negative number,
 * throw an IllegalArgumentException. The Calculator class
 * catches it and shows "Error" instead of crashing.
 */
public class ScientificOperations {

    /**
     * Returns the square of a number, that is the number
     * multiplied by itself. Example: square(9) returns 81.
     */
    public double square(double a) {
        return a * a;
    }

    /**
     * Returns the square root of a number using Math.sqrt().
     * Example: squareRoot(16) returns 4.
     * A negative number has no real square root, so this method
     * throws an exception for negative input.
     */
    public double squareRoot(double a) {
        if (a < 0) {
            throw new IllegalArgumentException(
                    "Cannot find the square root of a negative number.");
        }
        return Math.sqrt(a);
    }

    /**
     * Returns the base raised to the power of the exponent,
     * using Math.pow(). Example: power(2, 10) returns 1024.
     * This is the x^y button of the calculator.
     */
    public double power(double base, double exponent) {
        return Math.pow(base, exponent);
    }

    /**
     * Returns the sine of an angle given in degrees.
     * Math.sin() expects radians, so the angle is converted
     * first. Example: sin(30) returns 0.5.
     */
    public double sin(double degrees) {
        return Math.sin(Math.toRadians(degrees));
    }

    /**
     * Returns the cosine of an angle given in degrees.
     * Example: cos(60) returns 0.5.
     */
    public double cos(double degrees) {
        return Math.cos(Math.toRadians(degrees));
    }

    /**
     * Returns the tangent of an angle given in degrees.
     * Example: tan(45) returns 1.
     */
    public double tan(double degrees) {
        return Math.tan(Math.toRadians(degrees));
    }

    /**
     * Returns the percentage value of a number, which is the
     * number divided by 100. Example: percent(50) returns 0.5.
     */
    public double percent(double a) {
        return a / 100;
    }

    /**
     * Returns the factorial of a whole number.
     * Factorial means multiplying all whole numbers from 1 up to
     * the given number: 5! = 5 x 4 x 3 x 2 x 1 = 120.
     *
     * How it works: a loop starts the result at 1 and multiplies
     * it by every number from 2 up to the given number.
     * Factorial is only defined for whole numbers that are not
     * negative, so other inputs throw an exception.
     */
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

    /**
     * Returns the logarithm of a number with base 10, using
     * Math.log10(). Example: log(100) returns 2, because
     * 10 to the power 2 is 100.
     * Logarithm is only defined for numbers greater than zero.
     */
    public double log(double a) {
        if (a <= 0) {
            throw new IllegalArgumentException(
                    "Logarithm needs a number greater than zero.");
        }
        return Math.log10(a);
    }

    /**
     * Returns the natural logarithm of a number, which is the
     * logarithm with base e, using Math.log().
     * Like log, it needs a number greater than zero.
     */
    public double ln(double a) {
        if (a <= 0) {
            throw new IllegalArgumentException(
                    "Logarithm needs a number greater than zero.");
        }
        return Math.log(a);
    }

    /**
     * Returns the reciprocal of a number, that is 1 divided by
     * the number. Example: reciprocal(4) returns 0.25.
     * This is the 1/x button. Zero has no reciprocal, because
     * dividing by zero is undefined, so it throws an exception.
     */
    public double reciprocal(double a) {
        if (a == 0) {
            throw new IllegalArgumentException(
                    "Cannot divide 1 by zero.");
        }
        return 1 / a;
    }
}
