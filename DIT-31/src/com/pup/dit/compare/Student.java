package com.pup.dit.compare;

import java.util.Comparator;

public class Student implements Comparable<Student>{
	
	private int id;
	private String name;
	private int age;
	private Double grade;
	
	
	public Student(int id, String name, int age, Double grade) {
		super();
		this.id = id;
		this.name = name;
		this.age = age;
		this.grade = grade;
	}
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getAge() {
		return age;
	}
	public void setAge(int age) {
		this.age = age;
	}
	public Double getGrade() {
		return grade;
	}
	public void setGrade(Double grade) {
		this.grade = grade;
	}

	@Override
	public String toString() {
		return "\nId: " + id + 
				"\nName: " + name +
				"\nAge: " + age +
				"\nGrade" + grade;
	}

   // grade ascending (lowest to highest).
	@Override
	public int compareTo(Student o) {
		return this.getGrade().compareTo(o.getGrade());
	}

	/**
	 * Sorts alphabetically by name, A-Z, ignoring case.
	 */
	public static class ByNameAscending implements Comparator<Student> {

		@Override
		public int compare(Student a, Student b) {
			return a.getName().compareToIgnoreCase(b.getName());
		}
	}

	/**
	 * Sorts by age, youngest to oldest.
	 */
	public static class ByAgeAscending implements Comparator<Student> {

		@Override
		public int compare(Student a, Student b) {
			return Integer.compare(a.getAge(), b.getAge());
		}
	}

	/**
	 * Sorts by grade, highest to lowest.
	 */
	public static class ByGradeDescending implements Comparator<Student> {

		@Override
		public int compare(Student a, Student b) {
			return b.getGrade().compareTo(a.getGrade());
		}
	}

}
