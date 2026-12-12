package com.pup.dit.streams;

import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JOptionPane;

public class streamsIntro {

	public static void main (String [] args) {
		List<Integer> numbers = List.of(5, 12, 8, 3, 20 , 15, 7, 1);
		List<String> names = List.of("Ako", "Si", "Basta", "Lewis", "Max", "George", "Sebastian");
		
								//Opens the Source -> Input
//		List<String> test1 = names.stream()
//								// -> Stream Logic, What you want to do -> Process
//								  .filter(n -> n.length() > 4)
//								//.sorted()
//								  .sorted((n, m) -> m.compareToIgnoreCase(n))
//								//Transforms the DataSet
//							      .map(n -> n.toUpperCase())
//							    //Terminal Operator -> Sums up to a Result -> Output
//								  .collect(Collectors.toList());
//		JOptionPane.showMessageDialog(null, test1);
		
//		names.stream()
//			 .forEach(n -> JOptionPane.showMessageDialog(null, n));
		
//		Integer test2 = numbers.stream()
//									//Initial Value
//							   .reduce(0, (n, m) -> n + m);
//								   //.toList();
//		JOptionPane.showMessageDialog(null, test2);
		
	}
}