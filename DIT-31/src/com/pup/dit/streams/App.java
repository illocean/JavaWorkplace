package com.pup.dit.streams;

import java.util.List;

import javax.swing.JOptionPane;

public class App {

	public static void main(String[] args) {
		record Book(String title, String genre, double rating, int pages, int year) {}

		List<Book> books = List.of(
							//immutable = to hold data
						    new Book("Dune", "SciFi", 4.5, 612, 1965),
						    new Book("Emma", "Romance", 4.0, 474, 1815),
						    new Book("It", "Horror", 4.2, 1138, 1986),
						    new Book("Neuromancer", "SciFi", 3.9, 271, 1984),
						    new Book("Misery", "Horror", 4.1, 320, 1987),
						    new Book("Persuasion", "Romance", 4.3, 249, 1817),
						    new Book("Hyperion", "SciFi", 4.4, 482, 1989),
						    new Book("Dracula", "Horror", 4.0, 418, 1897),
						    new Book("Rebecca", "Romance", 4.2, 380, 1938),
						    new Book("Foundation", "SciFi", 4.3, 255, 1951),
						    new Book("Carrie", "Horror", 3.9, 199, 1974)
						    
		);
		//activity 1
		List<String> Activity1 = books.stream()
											.filter(n -> n.genre().equalsIgnoreCase("Horror"))
											.map(n -> n.title)
											.toList();
		
		JOptionPane.showMessageDialog(null, "Activity 1: " + Activity1);
		
		//activity 2
		List<String> Activity2 = books.stream()
											.filter(n -> n.rating() > 4.2)
											.map(n -> n.title)
											.toList();
		
		JOptionPane.showMessageDialog(null, "Activity 2: " + Activity2);
		
		//activity 3
		
		List<String> Activity3 = books.stream()
											.filter(n -> n.year() < 1950)
											.map(n -> n.title)
											.sorted()
											.toList();
											
		JOptionPane.showMessageDialog(null, "Activity 3: " + Activity3);
		
		List<String> Activity4 = books.stream()
											.sorted((n, m) -> n.pages() - m.pages)
											.map(n -> n.title)
											.toList();
		
		
		JOptionPane.showMessageDialog(null, "Activity 4: " + Activity4);
		
		List<String> Activity7 = books.stream()
								        .filter(n -> n.genre().equalsIgnoreCase("Romance"))
								        .sorted((n, m) -> Double.compare(m.rating(), n.rating()))
								        .map(n -> n.title)
								        .toList();



		JOptionPane.showMessageDialog(null, "Activity 7: " + Activity7);
	}

}
