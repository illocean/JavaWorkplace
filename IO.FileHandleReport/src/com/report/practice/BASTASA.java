package com.report.practice;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.stream.Stream;

import javax.naming.directory.BasicAttributes;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class BASTASA {

	public static void main(String[] args) {
		
		Path chooser = chooser();
		if (chooser == null) return;
		
		//listDirs(chooser);
		attribute();
		//deleteDirs(chooser);

	}
	
	private static Path chooser() {
		JFileChooser Folder = new JFileChooser();
		Folder.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		
		if (Folder.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return null;
		
		Path target = Folder.getSelectedFile().toPath();
		
		return target;
	}
	
	private static void createDirs(Path parent) {
		Path target = parent.resolve("alphabet/a/b/c");
		
		try {
			Files.createDirectories(target);
			JOptionPane.showMessageDialog(null, "Created successfully at: " + target);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
	private static void listDirs(Path folder) {
		
		try (Stream<Path> Paths = Files.walk(folder)) {
			
			StringBuilder Sb = new StringBuilder();
			
			Paths.forEach(p -> Sb.append(p).append("\n"));
			
			JOptionPane.showMessageDialog(null, Sb);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
	private static void attribute() {
		JFileChooser Folder = new JFileChooser();
		Folder.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
		
		if (Folder.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
		
		Path target = Folder.getSelectedFile().toPath();
		
		try {
			BasicFileAttributes Attrs = Files.readAttributes(target, BasicFileAttributes.class);
			
			JOptionPane.showMessageDialog(null, target 
						+ "\nType: " + (Attrs.isDirectory() ? "Folder" : "File")
						+ "\nLast modified: " + Attrs.lastModifiedTime()
						+ "\nCreate at: " + Attrs.creationTime()
						+ "\nSize: " + Attrs.size());
			
		} catch (IOException e) {
			JOptionPane.showMessageDialog(Folder, e);
		}

	}
	
	private static void deleteDirs(Path folder) {
		try (Stream<Path> Paths = Files.walk(folder)) {
			
			Paths.sorted(Comparator.reverseOrder()).forEach(p -> {
				
				try {
					Files.delete(p);
				} catch (IOException e) {
					System.out.println("Skipped: " + p + e.getMessage());
				}
				
			});
			
			JOptionPane.showMessageDialog(null, "Deleted: " + folder);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
	private static void rename(Path folder) {
		String newName = JOptionPane.showInputDialog(null,
				"New name: ");
		
		if (newName == null || newName.isBlank()) return;
		
		Path target = folder.resolveSibling(newName);
		
		try {
			Files.move(folder, target);
			JOptionPane.showMessageDialog(null, "Succesfully renamed: " + target);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
}
