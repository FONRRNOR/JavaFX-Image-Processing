package project.image_termproject;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
	
	public class Image_Cropper extends Application {
		
		private static final String APPLICATION_NAME = "ImageCropper";
		private static ImageView mainImageView;
		private static Image mainImage;
		private static boolean isAreaSelected = false;
		
		public static void main(String[] args) {
			launch(args);
		}
		
		public void start(Stage secondaryStage) throws Exception {
			secondaryStage.setTitle(APPLICATION_NAME);
			secondaryStage.setResizable(false);
			
			final BorderPane borderPane = new BorderPane();
			final Scene scene = new Scene(borderPane, 1200, 800); // Set fixed window size here
			mainImageView = new ImageView();
			final AreaSelection areaSelection = new AreaSelection();
			final Group selectionGroup = new Group();
			
			Button selectAreaButton = new Button("Select Area");
			Button cropButton = new Button("Crop");
			Button clearSelectionButton = new Button("Clear Selection");
			
			selectAreaButton.setOnAction(event -> areaSelection.selectArea(selectionGroup));
			
			cropButton.setOnAction(event -> {
				if (isAreaSelected)
					cropImage(areaSelection.selectArea(selectionGroup).getBoundsInParent(), mainImageView);
			});
			
			Image uploadedImage = Image_UploadPart.getUploadedImage();
			
			if (uploadedImage != null) {
				mainImage = uploadedImage;
				mainImageView.setImage(mainImage);
				mainImageView.setPreserveRatio(true);
				
				mainImageView.setFitWidth(1200);
				mainImageView.setFitHeight(800);
				
				// No longer adjusting stage size dynamically
			}
			
			clearSelectionButton.setOnAction(event -> clearSelection(selectionGroup));
			
			HBox buttonBox = new HBox(10);
			buttonBox.getChildren().addAll(selectAreaButton, cropButton, clearSelectionButton);
			buttonBox.setAlignment(Pos.CENTER);
			buttonBox.setStyle("-fx-padding: 10;");
			
			selectionGroup.getChildren().add(mainImageView);
			borderPane.setCenter(selectionGroup);
			BorderPane.setAlignment(buttonBox, Pos.CENTER);
			borderPane.setTop(buttonBox);
			
			secondaryStage.setScene(scene);
			secondaryStage.show();
		}
	
	private static void cropImage(Bounds bounds, ImageView imageView) {
		int width = (int) bounds.getWidth();
		int height = (int) bounds.getHeight();
		
		SnapshotParameters parameters = new SnapshotParameters();
		parameters.setFill(Color.TRANSPARENT);
		parameters.setViewport(new Rectangle2D(bounds.getMinX(), bounds.getMinY(), width, height));
		
		WritableImage wi = new WritableImage(width, height);
		Image croppedImage = imageView.snapshot(parameters, wi);
		
		showCroppedImageNewStage(wi, croppedImage);
	}
	
	private static void showCroppedImageNewStage(WritableImage wi, Image croppedImage) {
		final Stage croppedImageStage = new Stage();
		croppedImageStage.setResizable(true);
		croppedImageStage.setTitle("Cropped Image");
		
		double croppedImageWidth = wi.getWidth();
		double croppedImageHeight = wi.getHeight();
		
		// Add extra padding to the width and height for better viewing
		double extraPadding = 100; // Adjust this value as needed
		double minWidth = Math.max(200, croppedImageWidth + extraPadding);
		double minHeight = Math.max(200, croppedImageHeight + extraPadding);
		
		croppedImageStage.setWidth(minWidth);
		croppedImageStage.setHeight(minHeight);
		
		// Set the minimum size of the stage
		croppedImageStage.setMinWidth(200);
		croppedImageStage.setMinHeight(200);
		
		// Create the layout for the cropped image
		final BorderPane borderPane = new BorderPane();
		ImageView croppedImageView = new ImageView(croppedImage);
		croppedImageView.setFitWidth(croppedImageWidth);
		croppedImageView.setFitHeight(croppedImageHeight);
		
		VBox vbox = new VBox();
		vbox.setAlignment(Pos.CENTER);
		vbox.getChildren().add(croppedImageView);
		
		borderPane.setCenter(vbox);
		
		Button saveButton = new Button("Save");
		
		saveButton.setOnAction(event -> {
			FileChooser fileChooser = new FileChooser();
			fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG files (*.png)", "*.png"));
			fileChooser.setTitle("Save Image");
			
			// Show save file dialog
			File outputFile = fileChooser.showSaveDialog(croppedImageStage);
			if (outputFile != null) {
				try {
					// Save the WritableImage directly as a PNG
					BufferedImage bufferedImage = new BufferedImage((int) wi.getWidth(), (int) wi.getHeight(), BufferedImage.TYPE_INT_ARGB);
					for (int x = 0; x < wi.getWidth(); x++) {
						for (int y = 0; y < wi.getHeight(); y++) {
							int argb = wi.getPixelReader().getArgb(x, y);
							bufferedImage.setRGB(x, y, argb);
						}
					}
					ImageIO.write(bufferedImage, "png", outputFile);
					System.out.println("Image saved: " + outputFile.getAbsolutePath());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
		// Add Save button to the bottom of the BorderPane
		HBox buttonBox = new HBox(10);
		buttonBox.getChildren().add(saveButton);
		buttonBox.setAlignment(Pos.CENTER);
		borderPane.setBottom(buttonBox);
		
		final Scene scene = new Scene(borderPane);
		croppedImageStage.setScene(scene);
		croppedImageStage.show();
	}
	
	
	private static void clearSelection(Group group) {
		isAreaSelected = false;
		// Remove all rectangles from the group (or you can specifically remove only the selection rectangle if needed)
		group.getChildren().removeIf(node -> node instanceof AreaSelection.ResizableRectangle);
	}
	
	private static void changeStageSizeImageDimensions(Stage stage, Image image) {
		if (image != null) {
			stage.setMinHeight(250);
			stage.setMinWidth(250);
			stage.setWidth(Math.min(image.getWidth(), 1200) + 4); // Adjust to limit size
			stage.setHeight(Math.min(image.getHeight(), 800) + 56); // Adjust to limit size
		}
		stage.show();
	}
	
	private class AreaSelection {
		
		private Group group;
		
		private ResizableRectangle selectionRectangle = null;
		private double rectangleStartX;
		private double rectangleStartY;
		private Color darkAreaColor = Color.RED; // Sets the dark area color to red
		
		private ResizableRectangle selectArea(Group group) {
			this.group = group;
			
			if (mainImageView != null && mainImage != null) {
				this.group.getChildren().get(0).addEventHandler(MouseEvent.MOUSE_PRESSED, onMousePressedEventHandler);
				this.group.getChildren().get(0).addEventHandler(MouseEvent.MOUSE_DRAGGED, onMouseDraggedEventHandler);
				this.group.getChildren().get(0).addEventHandler(MouseEvent.MOUSE_RELEASED, onMouseReleasedEventHandler);
			}
			return selectionRectangle;
		}
		
		private EventHandler<MouseEvent> onMousePressedEventHandler = event -> {
			if (isAreaSelected) {
				group.getChildren().remove(selectionRectangle); // Remove old selection from the group
				isAreaSelected = false;
			}
			
			// Start new rectangle selection
			rectangleStartX = event.getX();
			rectangleStartY = event.getY();
			selectionRectangle = new ResizableRectangle(rectangleStartX, rectangleStartY);
			selectionRectangle.setFill(darkAreaColor);
			selectionRectangle.setOpacity(0.5);
			group.getChildren().add(selectionRectangle);
			isAreaSelected = true;
		};
		
		private EventHandler<MouseEvent> onMouseDraggedEventHandler = event -> {
			if (selectionRectangle != null) {
				// Calculate the new width and height
				double newWidth = Math.abs(event.getX() - rectangleStartX);
				double newHeight = Math.abs(event.getY() - rectangleStartY);
				
				// Calculate the new X and Y
				double newX = Math.min(event.getX(), rectangleStartX);
				double newY = Math.min(event.getY(), rectangleStartY);
				
				// Get the bounds of the image view
				Bounds imageBounds = mainImageView.getLayoutBounds();
				
				// Constrain the selection rectangle within the image view bounds
				if (newX < imageBounds.getMinX()) {
					newX = imageBounds.getMinX();
				}
				if (newY < imageBounds.getMinY()) {
					newY = imageBounds.getMinY();
				}
				if (newX + newWidth > imageBounds.getMaxX()) {
					newWidth = imageBounds.getMaxX() - newX;
				}
				if (newY + newHeight > imageBounds.getMaxY()) {
					newHeight = imageBounds.getMaxY() - newY;
				}
				
				// Set the new bounds of the selection rectangle
				selectionRectangle.setX(newX);
				selectionRectangle.setY(newY);
				selectionRectangle.setWidth(newWidth);
				selectionRectangle.setHeight(newHeight);
			}
		};
		
		
		private EventHandler<MouseEvent> onMouseReleasedEventHandler = event -> selectionRectangle.toFront();
		
		private class ResizableRectangle extends javafx.scene.shape.Rectangle {
			
			public ResizableRectangle(double x, double y) {
				super(x, y, 0, 0);
			}
		}
	}
}
