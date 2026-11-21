package com.pup.dit.compare;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CancellationException;

import javax.swing.JOptionPane;

public class StudentMain {
	
	private static String OptionsMenu = """
			How will the students be sorted?

			1. by grade in ascending order (lowest to highest)
			2. by name (A-Z)
			3. by age (youngest to oldest)
			4. by grade in descending order (highest to lowest)
			5. Exit
			""";
	
	private static String choice(String message) {
		
		String input = JOptionPane.showInputDialog(
				null,
				message);
		
		if (input == null) {
			throw new CancellationException();
		}
		return input;
	}
	
	private static List<Student> students = new ArrayList<>();
	
	public static void main(String[] args) {

		inputStudents();
		
		if (students.isEmpty()) {
			return;
		}
		
		boolean running = true;
		
		while (running) {
			try {
				switch(Integer.parseInt(choice(OptionsMenu).trim())) {
				
				case 1:
					byGradeAsc();
					break;
				case 2:
					byName();
					break;
				case 3:
					byAge();
					break;
				case 4:
					byGradeDesc();
					break;
				case 5:
					running = false;
					break;
				default:
					JOptionPane.showMessageDialog(null, "Invalid Input, try again.");
					break;
				}
				
			} catch (CancellationException e) {
				running = false;
				
			} catch (NumberFormatException e) {
				JOptionPane.showMessageDialog(null, "Invalid Input, try again.");
				
			} catch (Exception e) {
				JOptionPane.showMessageDialog(null, "Error: " + e);
			}
		}

	}
	
	private static void inputStudents() {
		
		while (true) {
			try {
				String idInput = choice("Enter Student ID (or press Cancel to finish):");
				String name = choice("Enter Student Name:").trim();
				String ageInput = choice("Enter Age:");
				String gradeInput = choice("Enter Grade:");
				
				if (name.isEmpty()) {
					throw new NumberFormatException("blank name");
				}
				
				int id = Integer.parseInt(idInput.trim());
				int age = Integer.parseInt(ageInput.trim());
				double grade = Double.parseDouble(gradeInput.trim());
				
				students.add(new Student(id, name, age, grade));
				
				int again = JOptionPane.showConfirmDialog(null,
						"Student added. Add another student?",
						"Add Student", JOptionPane.YES_NO_OPTION);
				
				if (again != JOptionPane.YES_OPTION) {
					return;
				}
				
			} catch (CancellationException e) {
				if (!students.isEmpty()) {
					return;
				}
				JOptionPane.showMessageDialog(null, "No student records were entered.");
				return;
				
			} catch (NumberFormatException e) {
				JOptionPane.showMessageDialog(null,
						"Invalid input. ID and Age must be whole numbers and Grade must be a number.");
			}
		}
	}
	
	private static void show(String title, List<Student> sorted) {
		
		StringBuilder sb = new StringBuilder();
		
		for (Student s : sorted) {
			sb.append(s).append(System.lineSeparator());
		}
		
		JOptionPane.showMessageDialog(null, sb.toString(), "Sorted Students",
				JOptionPane.INFORMATION_MESSAGE);
	}
	
	
	public static void byGradeAsc() {
		
		List<Student> sorted = new ArrayList<>(students);
		Collections.sort(sorted);
		show("Sorted by grade, ascending (lowest to highest):", sorted);
	}
	
	public static void byName() {
		
		List<Student> sorted = new ArrayList<>(students);
		Collections.sort(sorted, new Student.ByNameAscending());
		show("Sorted alphabetically by name, A-Z:", sorted);
	}
	
	public static void byAge() {
		
		List<Student> sorted = new ArrayList<>(students);
		Collections.sort(sorted, new Student.ByAgeAscending());
		show("Sorted by age, youngest to oldest:", sorted);
	}
	
	public static void byGradeDesc() {
		
		List<Student> sorted = new ArrayList<>(students);
		Collections.sort(sorted, new Student.ByGradeDescending());
		show("Sorted by grade, descending (highest to lowest):", sorted);
	}
}
