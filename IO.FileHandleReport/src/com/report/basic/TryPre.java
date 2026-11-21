package com.report.basic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.stream.Stream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class TryPre {

	public static void main(String[] args) {
		
		Path file = chooserFile();
		if (file == null) return;

		//createDirs(file);
		//lists(file);
		//deleteDirs(file);
		//attributes();
		//rename(file);
		//move(file);
	}
	
	private static Path chooserFile() {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		
		if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
			return null;
		}
		
		return chooser.getSelectedFile().toPath();
	}
	
	private static void createDirs(Path parent) {
		Path target = parent.resolve("alphabet/a/b/c");
		
		try {
			Files.createDirectories(target);
			JOptionPane.showMessageDialog(null, "Succesfully created: " + target);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
		
		
	}
	
	private static void lists(Path parent) {
		try (Stream<Path> paths = Files.walk(parent)) {
			
			StringBuilder sb = new StringBuilder();
			
			//-> lamba expression
			paths.forEach(p -> sb.append(p).append("\n"));
			
			JOptionPane.showMessageDialog(null, sb);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
	private static void deleteDirs(Path folder) {
		try (Stream<Path> paths = Files.walk(folder)) {
			
			//natural ascending order ang default ng sorted
			paths.sorted(Comparator.reverseOrder()).forEach(p -> {
				
				try {
					//System.out.println(p);
					Files.delete(p);
				} catch (IOException e) {
					System.out.println("skipped: " + p + e.getMessage());
				}
				
			});
			
			JOptionPane.showMessageDialog(null, "Deleted: " + folder);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
	private static void attributes() {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
		
		if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
			return;
		}
		
		Path file = chooser.getSelectedFile().toPath();
		
		try {
			BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
			
			JOptionPane.showInternalMessageDialog(null, file
					+ "\ntype: " + (attrs.isDirectory() ? "folder" : "file") //Ternary operator
					+ "\nlast modified: " + attrs.lastModifiedTime()
					+ "\ncreated: " + attrs.creationTime());
			
		} catch (IOException e) {
			JOptionPane.showMessageDialog(chooser, e);
		}
		
	}
	
	private static void rename(Path folder) {
		String newName =JOptionPane.showInputDialog(null,
				"new folder name: ",
				folder.getFileName().toString());
		
		if (newName == null || newName.isBlank()) {
			return;
		}
		
		// hindi nagagalaw ng resolveSibling ang filesystem 
		//— path computation lang.
		Path target = folder.resolveSibling(newName);
		
		//System.out.println(target);

		try {
			Files.move(folder, target);
			JOptionPane.showMessageDialog(null,  "renamed to: " + target);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(null, e);
		}
	}
	
	private static void move(Path source) {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
	
		if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
		
		Path file = chooser.getSelectedFile().toPath()
					.resolve(source.getFileName()); //getFileName only get the last segment
		
		//System.out.println(source.getFileName());
		//System.out.println(file);
		
		try {
			Files.move(source, file);
			JOptionPane.showMessageDialog(chooser, "move to: " + file);
		} catch (IOException e) {
			JOptionPane.showMessageDialog(chooser, e);
		}
	}
}
