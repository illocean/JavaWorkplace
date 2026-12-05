package com.pup.dit.lambda;

import java.util.ArrayList;
import java.util.List;

public class SortWordDemo {

	public static void main(String[] args) {
		
		List<String> words = new ArrayList<>();
		words.add("banana");
		words.add("kiwi");
		words.add("apple");
		words.add("fig");
		words.add("watermelon");
		
		System.out.println(words);
		
		words.sort((a, b) -> {
				System.out.println("Comparing: " + a + " and " + b);
				return a.length() - b.length();
		});
		System.out.println(words);

	}

}
