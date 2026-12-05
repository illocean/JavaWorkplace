package com.pup.dit.lambda;

//create custom function na tatawagin para sa lambda
@FunctionalInterface
interface Shape {
	void draw();
}

public class lambdaNoPara {

	public static void main(String[] args) {

		Shape rectangle = () -> System.out.println("Rectangle");
		rectangle.draw();
		
		Shape square = () -> System.out.println("Rectangle");
		square.draw();

		Shape oval = () -> System.out.println("Rectangle");
		oval.draw();
	}

}
