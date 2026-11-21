package com.pup.dit.javaio;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SpringLayout.Constraints;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public class RegistrationForm {
	
	private static File selectedImage = null;

	public static void main(String[] args) {
		SwingUtilities.invokeLater(RegistrationForm::showForm);
	}

	private static ImageIcon loadImage(File file, int maxWidth, int maxHeight) {
		
		ImageIcon original = new ImageIcon(file.getAbsolutePath());
		
		int width = original.getIconWidth();
		int height = original.getIconHeight();
		
		if (width <= 0 || height <= 0) {
			return null;
		}
		
		double scale = Math.min((double)maxWidth / (double)width, maxHeight / (double)height);
		
		Image scaled = original.getImage().getScaledInstance((int) (width * scale),
															(int) (height * scale),
															Image.SCALE_SMOOTH);
		
		return new ImageIcon(scaled);
	}
	
	private static void showForm() {

		JTextField firstName = new JTextField(15);
		JTextField lastName = new JTextField(15);
		
		JLabel fileNameLabel = new JLabel("No image selected");

		JLabel previewLabel = new JLabel("", SwingConstants.CENTER);
		
		previewLabel.setPreferredSize(new Dimension(120, 120));
		previewLabel.setBorder(BorderFactory.createLineBorder(Color.RED));
		
		JButton browseButton = new JButton("Attached image...");
		
		browseButton.addActionListener(e -> {
			
			JFileChooser fileChooser = new JFileChooser();
			fileChooser.setDialogTitle("choose image profile");
			fileChooser.setFileFilter(new FileNameExtensionFilter(
										"Image files (jpg, png, gif)"
										,"jpg"
										,"png"
										,"gif"));
			
			int result = fileChooser.showOpenDialog(browseButton);
			
			if (result == JFileChooser.APPROVE_OPTION) {
				selectedImage = fileChooser.getSelectedFile();
				fileNameLabel.setText(selectedImage.getName());
				
				previewLabel.setIcon(loadImage(selectedImage, 150, 150));
			}
		});
		
		JPanel panel = new JPanel(new GridBagLayout());
		
		GridBagConstraints constraint = new GridBagConstraints();
		
		constraint.insets = new Insets(4, 4, 4, 4);
		constraint.anchor = GridBagConstraints.WEST;
		
		// firstName
		constraint.gridx = 0;
		constraint.gridy = 0;
		panel.add(new JLabel("First Name: "), constraint);
		constraint.gridx = 1;
		panel.add(firstName, constraint); 
		
		//last name
		constraint.gridx = 0;
		constraint.gridy = 1;
		panel.add(new JLabel("Last Name: "), constraint);
		constraint.gridx = 1;
		panel.add(lastName, constraint);
		
		//browse button
		constraint.gridx = 0;
		constraint.gridy = 2;
		panel.add(new JLabel("Image Profile: "), constraint);
		constraint.gridx = 1;
		panel.add(browseButton, constraint);
		
		//fileNameLabel
		constraint.gridx = 1;
		constraint.gridy = 3;
		panel.add(fileNameLabel, constraint);
		
		//image
		constraint.gridx = 1;
		constraint.gridy = 4;
		panel.add(previewLabel, constraint);
		
		while(true) {
			int option = JOptionPane.showConfirmDialog(null,
											panel,
											"Reistration Form",
											JOptionPane.OK_CANCEL_OPTION,
											JOptionPane.INFORMATION_MESSAGE);
			
			if (option == JOptionPane.CANCEL_OPTION) {
				JOptionPane.showMessageDialog(null,
										"Registration Cancelled");
				return;
			}
			
			String first = firstName.getText().trim();
			String last = lastName.getText().trim();
			
			if (first.isEmpty() || last.isEmpty()) {
				//Objects.isNull(last);
				
				JOptionPane.showMessageDialog(null,
										"Both first and last name",
										"Missing Informations",
										JOptionPane.WARNING_MESSAGE);
				continue;
			}
			
			if (Objects.isNull(selectedImage)) {
				JOptionPane.showMessageDialog(null, 
											"Please attach an image",
											"Missing Image",
											JOptionPane.WARNING_MESSAGE);
				continue;
			}
			
			showSummary(first, last, selectedImage);
			return;
		}
	}
	
	public static void showSummary(String first, String last, File image) {
		JPanel summary = new JPanel(new BorderLayout(10, 10));
		
		summary.add(new JLabel(loadImage(image, 150, 150)),
								BorderLayout.WEST);
		
		summary.add(new JLabel("<html> "
									+ "<br><b>First Name: </b>" + first 
									+ "<br><b>Last Name: </b>" + last +
				 					"</html>"), BorderLayout.CENTER);
		
		JOptionPane.showMessageDialog(null, summary,
															"Registration Complete",
															JOptionPane.INFORMATION_MESSAGE);
		
	}
}
