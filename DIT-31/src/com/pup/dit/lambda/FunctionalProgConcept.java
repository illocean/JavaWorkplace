package com.pup.dit.lambda;

public class FunctionalProgConcept {
	
	static void runTwice(Runnable r) {
		r.run();
		r.run();
	}
	
	static Runnable makeGreeter() {
		
		return () -> System.out.println("Hello!");
	}
	
	public static void main(String[] args) {
		// "->" lambda operator "do"
		//Runnable is a 'data type'
		Runnable greet = () -> System.out.println("Hi");
		
		//runTwice(greet);
		
		Runnable greet2 = makeGreeter();
		greet2.run();

	}

}
