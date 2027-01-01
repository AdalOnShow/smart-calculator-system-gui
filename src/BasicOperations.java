/**
 * BasicOperations class
 * ---------------------
 * This class contains the four basic arithmetic operations:
 * addition, subtraction, multiplication and division.
 * Each method takes two numbers and returns the result.
 */
public class BasicOperations {

    // Returns the sum of two numbers
    public double add(double a, double b) {
        return a + b;
    }

    // Returns the difference of two numbers
    public double subtract(double a, double b) {
        return a - b;
    }

    // Returns the product of two numbers
    public double multiply(double a, double b) {
        return a * b;
    }

    // Returns the division of two numbers.
    // Division by zero is not possible, so it throws an exception.
    // The Calculator class catches this exception and shows a message.
    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero.");
        }
        return a / b;
    }
}
