package com.mobile.template.Utils;

import io.appium.java_client.AppiumDriver;

public class DriverFactory {

    public static ThreadLocal<AppiumDriver> driver = new ThreadLocal<AppiumDriver>();

    public static AppiumDriver getDriver() {
        return driver.get();
    }

    public static void setDriver(AppiumDriver localdriver) {
        driver.set(localdriver);
    }
}
