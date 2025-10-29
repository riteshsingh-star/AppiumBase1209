package com.mobile.template.LoginPage;

import com.mobile.template.Utils.Object_Base;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

public class LoginPageObjectRepository extends Object_Base {

    public LoginPageObjectRepository(AppiumDriver driver){
        super(driver);
    }

    @iOSXCUITFindBy(xpath ="//XCUIElementTypeOther[@name='Please enter your email address']/preceding-sibling:: XCUIElementTypeTextField")
    @AndroidFindBy(xpath = "//android.widget.EditText[@resource-id='email']")
    protected  WebElement emailField;

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeOther[@name='Please enter your password']/preceding-sibling:: XCUIElementTypeSecureTextField")
    @AndroidFindBy(xpath = "//android.widget.EditText[@resource-id='password']")
    protected  WebElement passwordField;

    @iOSXCUITFindBy(id = "Sign in")
    @AndroidFindBy(xpath = "//android.widget.Button[@text='Sign in']")
    protected  WebElement signInButton;

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='MONITOR']")
    @AndroidFindBy(xpath = "//android.view.View[@text='MONITOR']")
    public  WebElement firstPage;

}