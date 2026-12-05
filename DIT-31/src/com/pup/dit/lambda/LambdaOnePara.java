package com.pup.dit.lambda;

import javax.swing.JOptionPane;

@FunctionalInterface
interface Math{
	double arithmetic(double a, double b);
}


public class LambdaOnePara {

	public static void main(String[] args) {
		
		/**Multiply square = (a) -> a * a;
		int result = square.multiply(10);**/
		
		Math product = (a, b) -> a * b;
		Math divide = (a, b) -> a / b;
		Math difference = (a, b) -> a - b;
		Math sum = (a, b) -> a + b;
		
		double resultProd = product.arithmetic(5,5);
		double resultDiv = divide.arithmetic(5,5);
		double resultSum = sum.arithmetic(5,5);
		double resultDif = difference.arithmetic(5,5);
		
		System.out.println(resultProd);
		System.out.println(resultDiv);
		System.out.println(resultSum);
		System.out.println(resultDif);

	}

}
