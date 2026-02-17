package project.image_termproject;

import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Image_UploadPart extends Application {
	
	private Button zoomInBtn;
	private Button zoomOutBtn;
	private Button resetZoomBtn;
	private MenuButton edgeDetectionMenu;
	private Button cropBtn;
	private Button resetEdgeDetectionBtn;
	private Button saveEdgeBtn;
	private Button saveCropBtn;
	
	private Button configration5Btn;
	private Button configration7Btn;
	
	private Button configsizeBtn;
	
	private Button configcannyBtn;
	
	private FileChooser fileChooser;
	private ImageView imageView;
	
	private double scaleFactor = 2.0;
	private static final double BUTTON_WIDTH = 135;
	private String selectedEdgeAlgorithm = EdgeDetectionAlgorithm.CANNY; // Default algorithm
	private EdgeDetectionAlgorithm edgeDetectionAlgorithm = new EdgeDetectionAlgorithm();
	
	private Image originalImage;
	private static Image currentImage;
	
	private StackPane imageContainer;
	
	private double currentImageWidth;
	private double currentImageHeight;
	
	private boolean isEdgeDetected = false;
	
	@Override
	public void start(Stage primaryStage) {
		
		BorderPane layout = new BorderPane();  // set layout
		
		imageContainer = new StackPane();   // window
		imageContainer.setAlignment(Pos.CENTER);
		imageContainer.setStyle("-fx-padding: 10;");
		
		imageView = new ImageView();    //about image user upload
		imageView.setPreserveRatio(true);
		imageView.setFitWidth(500);
		imageView.setFitHeight(500);
		imageView.setSmooth(true);
		
		imageContainer.getChildren().addAll(imageView); //window > image
		
		currentImageWidth = 0;
		currentImageHeight = 0;
		
		Button chooseFileBtn = new Button("Choose File");
		
		TextField imageUrlField = new TextField();
		imageUrlField.setPromptText("Paste an image or image URL here...");
		
		Label dropArea = new Label("Drop an image here...");
		dropArea.setStyle("-fx-border-color: grey; -fx-border-width: 2; -fx-padding: 20;");
		
		fileChooser = new FileChooser();
		fileChooser.getExtensionFilters().addAll(
				new ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif"),
				new ExtensionFilter("ZIP Files", "*.zip")
		);
		
		chooseFileBtn.setOnAction(e -> {
			File file = fileChooser.showOpenDialog(primaryStage);
			if (file != null) {
				if (file.getName().endsWith(".zip")) {
					handleZipFile(file);
				} else {
					displayImage(file);
				}
			}
		});
		
		dropArea.setOnDragOver(event -> {   // have a problem about Zip file
			if (event.getGestureSource() != dropArea && event.getDragboard().hasFiles()) {
				event.acceptTransferModes(TransferMode.COPY);
			}
			event.consume();
		});
		
		dropArea.setOnDragDropped(event -> { // have a problem about Zip file
			Dragboard db = event.getDragboard();
			boolean success = false;
			if (db.hasFiles()) {
				File file = db.getFiles().get(0);
				if (file.getName().endsWith(".zip")) {
					handleZipFile(file);
				} else {
					displayImage(file);
				}
				success = true;
			}
			event.setDropCompleted(success);
			event.consume();
		});
		
		zoomInBtn = new Button("Zoom In");
		zoomOutBtn = new Button("Zoom Out");
		resetZoomBtn = new Button("Reset Zoom");
		
		edgeDetectionMenu = new MenuButton("Detect Edge");
		MenuItem cannyMenuItem = new MenuItem("Canny Edge Detector");
		MenuItem prewittMenuItem = new MenuItem("Prewitt Edge Detector");
		MenuItem robertsCrossMenuItem = new MenuItem("Roberts Cross Edge Detector");
		
		edgeDetectionMenu.getItems().addAll(cannyMenuItem, prewittMenuItem, robertsCrossMenuItem);
		
		cannyMenuItem.setOnAction(e -> {
			selectedEdgeAlgorithm = EdgeDetectionAlgorithm.CANNY;
			applyEdgeDetection();
			configcannyBtn.setDisable(false);
			configration5Btn.setDisable(true);
			configration7Btn.setDisable(true);
			configsizeBtn.setDisable(true);
		});
		
		prewittMenuItem.setOnAction(e -> {
			selectedEdgeAlgorithm = EdgeDetectionAlgorithm.PREWITT;
			applyEdgeDetection();
			configration7Btn.setDisable(false);
			configration5Btn.setDisable(false);
			configsizeBtn.setDisable(true);
			configcannyBtn.setDisable(true);
		});
		
		robertsCrossMenuItem.setOnAction(e -> {
			selectedEdgeAlgorithm = EdgeDetectionAlgorithm.ROBERTS_CROSS;
			applyEdgeDetection();
			configsizeBtn.setDisable(false);
			configcannyBtn.setDisable(true);
			configration5Btn.setDisable(true);
			configration7Btn.setDisable(true);
		});
		
		cropBtn = new Button("Crop");
		resetEdgeDetectionBtn = new Button("Reset Edge Detection");
		saveEdgeBtn = new Button("Save edge");
		saveCropBtn = new Button("Save crop");
		
		configration5Btn = new Button("5*5");
		configration7Btn = new Button("7*7");
		
		configsizeBtn = new Button("Roberts configration");
		configcannyBtn= new Button("Canny configration");
		
		edgeDetectionMenu.setDisable(true);
		cropBtn.setDisable(true);
		resetEdgeDetectionBtn.setDisable(true);
		saveEdgeBtn.setDisable(true);
		saveCropBtn.setDisable(true);
		
		zoomInBtn.setDisable(true);
		zoomOutBtn.setDisable(true);
		resetZoomBtn.setDisable(true);
		
		configration5Btn.setDisable(true);
		configration7Btn.setDisable(true);
		configsizeBtn.setDisable(true);
		configcannyBtn.setDisable(true);
		
		zoomInBtn.setOnAction(e -> {
			scaleFactor *= 1.15;
			updateImageViewScale();
		});
		
		zoomOutBtn.setOnAction(e -> {
			scaleFactor /= 1.15;
			updateImageViewScale();
		});
		
		resetZoomBtn.setOnAction(e -> {
			scaleFactor = 2.0;
			updateImageViewScale();
		});
		
		resetZoomBtn.setOnAction(e -> {
			scaleFactor = 2.0;
			imageView.setScaleX(scaleFactor);
			imageView.setScaleY(scaleFactor);
			imageView.setTranslateX(0);
			imageView.setTranslateY(0);
		});
		
		saveEdgeBtn.setOnAction(e -> {
			if (!isEdgeDetected) {
				showAlert(Alert.AlertType.WARNING, "Warning", "Please perform edge detection before saving the image.");
			} else {
				saveEdgeImage();
			}
		});
		
		resetEdgeDetectionBtn.setOnAction(e -> resetEdgeDetection());
		
		cropBtn.setOnAction(event -> {
			try {
				Image_Cropper imagecrop = new Image_Cropper();
				imagecrop.start(new Stage());
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		});
		
		configration5Btn.setOnAction(e -> {
			currentImage = EdgeDetectionAlgorithm.applyPrewittconfigEdgeDetection(originalImage, 5);
			imageView.setImage(currentImage);
		});
		
		configration7Btn.setOnAction(e -> {
			currentImage = EdgeDetectionAlgorithm.applyPrewittconfigEdgeDetection(originalImage, 7);
			imageView.setImage(currentImage);
		});
		
		configsizeBtn.setOnAction(e -> {
			currentImage = edgeDetectionAlgorithm.applyRobertsCrossconfigEdgeDetection(originalImage);
			imageView.setImage(currentImage);
			
		});
		
		configcannyBtn.setOnAction(e -> {
			currentImage = edgeDetectionAlgorithm.applyCannyconfigEdgeDetection(originalImage);
			imageView.setImage(currentImage);
		});
		
		
		setButtonWidth(zoomInBtn);
		setButtonWidth(zoomOutBtn);
		setButtonWidth(resetZoomBtn);
		setButtonWidth(resetEdgeDetectionBtn);
		setButtonWidth(saveEdgeBtn);
		setButtonWidth(cropBtn);
	
		setButtonWidth(configration5Btn);
		setButtonWidth(configration7Btn);
		setButtonWidth(configsizeBtn);
		setButtonWidth(configcannyBtn);
		
		VBox topControls = new VBox(5, chooseFileBtn, imageUrlField, dropArea, edgeDetectionMenu);
		topControls.setAlignment(Pos.CENTER);
		topControls.setStyle("-fx-padding: 10;");
		
		VBox sideControls = new VBox(5, zoomInBtn, zoomOutBtn, resetZoomBtn, edgeDetectionMenu, resetEdgeDetectionBtn, saveEdgeBtn, cropBtn);
		sideControls.setAlignment(Pos.CENTER);
		sideControls.setStyle("-fx-padding: 10;");
		
		HBox bottomControl = new HBox(5, configration5Btn, configration7Btn, configsizeBtn, configcannyBtn);
		bottomControl.setAlignment(Pos.CENTER);
		bottomControl.setStyle("-fx-padding: 10;");
		
		SplitPane splitPane = new SplitPane();
		splitPane.setOrientation(Orientation.HORIZONTAL);
		splitPane.getItems().addAll(sideControls, imageContainer);
		splitPane.setDividerPositions(0.14);
		
		layout.setTop(topControls);
		layout.setCenter(splitPane);
		layout.setBottom(bottomControl);
		
		Scene scene = new Scene(layout, 1500, 800);
		primaryStage.setScene(scene);
		primaryStage.setTitle("Image Upload and Processing");
		primaryStage.show();
		
	}
	
	private void updateImageViewScale() {
		imageView.setScaleX(scaleFactor);
		imageView.setScaleY(scaleFactor);
	}
	
	private void setButtonWidth(Button button) {
		button.setPrefWidth(BUTTON_WIDTH);
	}
	
	private BufferedImage convertImageToBufferedImage(Image fxImage) {
		int width = (int) fxImage.getWidth();
		int height = (int) fxImage.getHeight();
		BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		
		PixelReader pixelReader = fxImage.getPixelReader();
		
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				Color fxColor = pixelReader.getColor(x, y);
				int r = (int) (fxColor.getRed() * 255);
				int g = (int) (fxColor.getGreen() * 255);
				int b = (int) (fxColor.getBlue() * 255);
				int a = (int) (fxColor.getOpacity() * 255);
				int rgba = (a << 24) | (r << 16) | (g << 8) | b;
				bufferedImage.setRGB(x, y, rgba);
			}
		}
		
		return bufferedImage;
	}
	
	private Image convertBufferedImageToImage(BufferedImage bufferedImage) {
		int width = bufferedImage.getWidth();
		int height = bufferedImage.getHeight();
		WritableImage writableImage = new WritableImage(width, height);
		PixelWriter pixelWriter = writableImage.getPixelWriter();
		
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int rgba = bufferedImage.getRGB(x, y);
				int r = (rgba >> 16) & 0xFF;
				int g = (rgba >> 8) & 0xFF;
				int b = rgba & 0xFF;
				int a = (rgba >> 24) & 0xFF;
				pixelWriter.setArgb(x, y, (a << 24) | (r << 16) | (g << 8) | b);
			}
		}
		
		return writableImage;
	}
	
	private void displayImage(File file) {
		try {
			BufferedImage bufferedImage = ImageIO.read(file);
			originalImage = convertBufferedImageToImage(bufferedImage);
			currentImage = originalImage;
			imageView.setImage(currentImage);
			
			currentImageWidth = originalImage.getWidth();
			currentImageHeight = originalImage.getHeight();
			
			scaleFactor = Math.min(imageView.getFitWidth() / currentImageWidth, imageView.getFitHeight() / currentImageHeight);
			updateImageViewScale();
			
			resetZoom();
			
			edgeDetectionMenu.setDisable(false);
			resetEdgeDetectionBtn.setDisable(false);
			saveEdgeBtn.setDisable(false);
			saveCropBtn.setDisable(false);
			zoomInBtn.setDisable(false);
			zoomOutBtn.setDisable(false);
			resetZoomBtn.setDisable(false);
			cropBtn.setDisable(false);
			configration5Btn.setDisable(true);
			configration7Btn.setDisable(true);
			configsizeBtn.setDisable(true);
			configcannyBtn.setDisable(true);
			
		} catch (IOException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Error", "Failed to load image.");
		}
	}
	
	private void handleZipFile(File file) {
		try (ZipInputStream zis = new ZipInputStream(new FileInputStream(file))) {
			ZipEntry zipEntry;
			while ((zipEntry = zis.getNextEntry()) != null) {
				if (!zipEntry.isDirectory() && zipEntry.getName().endsWith(".jpg")) {
					File tempFile = File.createTempFile("image", ".jpg");
					try (FileOutputStream fos = new FileOutputStream(tempFile)) {
						byte[] buffer = new byte[2048];
						int length;
						while ((length = zis.read(buffer)) > 0) {
							fos.write(buffer, 0, length);
						}
					}
					displayImage(tempFile);
					tempFile.deleteOnExit();
				}
				zis.closeEntry();
			}
		} catch (IOException e) {
			e.printStackTrace();
			showAlert(Alert.AlertType.ERROR, "Error", "Failed to handle ZIP file.");
		}
	}
	
	
	private void applyEdgeDetection() {
		if (currentImage != null) {
			System.out.println("Applying edge detection...");
			BufferedImage bufferedImage = convertImageToBufferedImage(originalImage);
			BufferedImage edgeDetectedImage = edgeDetectionAlgorithm.applyEdgeDetection(bufferedImage, selectedEdgeAlgorithm);
			if (edgeDetectedImage != null) {
				currentImage = convertBufferedImageToImage(edgeDetectedImage);
				imageView.setImage(currentImage);
				System.out.println("Edge detection applied.");
				isEdgeDetected = true;
			} else {
				System.out.println("Edge detection failed.");
			}
		} else {
			System.out.println("Current image is null.");
		}
	}
	
	private void resetEdgeDetection() {
		if (originalImage != null) {
			currentImage = originalImage;
			imageView.setImage(currentImage);
		}
	}
	
	private void resetZoom() {
		scaleFactor = 2.0;
		imageView.setScaleX(scaleFactor);
		imageView.setScaleY(scaleFactor);
		imageView.setTranslateX(0);
		imageView.setTranslateY(0);
	}
	
	private void showAlert(Alert.AlertType alertType, String title, String message) {
		String TextMessage = message;
		Alert alert = new Alert(alertType);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(TextMessage);
		alert.showAndWait();
	}
	
	private void saveEdgeImage() {
		if (currentImage != null && originalImage != null) {
			if (areImagesIdentical(originalImage, currentImage)) {
				showAlert(Alert.AlertType.WARNING, "Warning", "Edge detected image is identical to the original image. Nothing to save.");
			} else {
				FileChooser fileChooser = new FileChooser();
				fileChooser.setTitle("Save Edge Detected Image");
				fileChooser.getExtensionFilters().addAll(
						new ExtensionFilter("PNG Files", "*.png"),
						new ExtensionFilter("JPG Files", "*.jpg")
				);
				
				File file = fileChooser.showSaveDialog(null);
				if (file != null) {
					try {
						BufferedImage edgeBufferedImage = convertImageToBufferedImage(currentImage);
						ImageIO.write(edgeBufferedImage, "png", file);
						showAlert(Alert.AlertType.INFORMATION, "Success", "Edge detected image saved successfully.");
					} catch (IOException ex) {
						showAlert(Alert.AlertType.ERROR, "Error", "Failed to save edge detected image.");
					}
				}
			}
		} else {
			showAlert(Alert.AlertType.WARNING, "Warning", "No edge detected image to save.");
		}
	}
	
	private boolean areImagesIdentical(Image image1, Image image2) {
		if (image1.getWidth() != image2.getWidth() || image1.getHeight() != image2.getHeight()) {
			return false; // If sizes of images are different
		}
		
		PixelReader pixelReader1 = image1.getPixelReader();
		PixelReader pixelReader2 = image2.getPixelReader();
		
		for (int y = 0; y < image1.getHeight(); y++) {
			for (int x = 0; x < image1.getWidth(); x++) {
				Color color1 = pixelReader1.getColor(x, y);
				Color color2 = pixelReader2.getColor(x, y);
				
				if (!color1.equals(color2)) {
					return false; // If any pixel doesn't match
				}
			}
		}
		
		return true; // If all pixels match
	}
	
	public static Image getUploadedImage() {
		return currentImage;
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}