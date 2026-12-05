package com.pup.dit.lambda;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/**
 * HANDS-ON ACTIVITY: Lambda Expressions and Function
 *
 * Name: KIM PHILLIP G. ANDADOR     Section: DIT 3-1   Score: ______ / 40
 *
 * HOW TO WORK
 *  1. Read the whole file first. Everything marked TODO is for you to write.
 *  2. Do the tasks in order. Run the program after EACH task.
 *  3. Compare your output with the "Expected" lines. Fix any difference before moving on.
 *  4. Do not change the interfaces that are already written for you.
 *
 * LAMBDA RECIPE:      (inputs) -> what to do
 *   - no inputs:        ()  -> ...
 *   - one input:        x   -> ...        (parentheses are optional)
 *   - two or more:      (a, b) -> ...     (parentheses are required)
 *   - many statements:  (a, b) -> { ...; return result; }
 *
 * FUNCTION RECIPE:    Function<InputType, OutputType> name = input -> output;
 *                     name.apply(value)  gives you the output.
 *
 * POINTS: Part A = 12, Part B = 15, Part C = 8, Code quality = 5, Bonus = 2 (extra)
 */
public class LambdaFunctionActivity {

    // =========================================================
    // Interfaces for PART A (already written, do not change)
    // =========================================================
    @FunctionalInterface
    interface Greeter {
        void greet();
    }

    @FunctionalInterface
    interface Tripler {
        int triple(int n);
    }

    @FunctionalInterface
    interface MathOp {
        double arithmetics(double a, double b);
    }

    @FunctionalInterface
    interface GradeConverter {
        String convert(int score);
    }

    // =========================================================
    // PART C helper: YOU write this method (see Part C below)
    // =========================================================
    
    static void showAll(List<String> items, Function<String, String> transformer) {
        for (String item : items) {
            System.out.println(transformer.apply(item));
        }
    }


    public static void main(String[] args) {

        // #########################################################
        // PART A: Lambda forms with your own interfaces (12 points)
        // #########################################################

        System.out.println("=== PART A ===");
        
        Greeter hello = () -> System.out.println("Hello from a lambda!");
        hello.greet();
        
        Tripler tripler = (n) -> n * 3;
        tripler.triple(7);
        
        MathOp sumOp = (a, b) -> a + b;
        MathOp diffOp = (a, b) -> a - b;
        MathOp prodOp = (a, b) -> a * b;
        MathOp quotOp = (a, b) -> a / b;
        
        System.out.println("Sum: " + sumOp.arithmetics(10, 20));
        System.out.println("Difference: " + diffOp.arithmetics(10, 20));
        System.out.println("Product: " + prodOp.arithmetics(10, 20));
        System.out.println("Quotient: " + quotOp.arithmetics(10, 20));

        GradeConverter converter = (score) -> {
        							if (score >= 90) {
        								return "A";
        							} else if(score >= 80) {
        								return "B";
        							} else if(score >= 75) {
        								return "C";
        							}
        								return "D";
        							};
        							
        System.out.println(converter.convert(95));

        // #########################################################
        // PART B: Function<T, R> (15 points)
        // #########################################################

        System.out.println("=== PART B ===");

        Function<Integer, Integer> doubleIt = (n) -> n*2;
        System.out.println(doubleIt.apply(5));
        
        Function<String, Integer> length = (word) -> word.length();
        System.out.println(length.apply("lambda"));
        
        Function<Double, Double> toFahrenheit = (cel) -> cel * 9 / 5 + 32;
        
        System.out.println(toFahrenheit.apply(0.0));
        System.out.println(toFahrenheit.apply(100.0));

        
        Function<String, String> shout = (word) -> word.toUpperCase() + "!";
        System.out.println(shout.apply("java"));


        Function<Integer, String> result = (score) -> {
        									if (score >= 75) {
        										return "Passed";
        									} else {
        										return "Failed";
        									}};
        System.out.println(result.apply(80));
        System.out.println(result.apply(60));

        // #########################################################
        // PART C: Pass a Function into a method (8 points)
        // #########################################################

        System.out.println("=== PART C ===");

        List<String> names = Arrays.asList("ana", "ben", "carla");
        showAll(names, s -> s.toUpperCase());
        showAll(names, s -> "Hello, " + s);
        showAll(names, s -> new StringBuilder(s).reverse().toString());
        


        // #########################################################
        // BONUS (2 points): chaining Functions
        // #########################################################

        System.out.println("=== BONUS ===");

        Function<Integer, Integer> addTen = (n) -> n + 10;
        System.out.println(doubleIt.andThen(addTen).apply(5)); // 5 -> double 10 -> +10 = 20
        System.out.println(addTen.andThen(doubleIt).apply(5)); // 5 -> +10 15 -> double = 30
        // Different because andThen applies left then right: order of +10 and *2 changes the result.
    }
}
