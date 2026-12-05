package com.pup.dit.lambda;

import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;

public class WhatsLambda {

	public static void main(String[] args) {

		//actions only, no input
		Runnable sayHi = () -> System.out.print("Hi");
		sayHi.run();
		
		//with input
		//consumer func/interface ni java
		Consumer<String> greetPerson = name 
				-> System.out.print("Hi!, " + name);
		//greetPerson.accept("Nieel!");
		
		//at least one argu
		Function<Integer, Integer> doubleIt = n -> n*2;
		System.out.print(doubleIt.apply(5));
		
		//at least and max of two argu
		//kung ano data type, ayon din yung output
		BinaryOperator<Integer> addThem = (a, b) -> a + b;
		System.out.print(addThem.apply(3, 4));
		
		

	}

}
