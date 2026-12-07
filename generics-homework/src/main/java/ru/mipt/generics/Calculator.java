package ru.mipt.generics;

public class Calculator<T extends Number> {
    public double sum(T a, T b) {
        if (a == null || b == null) {
            return Double.NaN;
        }
        return a.doubleValue() + b.doubleValue();
    }

    public double subtract(T a, T b) {
        if (a == null || b == null) {
            return Double.NaN;
        }
        return a.doubleValue() - b.doubleValue();
    }

    public double multiply(T a, T b) {
        if (a == null || b == null) {
            return Double.NaN;
        }
        return a.doubleValue() * b.doubleValue();
    }

    public double divide(T a, T b) {
        if (a == null || b == null || b.doubleValue() == 0.0) {
            return Double.NaN;
        }
        return a.doubleValue() / b.doubleValue();
    }

    public static void main(String[] args) {
        Calculator<Integer> intCalc = new Calculator<>();
        System.out.println(intCalc.sum(5, 3));
        System.out.println(intCalc.subtract(5, 3));
        System.out.println(intCalc.multiply(5, 3));
        System.out.println(intCalc.divide(5, 3));

        Calculator<Double> doubleCalc = new Calculator<>();
        System.out.println(doubleCalc.divide(10.0, 4.0));

        System.out.println(intCalc.sum(null, 3));
        System.out.println(intCalc.divide(5, 0));
    }
}
