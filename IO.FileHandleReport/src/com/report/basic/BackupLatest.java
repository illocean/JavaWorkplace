package com.report.basic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.stream.Stream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class BackupLatest {

	public static void main(String[] args) {

		// pick a folder once, then run every operation on it
		Path folder = chooseFolder();
		if (folder == null) return;

		//createDirs(folder);
		//list(folder);
		//delete(folder);
		attributes(folder);

		System.out.println("Done.");
	}

	// Opens a folder picker and returns the chosen folder, or null if cancelled.
	private static Path chooseFolder() {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		
		if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
			return null;
		}
		
		return chooser.getSelectedFile().toPath();
	}

	private static void createDirs(Path parent) {
		Path target = parent.resolve("alphabet/a/b/c/d/e/g");
		try {
			Files.createDirectories(target);
			JOptionPane.showMessageDialog(null, "Created: " + target);
			
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "Could not create: " + e.getMessage());
		}
	}

	private static void list(Path folder) {
		try (Stream<Path> paths = Files.walk(folder, 7)) {
			StringBuilder sb = new StringBuilder();
			paths.forEach(p -> sb.append(p).append("\n"));
			JOptionPane.showMessageDialog(null, sb.toString());
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "Could not list: " + e.getMessage());
		}
	}

	private static void delete(Path folder) {
		try (Stream<Path> paths = Files.walk(folder)) {
			// delete deepest paths first so empty folders come before their parent
			paths.sorted(Comparator.reverseOrder()).forEach(p -> {
				try {
					Files.delete(p);
				} catch (IOException e) {
					System.out.println("Skipped " + p + ": " + e.getMessage());
				}
			});
			JOptionPane.showMessageDialog(null, "Deleted: " + folder);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "Could not delete: " + e.getMessage());
		}
	}

	private static void attributes(Path folder) {
		JFileChooser chooser = new JFileChooser();
		if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
			return;
		}

		Path file = chooser.getSelectedFile().toPath();
		try {
			BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
			JOptionPane.showMessageDialog(null, file 
					+ "\n\nsize: " + attrs.size() + " bytes"
					+ "\nlast modified: " + attrs.lastModifiedTime()
					+ "\ncreation time: " + attrs.creationTime());
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, "Could not read attributes: " + e.getMessage());
		}
	}
}
