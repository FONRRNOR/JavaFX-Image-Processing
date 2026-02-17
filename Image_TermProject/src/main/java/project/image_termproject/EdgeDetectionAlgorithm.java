package project.image_termproject;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.*;
import javafx.scene.paint.Color;

import java.awt.image.BufferedImage;

public class EdgeDetectionAlgorithm {
	public static final String CANNY = "Canny";
	public static final String PREWITT = "Prewitt";
	public static final String ROBERTS_CROSS = "Roberts Cross";
	
	private static final double LOW_THRESHOLD = 0.1;
	private static final double HIGH_THRESHOLD = 0.3;
	
	public BufferedImage applyEdgeDetection(BufferedImage image, String algorithm) {
		Image fxImage = bufferedImageToImage(image);
		Image processedImage;
		
		switch (algorithm) {
			case CANNY:
				processedImage = applyCannyEdgeDetection(fxImage);
				break;
			case PREWITT:
				processedImage = applyPrewittEdgeDetection(fxImage, 5);
				break;
			case ROBERTS_CROSS:
				processedImage = applyRobertsCrossEdgeDetection(fxImage);
				break;
			default:
				throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
		}
		
		return imageToBufferedImage(processedImage);
	}
	
	private Image bufferedImageToImage(BufferedImage bufferedImage) {
		int width = bufferedImage.getWidth();
		int height = bufferedImage.getHeight();
		WritableImage writableImage = new WritableImage(width, height);
		PixelWriter pixelWriter = writableImage.getPixelWriter();
		
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				int argb = bufferedImage.getRGB(x, y);
				int alpha = (argb >> 24) & 0xff;
				int red = (argb >> 16) & 0xff;
				int green = (argb >> 8) & 0xff;
				int blue = argb & 0xff;
				
				Color fxColor = Color.rgb(red, green, blue, alpha / 255.0);
				pixelWriter.setColor(x, y, fxColor);
			}
		}
		return writableImage;
	}
	
	private BufferedImage imageToBufferedImage(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		PixelReader pixelReader = image.getPixelReader();
		
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				Color fxColor = pixelReader.getColor(x, y);
				int alpha = (int) (fxColor.getOpacity() * 255);
				int red = (int) (fxColor.getRed() * 255);
				int green = (int) (fxColor.getGreen() * 255);
				int blue = (int) (fxColor.getBlue() * 255);
				
				int argb = (alpha << 24) | (red << 16) | (green << 8) | blue;
				bufferedImage.setRGB(x, y, argb);
			}
		}
		return bufferedImage;
	}
	
	private Image applyGaussianBlur(Image image) {
		GaussianBlur blur = new GaussianBlur(1.0); // Adjust the radius as needed
		ImageView imageView = new ImageView(image);
		imageView.setEffect(blur);
		return imageView.snapshot(null, null);
	}
	
	private Image applyCannyEdgeDetection(Image image) {
		Image smoothedImage = applyGaussianBlur(image);
		WritableImage gradientMagnitudeImage = computeGradients(smoothedImage);
		WritableImage suppressedImage = nonMaxSuppression(gradientMagnitudeImage);
		WritableImage thresholdedImage = doubleThreshold(suppressedImage);
		
		return edgeTrackingByHysteresis(thresholdedImage);
	}
	
	private WritableImage computeGradients(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		
		PixelReader pixelReader = image.getPixelReader();
		WritableImage gradientImage = new WritableImage(width, height);
		
		int[] sobelXKernel = {
				-1, 0, 1,
				-2, 0, 2,
				-1, 0, 1
		};
		
		int[] sobelYKernel = {
				-1, -2, -1,
				0, 0, 0,
				1, 2, 1
		};
		
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				double gx = 0, gy = 0;
				
				for (int ky = -1; ky <= 1; ky++) {
					for (int kx = -1; kx <= 1; kx++) {
						int pixelX = x + kx;
						int pixelY = y + ky;
						Color color = pixelReader.getColor(pixelX, pixelY);
						
						gx += color.getRed() * sobelXKernel[(ky + 1) * 3 + (kx + 1)];
						gy += color.getRed() * sobelYKernel[(ky + 1) * 3 + (kx + 1)];
					}
				}
				
				double magnitude = Math.sqrt(gx * gx + gy * gy);
				magnitude = Math.min(Math.max(magnitude, 0), 1);
				
				gradientImage.getPixelWriter().setColor(x, y, new Color(magnitude, magnitude, magnitude, 1.0));
			}
		}
		
		return gradientImage;
	}
	
	private WritableImage doubleThreshold(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		
		PixelReader pixelReader = image.getPixelReader();
		WritableImage thresholdedImage = new WritableImage(width, height);
		
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				Color color = pixelReader.getColor(x, y);
				double intensity = (color.getRed() + color.getGreen() + color.getBlue()) / 3.0;
				
				// สลับสีขาวเป็นดำ และดำเป็นขาว
				if (intensity > HIGH_THRESHOLD) {
					thresholdedImage.getPixelWriter().setColor(x, y, Color.WHITE);  // เปลี่ยนจากดำเป็นขาว
				} else if (intensity > LOW_THRESHOLD) {
					thresholdedImage.getPixelWriter().setColor(x, y, Color.GRAY);  // สีเทาอาจไม่เปลี่ยนแปลง
				} else {
					thresholdedImage.getPixelWriter().setColor(x, y, Color.BLACK);  // เปลี่ยนจากขาวเป็นดำ
				}
			}
		}
		
		return thresholdedImage;
	}
	
	private Image edgeTrackingByHysteresis(Image image) {
		// Implement edge tracking by hysteresis logic
		return image;
	}
	
	static Image applyPrewittEdgeDetection(Image image, int i) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		
		PixelReader pixelReader = image.getPixelReader();
		WritableImage processedImage = new WritableImage(width, height);
		
		int[] prewittXKernel = {
				-1, 0, 1,
				-1, 0, 1,
				-1, 0, 1
		};
		
		int[] prewittYKernel = {
				-1, -1, -1,
				0, 0, 0,
				1, 1, 1
		};
		
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				double gx = 0, gy = 0;
				
				for (int ky = -1; ky <= 1; ky++) {
					for (int kx = -1; kx <= 1; kx++) {
						int pixelX = x + kx;
						int pixelY = y + ky;
						Color color = pixelReader.getColor(pixelX, pixelY);
						
						gx += color.getRed() * prewittXKernel[(ky + 1) * 3 + (kx + 1)];
						gy += color.getRed() * prewittYKernel[(ky + 1) * 3 + (kx + 1)];
					}
				}
				
				double magnitude = Math.sqrt(gx * gx + gy * gy);
				magnitude = Math.min(Math.max(magnitude, 0), 1);
				
				processedImage.getPixelWriter().setColor(x, y, new Color(magnitude, magnitude, magnitude, 1.0));
			}
		}
		
		return processedImage;
	}
	
	Image applyRobertsCrossEdgeDetection(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		
		PixelReader pixelReader = image.getPixelReader();
		WritableImage processedImage = new WritableImage(width, height);
		
		int[] robertsXKernel = {
				1, 0,
				0, -1
		};
		
		int[] robertsYKernel = {
				0, 1,
				-1, 0
		};
		
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				double gx = 0, gy = 0;
				
				for (int ky = 0; ky < 2; ky++) {
					for (int kx = 0; kx < 2; kx++) {
						int pixelX = x + kx;
						int pixelY = y + ky;
						Color color = pixelReader.getColor(pixelX, pixelY);
						
						gx += color.getRed() * robertsXKernel[ky * 2 + kx];
						gy += color.getRed() * robertsYKernel[ky * 2 + kx];
					}
				}
				
				double magnitude = Math.sqrt(gx * gx + gy * gy);
				magnitude = Math.min(Math.max(magnitude, 0), 1);
				
				processedImage.getPixelWriter().setColor(x, y, new Color(magnitude, magnitude, magnitude, 1.0));
			}
		}
		
		return processedImage;
	}
	
	static Image applyPrewittconfigEdgeDetection(Image image, int kernelSize) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		
		PixelReader pixelReader = image.getPixelReader();
		WritableImage processedImage = new WritableImage(width, height);
		
		int[][] prewittXKernel = getPrewittKernelX(kernelSize);
		int[][] prewittYKernel = getPrewittKernelY(kernelSize);
		
		for (int y = kernelSize / 2; y < height - kernelSize / 2; y++) {
			for (int x = kernelSize / 2; x < width - kernelSize / 2; x++) {
				double gx = 0, gy = 0;
				
				for (int ky = -kernelSize / 2; ky <= kernelSize / 2; ky++) {
					for (int kx = -kernelSize / 2; kx <= kernelSize / 2; kx++) {
						int pixelX = x + kx;
						int pixelY = y + ky;
						Color color = pixelReader.getColor(pixelX, pixelY);
						
						gx += color.getRed() * prewittXKernel[ky + kernelSize / 2][kx + kernelSize / 2];
						gy += color.getRed() * prewittYKernel[ky + kernelSize / 2][kx + kernelSize / 2];
					}
				}
				
				double magnitude = Math.sqrt(gx * gx + gy * gy);
				magnitude = Math.min(Math.max(magnitude, 0), 1);
				
				processedImage.getPixelWriter().setColor(x, y, new Color(magnitude, magnitude, magnitude, 1.0));
			}
		}
		
		// Notify the user when processing is complete
		Platform.runLater(() -> {
			Alert alert = new Alert(Alert.AlertType.INFORMATION);
			alert.setTitle("Edge Detection Complete");
			alert.setHeaderText(null);
			alert.setContentText("The Prewitt edge detection process is complete.");
			alert.showAndWait();
		});
		
		
		return processedImage;
	}
	
	private static int[][] getPrewittKernelX(int size) {
		switch (size) {
			case 3:
				return new int[][]{
						{-1, 0, 1},
						{-1, 0, 1},
						{-1, 0, 1}
				};
			case 5:
				return new int[][]{
						{-1, -1, 0, 1, 1},
						{-1, -1, 0, 1, 1},
						{-1, -1, 0, 1, 1},
						{-1, -1, 0, 1, 1},
						{-1, -1, 0, 1, 1}
				};
			case 7:
				return new int[][]{
						{-1, -1, -1, 0, 1, 1, 1},
						{-1, -1, -1, 0, 1, 1, 1},
						{-1, -1, -1, 0, 1, 1, 1},
						{-1, -1, -1, 0, 1, 1, 1},
						{-1, -1, -1, 0, 1, 1, 1},
						{-1, -1, -1, 0, 1, 1, 1},
						{-1, -1, -1, 0, 1, 1, 1}
				};
			default:
				throw new IllegalArgumentException("Unsupported kernel size: " + size);
		}
	}
	
	private static int[][] getPrewittKernelY(int size) {
		switch (size) {
			case 3:
				return new int[][]{
						{-1, -1, -1},
						{0, 0, 0},
						{1, 1, 1}
				};
			case 5:
				return new int[][]{
						{-1, -1, -1, -1, -1},
						{-1, -1, -1, -1, -1},
						{0, 0, 0, 0, 0},
						{1, 1, 1, 1, 1},
						{1, 1, 1, 1, 1}
				};
			case 7:
				return new int[][]{
						{-1, -1, -1, -1, -1, -1, -1},
						{-1, -1, -1, -1, -1, -1, -1},
						{-1, -1, -1, -1, -1, -1, -1},
						{0, 0, 0, 0, 0, 0, 0},
						{1, 1, 1, 1, 1, 1, 1},
						{1, 1, 1, 1, 1, 1, 1},
						{1, 1, 1, 1, 1, 1, 1}
				};
			default:
				throw new IllegalArgumentException("Unsupported kernel size: " + size);
		}
	}
	
	// Apply Roberts Cross edge detection
	Image applyRobertsCrossconfigEdgeDetection(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		
		PixelReader pixelReader = image.getPixelReader();
		WritableImage processedImage = new WritableImage(width, height);
		
		// Roberts Cross kernels
		int[][] robertsXKernel = {
				{1, 0},
				{0, -1}
		};
		
		int[][] robertsYKernel = {
				{0, 1},
				{-1, 0}
		};
		
		for (int y = 0; y < height - 1; y++) {
			for (int x = 0; x < width - 1; x++) {
				double gx = 0, gy = 0;
				
				// Calculate gradients using the Roberts Cross kernels
				Color colorX = pixelReader.getColor(x, y);
				Color colorX1 = pixelReader.getColor(x + 1, y);
				Color colorY = pixelReader.getColor(x, y + 1);
				Color colorY1 = pixelReader.getColor(x, y + 1);
				
				gx = colorX.getRed() * robertsXKernel[0][0] + colorX1.getRed() * robertsXKernel[0][1];
				gy = colorY.getRed() * robertsYKernel[1][0] + colorY1.getRed() * robertsYKernel[1][1];
				
				double magnitude = Math.sqrt(gx * gx + gy * gy);
				magnitude = Math.min(Math.max(magnitude, 0), 1);
				
				processedImage.getPixelWriter().setColor(x, y, new Color(magnitude, magnitude, magnitude, 1.0));
			}
		}
		// Notify the user when processing is complete
		Platform.runLater(() -> {
			Alert alert = new Alert(Alert.AlertType.INFORMATION);
			alert.setTitle("Edge Detection Complete");
			alert.setHeaderText(null);
			alert.setContentText("The Cross edge detection process is complete.");
			alert.showAndWait();
		});
		
		return processedImage;
	}
	
	public Image applyCannyconfigEdgeDetection(Image image) {
		// Step 1: Convert image to grayscale
		WritableImage grayImage = convertToGrayscale(image);
		
		// Step 2: Apply Gaussian Blur to reduce noise
		WritableImage blurredImage = applyGaussianBlur(grayImage, 5); // 5x5 kernel
		
		// Step 3: Compute gradients using Sobel operators
		WritableImage gradientImage = computeGradient(blurredImage);
		
		// Step 4: Non-maximum suppression
		WritableImage nonMaxSuppressedImage = nonMaxSuppression(gradientImage);
		
		// Step 5: Double thresholding
		WritableImage thresholdedImage = doubleThreshold(nonMaxSuppressedImage, 0.1, 0.3); // Adjust thresholds as needed
		
		// Step 6: Edge tracking by hysteresis
		WritableImage finalEdges = edgeTracking(thresholdedImage);
		
		Platform.runLater(() -> {
			Alert alert = new Alert(Alert.AlertType.INFORMATION);
			alert.setTitle("Edge Detection Complete");
			alert.setHeaderText(null);
			alert.setContentText("The Cross edge detection process is complete.");
			alert.showAndWait();
		});
		
		return finalEdges;
	}
	
	private WritableImage convertToGrayscale(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		WritableImage grayImage = new WritableImage(width, height);
		PixelWriter writer = grayImage.getPixelWriter();
		PixelReader reader = image.getPixelReader();
		
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				Color color = reader.getColor(x, y);
				double gray = 0.299 * color.getRed() + 0.587 * color.getGreen() + 0.114 * color.getBlue();
				writer.setColor(x, y, new Color(gray, gray, gray, color.getOpacity()));
			}
		}
		return grayImage;
	}
	
	private WritableImage applyGaussianBlur(Image image, int kernelSize) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		WritableImage blurredImage = new WritableImage(width, height);
		PixelWriter writer = blurredImage.getPixelWriter();
		PixelReader reader = image.getPixelReader();
		
		// Simple 5x5 Gaussian kernel
		double[][] kernel = {
				{1 / 273.0, 4 / 273.0, 6 / 273.0, 4 / 273.0, 1 / 273.0},
				{4 / 273.0, 16 / 273.0, 24 / 273.0, 16 / 273.0, 4 / 273.0},
				{6 / 273.0, 24 / 273.0, 36 / 273.0, 24 / 273.0, 6 / 273.0},
				{4 / 273.0, 16 / 273.0, 24 / 273.0, 16 / 273.0, 4 / 273.0},
				{1 / 273.0, 4 / 273.0, 6 / 273.0, 4 / 273.0, 1 / 273.0}
		};
		
		for (int y = 2; y < height - 2; y++) {
			for (int x = 2; x < width - 2; x++) {
				double r = 0, g = 0, b = 0;
				for (int ky = -2; ky <= 2; ky++) {
					for (int kx = -2; kx <= 2; kx++) {
						Color color = reader.getColor(x + kx, y + ky);
						r += color.getRed() * kernel[ky + 2][kx + 2];
						g += color.getGreen() * kernel[ky + 2][kx + 2];
						b += color.getBlue() * kernel[ky + 2][kx + 2];
					}
				}
				writer.setColor(x, y, new Color(r, g, b, 1));
			}
		}
		return blurredImage;
	}
	
	private WritableImage computeGradient(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		WritableImage gradientImage = new WritableImage(width, height);
		PixelWriter writer = gradientImage.getPixelWriter();
		PixelReader reader = image.getPixelReader();
		
		int[][] gx = {
				{-1, 0, 1},
				{-2, 0, 2},
				{-1, 0, 1}
		};
		
		int[][] gy = {
				{1, 2, 1},
				{0, 0, 0},
				{-1, -2, -1}
		};
		
		double maxMagnitude = 0; // To find the maximum magnitude for normalization
		
		// First pass: Calculate gradients and find max magnitude
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				double gradientX = 0;
				double gradientY = 0;
				
				for (int ky = -1; ky <= 1; ky++) {
					for (int kx = -1; kx <= 1; kx++) {
						Color color = reader.getColor(x + kx, y + ky);
						double gray = color.getRed(); // Assuming grayscale
						gradientX += gray * gx[ky + 1][kx + 1];
						gradientY += gray * gy[ky + 1][kx + 1];
					}
				}
				
				double magnitude = Math.sqrt(gradientX * gradientX + gradientY * gradientY);
				if (magnitude > maxMagnitude) {
					maxMagnitude = magnitude; // Track max magnitude for normalization
				}
				// Ensure magnitude is within the valid range of 0.0 to 1.0
				magnitude = Math.min(1.0, Math.max(0.0, magnitude));

// Now set the color with the clamped magnitude value
				writer.setColor(x, y, new Color(magnitude, magnitude, magnitude, 1));
				// Store as grayscale
			}
		}
		
		// Second pass: Normalize magnitude values
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				Color color = reader.getColor(x, y);
				double magnitude = color.getRed(); // Retrieve stored magnitude
				// Normalize the magnitude to [0, 1]
				double normalizedMagnitude = Math.min(magnitude / maxMagnitude, 1.0);
				writer.setColor(x, y, new Color(normalizedMagnitude, normalizedMagnitude, normalizedMagnitude, 1)); // Store normalized grayscale
			}
		}
		return gradientImage;
	}
	
	
	private WritableImage nonMaxSuppression(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		WritableImage suppressedImage = new WritableImage(width, height);
		PixelWriter writer = suppressedImage.getPixelWriter();
		PixelReader reader = image.getPixelReader();
		
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				Color color = reader.getColor(x, y);
				double magnitude = color.getRed(); // Assuming grayscale
				double angle = Math.atan2(reader.getColor(x, y + 1).getRed() - magnitude,
						reader.getColor(x + 1, y).getRed() - magnitude);
				
				// Quantize angle
				angle = (angle < 0) ? angle + Math.PI : angle;
				angle *= (180 / Math.PI);
				if (angle < 22.5 || angle >= 157.5) {
					angle = 0;
				} else if (angle < 67.5) {
					angle = 45;
				} else if (angle < 112.5) {
					angle = 90;
				} else {
					angle = 135;
				}
				
				// Suppress non-maxima
				boolean isMax = true;
				if (angle == 0) {
					isMax = magnitude >= Math.max(reader.getColor(x - 1, y).getRed(),
							reader.getColor(x + 1, y).getRed());
				} else if (angle == 45) {
					isMax = magnitude >= Math.max(reader.getColor(x - 1, y + 1).getRed(),
							reader.getColor(x + 1, y - 1).getRed());
				} else if (angle == 90) {
					isMax = magnitude >= Math.max(reader.getColor(x, y - 1).getRed(),
							reader.getColor(x, y + 1).getRed());
				} else {
					isMax = magnitude >= Math.max(reader.getColor(x - 1, y - 1).getRed(),
							reader.getColor(x + 1, y + 1).getRed());
				}
				
				if (isMax) {
					writer.setColor(x, y, new Color(magnitude, magnitude, magnitude, 1));
				} else {
					writer.setColor(x, y, Color.BLACK); // Suppress to black
				}
			}
		}
		return suppressedImage;
	}
	
	private WritableImage doubleThreshold(Image image, double lowThreshold, double highThreshold) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		WritableImage thresholdedImage = new WritableImage(width, height);
		PixelWriter writer = thresholdedImage.getPixelWriter();
		PixelReader reader = image.getPixelReader();
		
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				Color color = reader.getColor(x, y);
				double magnitude = color.getRed(); // Assuming grayscale
				
				if (magnitude > highThreshold) {
					writer.setColor(x, y, Color.WHITE); // Strong edge
				} else if (magnitude < lowThreshold) {
					writer.setColor(x, y, Color.BLACK); // Suppressed
				} else {
					writer.setColor(x, y, Color.GRAY); // Weak edge
				}
			}
		}
		return thresholdedImage;
	}
	
	private WritableImage edgeTracking(Image image) {
		int width = (int) image.getWidth();
		int height = (int) image.getHeight();
		WritableImage finalImage = new WritableImage(width, height);
		PixelWriter writer = finalImage.getPixelWriter();
		PixelReader reader = image.getPixelReader();
		
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				Color color = reader.getColor(x, y);
				if (color.getRed() == 1.0) { // Strong edge
					writer.setColor(x, y, Color.WHITE);
				} else if (color.getRed() == 0.5) { // Weak edge
					// Check for strong edge neighbors
					boolean isConnected = false;
					for (int ny = -1; ny <= 1; ny++) {
						for (int nx = -1; nx <= 1; nx++) {
							if (reader.getColor(x + nx, y + ny).getRed() == 1.0) {
								isConnected = true;
								break;
							}
						}
						if (isConnected) break;
					}
					writer.setColor(x, y, isConnected ? Color.WHITE : Color.BLACK);
				} else {
					writer.setColor(x, y, Color.BLACK); // Suppressed
				}
			}
		}
		return finalImage;
	}
	
}
