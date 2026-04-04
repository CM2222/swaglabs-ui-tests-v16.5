package com.swaglabs.automation.utils;

import com.swaglabs.automation.config.FrameworkConstants;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.HasFullPageScreenshot;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class ScreenshotUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static byte[] captureViewportAsBytes(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static String captureViewportToFile(WebDriver driver, String filePrefix) {
        return writeBytesToFile(captureViewportAsBytes(driver), filePrefix, FrameworkConstants.VIEWPORT_SCREENSHOT_FOLDER);
    }

    public static byte[] captureElementAsBytes(WebElement element) {
        return element.getScreenshotAs(OutputType.BYTES);
    }

    public static String captureElementToFile(WebElement element, String filePrefix) {
        return writeBytesToFile(captureElementAsBytes(element), filePrefix, FrameworkConstants.ELEMENT_SCREENSHOT_FOLDER);
    }

    public static byte[] captureFullPageAsBytes(WebDriver driver) {
        if (driver instanceof HasFullPageScreenshot hasFullPageScreenshot) {
            return hasFullPageScreenshot.getFullPageScreenshotAs(OutputType.BYTES);
        }
        if (!(driver instanceof JavascriptExecutor javascriptExecutor)) {
            return captureViewportAsBytes(driver);
        }
        try {
            return captureByScrollAndStitch(driver, javascriptExecutor);
        } catch (Exception exception) {
            return captureViewportAsBytes(driver);
        }
    }

    public static String captureFullPageToFile(WebDriver driver, String filePrefix) {
        return writeBytesToFile(captureFullPageAsBytes(driver), filePrefix, FrameworkConstants.FULL_PAGE_SCREENSHOT_FOLDER);
    }

    private static byte[] captureByScrollAndStitch(WebDriver driver, JavascriptExecutor javascriptExecutor) throws IOException {
        Number totalHeightNumber = (Number) javascriptExecutor.executeScript(
                "return Math.max(document.body.scrollHeight, document.documentElement.scrollHeight);"
        );
        Number viewportHeightNumber = (Number) javascriptExecutor.executeScript("return window.innerHeight;");
        Number viewportWidthNumber = (Number) javascriptExecutor.executeScript("return window.innerWidth;");
        Number devicePixelRatioNumber = (Number) javascriptExecutor.executeScript("return window.devicePixelRatio || 1;");
        Number originalScrollY = (Number) javascriptExecutor.executeScript("return window.pageYOffset;");

        int totalHeight = totalHeightNumber.intValue();
        int viewportHeight = viewportHeightNumber.intValue();
        int viewportWidth = viewportWidthNumber.intValue();
        double devicePixelRatio = devicePixelRatioNumber.doubleValue();

        if (totalHeight <= viewportHeight) {
            return captureViewportAsBytes(driver);
        }

        List<BufferedImage> images = new ArrayList<BufferedImage>();
        List<Integer> offsets = new ArrayList<Integer>();

        for (int scrollY = 0; scrollY < totalHeight; scrollY += viewportHeight) {
            javascriptExecutor.executeScript("window.scrollTo(0, arguments[0]);", scrollY);
            WaitUtils.sleep(Duration.ofMillis(250));
            int actualScrollY = ((Number) javascriptExecutor.executeScript("return window.pageYOffset;")).intValue();
            images.add(ImageIO.read(new ByteArrayInputStream(captureViewportAsBytes(driver))));
            offsets.add(actualScrollY);
            if (actualScrollY + viewportHeight >= totalHeight) {
                break;
            }
        }

        int finalWidth = (int) Math.round(viewportWidth * devicePixelRatio);
        int finalHeight = (int) Math.round(totalHeight * devicePixelRatio);
        BufferedImage stitchedImage = new BufferedImage(finalWidth, finalHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = stitchedImage.createGraphics();

        for (int index = 0; index < images.size(); index++) {
            BufferedImage image = images.get(index);
            int yPosition = (int) Math.round(offsets.get(index) * devicePixelRatio);
            graphics.drawImage(image, 0, yPosition, null);
        }
        graphics.dispose();

        javascriptExecutor.executeScript("window.scrollTo(0, arguments[0]);", originalScrollY.intValue());

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(stitchedImage, "png", outputStream);
        return outputStream.toByteArray();
    }

    private static String writeBytesToFile(byte[] screenshotBytes, String filePrefix, String folder) {
        try {
            Path screenshotDirectory = Paths.get(folder);
            Files.createDirectories(screenshotDirectory);
            String safeFileName = sanitiseFilePrefix(filePrefix) + "_" + LocalDateTime.now().format(FORMATTER) + ".png";
            Path destination = screenshotDirectory.resolve(safeFileName);
            FileUtils.writeByteArrayToFile(destination.toFile(), screenshotBytes);
            return destination.toString();
        } catch (IOException exception) {
            throw new RuntimeException("Unable to write screenshot to file.", exception);
        }
    }

    private static String sanitiseFilePrefix(String filePrefix) {
        return filePrefix.replaceAll("[^a-zA-Z0-9-_]", "_");
    }
}
