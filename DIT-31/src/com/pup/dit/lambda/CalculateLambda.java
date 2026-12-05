package com.pup.dit.lambda;

import javax.swing.JOptionPane;

@FunctionalInterface
interface Calculator{
	double Compute(double a, double b, String operator);
}

public class CalculateLambda {

	public static void main(String[] args) {
		
		Calculator result = (a, b, operator) -> {
			double answer = 0;
			
			if ("*".equals(operator)) {
				return answer = a * b;
			} else if ("/".equals(operator)) {
				return answer = a / b;
			} else if ("+".equals(operator)) {
				return answer = a + b;
			} else if ("-".equals(operator)) {
				return answer = a - b;
			}
			else {
				 JOptionPane.showMessageDialog(null, "Invalid operator");
			}
			return answer;
		};
		
		Double a =  Double.parseDouble(JOptionPane.showInputDialog(null, "input for a: "));
		Double b =  Double.parseDouble(JOptionPane.showInputDialog(null, "input for b: "));
		String operator = JOptionPane.showInputDialog(null, 
						"only\n '*', '/', '+', '-' \n\ninput for operator: ");
		
		System.out.println(operator);
		
		double computah = result.Compute(a, b, operator);
		
		JOptionPane.showMessageDialog(null, "answer: " + computah);
		
		
		
	}
}
