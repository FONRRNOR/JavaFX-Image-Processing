module project.image_termproject {
	requires javafx.controls;
	requires javafx.fxml;
	requires java.desktop;
	
	opens project.image_termproject to javafx.fxml;
	exports project.image_termproject;
}