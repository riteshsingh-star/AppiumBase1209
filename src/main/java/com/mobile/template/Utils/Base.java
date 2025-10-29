package com.mobile.template.Utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileBy;
import io.appium.java_client.TouchAction;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.remote.HideKeyboardStrategy;
import io.appium.java_client.touch.WaitOptions;
import io.appium.java_client.touch.offset.PointOption;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.SystemUtils;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;

public class Base extends DriverFactory {

    public  long wait=90;
    public  String windowsPath="C:\\Users\\"+System.getProperty("user.name")+"\\AppData\\Local\\Android\\android-sdk\\platform-tools\\";
    public  String linuxPath="/home/"+"System.getProperty(\"user.name\")"+"/Android/android-sdk/platform-tools/";

    //public  AndroidDriver androidDriver;

    public  boolean isElementVisible(WebElement element)
    {
        try{
            if(element.isDisplayed())
                return true;
            return false;
        }
        catch (org.openqa.selenium.NoSuchElementException e)
        {
            return false;
        }

    }


    public  void waitForElementToBeInvisible(WebElement element)
    {
        WebDriverWait wwait = new WebDriverWait(getDriver(),wait);
        wwait.until(invisibilityOfWebElementLocated(element));
    }

    public  void waitUntilElementIsVisible(WebElement element){
        WebDriverWait wwait = new WebDriverWait(getDriver(), wait);
        wwait.until(ExpectedConditions.visibilityOf(element));
    }

    public  void waitUntilElementHasText(WebElement element, String text)
    {
        WebDriverWait wwait = new WebDriverWait(getDriver(), wait);
        wwait.until(ExpectedConditions.textToBePresentInElement(element,text));
    }

    private  ExpectedCondition<Boolean> invisibilityOfWebElementLocated(final WebElement element)
    {
        return new ExpectedCondition<Boolean>() {
            //@Override
            public Boolean apply(WebDriver driver) {
                try
                {
                    if (element.isDisplayed())
                        return false;
                    return true;
                }
                catch (Exception e)
                {
                    return true;
                }
            }
        };
    }

    public  void waitUntilElementsAttributeHasChanged(WebElement element, String attribute, String initialValue){
        WebDriverWait wwait = new WebDriverWait(getDriver(), wait);
        wwait.until(attributeValueOfElementChanged(element,attribute,initialValue));
    }

    private  ExpectedCondition<Boolean> attributeValueOfElementChanged(final WebElement element, final String attribute, final String initialValue){
        return new ExpectedCondition<Boolean>() {
            //@Override
            public Boolean apply(WebDriver driver) {
                try
                {
                    if (element.getAttribute(attribute).equalsIgnoreCase(initialValue))
                        return false;
                    return true;
                }
                catch (Exception e)
                {
                    return true;
                }
            }
        };

    }

    public  boolean isAndroid(){
        HashMap<String, String> getProperties = PropertyReader.getInstance().getPropValues("config.properties");
        String runOn = System.getenv("platform") == null ? getProperties.get("RUN_ON"): System.getenv("platform");
        if(runOn.contains("ANDROID_APP"))
            return true;
        return false;
    }

    public  void navigateBack(){
        getDriver().navigate().back();
    }

    public  void hideKeyboard(){
        try{
            if (!isAndroid()){
                getDriver().findElement(MobileBy.AccessibilityId("Done")).click();
            }
            else{
                getDriver().hideKeyboard();
            }
        }
        catch (Exception e){
            System.out.println("Keyboard Already Closed");
        }
    }

    //Tap by coordinates
    public  void tapByCoordinates (int x,  int y) {
        new TouchAction(getDriver())
                .tap(PointOption.point(x,y))
                .waitAction(WaitOptions.waitOptions(Duration.ofMillis(250))).perform();
    }


    //Swipe by elements
    public void swipeByElements (WebElement startElement, WebElement endElement) {
        int startX = startElement.getLocation().getX() + (startElement.getSize().getWidth() / 2);
        int startY = startElement.getLocation().getY() + (startElement.getSize().getHeight() / 2);

        int endX = endElement.getLocation().getX() + (endElement.getSize().getWidth() / 2);
        int endY = endElement.getLocation().getY() + (endElement.getSize().getHeight() / 2);

        new TouchAction(getDriver())
                .press(PointOption.point(startX,startY))
                .waitAction(WaitOptions.waitOptions(Duration.ofMillis(1000)))
                .moveTo(PointOption.point(endX, endY))
                .release().perform();
    }

    public  void scrollUp(WebElement element, int stepSize){
        int counter = 0;
        Dimension size = element.getSize();
        int x = element.getLocation().getX();
        int y = element.getLocation().getY();
        System.out.println(size);
        int starty = (int) ((size.height*0.80)+y);
        int endy = (int) ((size.height*0.20)+y);
        int startx = size.width/2;

        new TouchAction(getDriver())
                .press(PointOption.point(startx,starty))
                .waitAction(WaitOptions.waitOptions(Duration.ofMillis(1000)))
                .moveTo(PointOption.point(startx, endy))
                .release().perform();

        //getDriver().swipe(startx, starty, startx, endy, stepSize);
    }

    public  void scrollDown(WebElement element, int stepSize){
        int counter = 0;
        Dimension size = element.getSize();
        int x = element.getLocation().getX();
        int y = element.getLocation().getY();
        System.out.println(size);
        int starty = (int) ((size.height*0.80)+y);
        int endy = (int) ((size.height*0.20)+y);
        int startx = size.width/2;

        new TouchAction(getDriver())
                .press(PointOption.point(startx,endy))
                .waitAction(WaitOptions.waitOptions(Duration.ofMillis(1000)))
                .moveTo(PointOption.point(startx, starty))
                .release().perform();

        //getDriver().swipe(startx, endy, startx, starty, stepSize);
    }

//    public  void scrollUpWindow(int stepSize){
//        int counter = 0;
//        Dimension size = getDriver().manage().window().getSize();
//        int starty = (int) (size.height * 0.80);
//        int endy = (int) (size.height * 0.20);
//        int startx = size.width / 2;
//
//        //Swipe from Bottom to Top.
//        getDriver().swipe(startx, starty, startx, endy, stepSize);
//    }
//
//    public  void scrollDownWindow(int stepSize){
//        int counter = 0;
//        Dimension size = getDriver().manage().window().getSize();
//        int starty = (int) (size.height * 0.80);
//        int endy = (int) (size.height * 0.20);
//        int startx = size.width / 2;
//
//        //Swipe from Top to Bottom.
//        getDriver().swipe(startx, endy, startx, starty, stepSize);
//    }

//    public  void scrollLeftWindow(int stepSize){
//        Dimension size = getDriver().manage().window().getSize();
//        System.out.println(size);
//        int startx = (int) (size.width * 0.70);
//        int endx = (int) (size.width * 0.30);
//        int starty = size.height / 2;
//
//        getDriver().swipe(startx, starty, endx, starty, stepSize);
//    }
//
//    public  void scrollRightWindow(int stepSize){
//        Dimension size = getDriver().manage().window().getSize();
//        System.out.println(size);
//        int startx = (int) (size.width * 0.70);
//        int endx = (int) (size.width * 0.30);
//        int starty = size.height / 2;
//
//        getDriver().swipe(endx, starty, startx, starty, stepSize);
//    }

    /**
     * Helper method to scroll up or down to an element by name, with a particular step size.
     *
     * @param element The name of the element.
     * @param up True if movement of 'finger' is upwards.
     * @param stepSize Distance from top and bottom of screen where the gesture will begin/end (percentage of screen)
     * @return True if found.
     */
    public  WebElement loopScrollToElementHavingText(WebElement scrollObjectName,WebElement element, String text, boolean up, int stepSize) {
        int counter = 0;
        String pageSource = "";
        //WebElement element = null;
        while (counter < 50) {
            try {
                System.out.println("Text: "+element.getText());
                if(isElementVisible(element) && element.getText().equalsIgnoreCase(text))
                {
                    return element;
                }
                else
                {
                    System.out.println("Element Not Found while scrolling");
                }
                //int startY = up ? topY : bottomY;
                //int endY = up ? bottomY : topY;

                if (up)
                {
                    scrollUp(scrollObjectName,stepSize);
                }
                else
                {
                    scrollDown(scrollObjectName,stepSize);
                }
                Thread.sleep(1000);
                if (pageSource.equals(getDriver().getPageSource())) {
                    return element;
                }
                pageSource = getDriver().getPageSource();
            } catch (Exception e) {
                System.out.println(e);
                System.out.println(counter + " time trying to scroll " + (up ? "up" : "down") + " to " + element.getText());
            }
            counter++;
        }

        return element;
    }

    /**
     * Helper method to scroll up or down to an element by name, with a particular step size.
     *
     * @param element The name of the element.
     * @param up True if movement of 'finger' is upwards.
     * @param stepSize Distance from top and bottom of screen where the gesture will begin/end (percentage of screen)
     * @return True if found.
     */
    public  WebElement loopScrollToElement(WebElement scrollObjectName,WebElement element, boolean up, int stepSize) {
        int counter = 0;
        String pageSource = "";
        //WebElement element = null;
        while (counter < 50) {
            try {
                System.out.println("Text: "+element.getText());
                if(isElementVisible(element))
                {
                    return element;
                }
                else
                {
                    System.out.println("Element Not Found while scrolling");
                }
                //int startY = up ? topY : bottomY;
                //int endY = up ? bottomY : topY;

                if (up)
                {
                    scrollUp(scrollObjectName,stepSize);
                }
                else
                {
                    scrollDown(scrollObjectName,stepSize);
                }
                Thread.sleep(1000);
                if (pageSource.equals(getDriver().getPageSource())) {
                    return element;
                }
                pageSource = getDriver().getPageSource();
            } catch (Exception e) {
                System.out.println(e);
                System.out.println(counter + " time trying to scroll " + (up ? "up" : "down") + " to " + element.getText());
            }
            counter++;
        }

        return element;
    }

    public  void sleep(long timeout){
        try{
            Thread.sleep(timeout);
        }
        catch (InterruptedException e){

        }
    }

    public  void slideSeekbar(WebElement seekbar, int position){
        System.out.println("Sliding");
        // get start co-ordinate of seekbar
        int start=seekbar.getLocation().getX();
        //Get width of seekbar
        int end=seekbar.getSize().getWidth();
        //get location of seekbar vertically
        int y=seekbar.getLocation().getY();

        // Select till which position you want to move the seekbar
        TouchAction action=new TouchAction(getDriver());


        //Move it x%
        int moveTo=(int)(end*(position/100));
        action.press(PointOption.point(start,y)).moveTo(PointOption.point(moveTo,y)).release().perform();

    }

    public  void clickSeekbar(WebElement seekbar, int position){
        // get start co-ordinate of seekbar
        int start=seekbar.getLocation().getX();
        //Get width of seekbar
        int end=seekbar.getSize().getWidth();
        //get location of seekbar vertically
        int y=seekbar.getLocation().getY();

        // Select till which position you want to move the seekbar
        TouchAction action=new TouchAction(getDriver());


        //Move it x%
        int moveTo=(int)(end*(position/100));
        action.press(PointOption.point(moveTo,y)).release().perform();
    }

    public  String generateRandomString(int length){
        String randomString = new String();
        randomString = RandomStringUtils.randomAlphabetic(length);
        return randomString;
    }

    public  String generateAlphaNumericString(int length){
        String randomAlphaNumericString = new String();
        randomAlphaNumericString  = RandomStringUtils.randomAlphanumeric(length);
        return randomAlphaNumericString;
    }

    public  String generateRandomMobileNumber(){
        String mobileNumber = new String();
        mobileNumber = RandomStringUtils.random(1,"789");
        mobileNumber=mobileNumber+RandomStringUtils.randomNumeric(9);
        return mobileNumber;
    }

    public  String generateRandomEmail(){
        String email = RandomStringUtils.randomAlphanumeric(12).toLowerCase();
        return email+"@mailinator.com";
    }

    public  String generateRandomNumber(){
        return RandomStringUtils.randomNumeric(13);
    }

    public  void executeCommand(String[] args) {
        ProcessBuilder pb = new ProcessBuilder(args);
        Process pc;
        try {
            pc = pb.start();
            pc.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public  void turnOffWifi() {
        String path=checkOS();
        try {
            Runtime.getRuntime().exec(path + "adb.exe shell am broadcast -a io.appium.settings.wifi --es setstatus disable");
            sleep(3000);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public  void turnOnWifi() {
        String path=checkOS();
        try {
            Runtime.getRuntime().exec(path + "adb.exe shell am broadcast -a io.appium.settings.wifi --es setstatus enable");
            sleep(3000);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public  void sleep(int timeout){
        try {
            Thread.sleep(timeout);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public  void minimizeApplicationAndRestore(int time){
        sleep(3000);
        getDriver().runAppInBackground(Duration.ofSeconds(time));
        sleep(3000);
    }

    public  String checkOS(){
        if (SystemUtils.IS_OS_WINDOWS) {
            return windowsPath;
        } else if (SystemUtils.IS_OS_MAC) {
            return null;
        } else if (SystemUtils.IS_OS_LINUX) {
            return linuxPath;
        } else{
            return null;
        }
    }

    public  String getAndroidVersion(){
        String path=checkOS();
        try{
            java.util.Scanner s = new java.util.Scanner(Runtime.getRuntime().exec(path+"adb shell getprop ro.build.version.release").getInputStream()).useDelimiter("\\A");
            return s.hasNext() ? s.next() : "";
        }catch (IOException e){
            return "";
        }
    }

}
