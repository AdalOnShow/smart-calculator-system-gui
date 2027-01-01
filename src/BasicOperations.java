/**
 * BasicOperations class
 * ---------------------
 * This class contains the four basic arithmetic operations:
 * addition, subtraction, multiplication and division.
 *
 * Why a separate class:
 * The project requirement asks for separate classes for separate
 * responsibilities. Keeping the basic operations in their own
 * class makes the code organized and easy to explain: the
 * Calculator class manages the window and the user input, and
 * whenever it needs a basic calculation, it calls a method
 * from this class instead of calculating by itself.
 *
 * Why double is used:
 * All methods take and return double values, not int, because
 * calculator results are often decimal numbers. For example,
 * 10 divided by 3 is 3.3333, which an int could not store.
 */
public class BasicOperations {

    /**
     * Adds two numbers and returns the sum.
     * Example: add(20, 30) returns 50.
     */
    public double add(double a, double b) {
        return a + b;
    }

    /**
     * Subtracts the second number from the first number.
     * Example: subtract(30, 20) returns 10.
     */
    public double subtract(double a, double b) {
        return a - b;
    }

    /**
     * Multiplies two numbers and returns the product.
     * Example: multiply(6, 7) returns 42.
     */
    public double multiply(double a, double b) {
        return a * b;
    }

    /**
     * Divides the first number by the second number.
     * Example: divide(10, 4) returns 2.5.
     *
     * Division by zero is mathematically undefined, so this
     * method checks for it first. If the second number is zero,
     * it throws an IllegalArgumentException instead of returning
     * a wrong result. The Calculator class catches this exception
     * with try-catch and shows "Error" on the display, so the
     * program never crashes because of a wrong input.
     */
    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException(
                    "Cannot divide by zero.");
        }
        return a / b;
    }
}
