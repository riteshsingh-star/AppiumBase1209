package com.mobile.template.Utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.remote.AndroidMobileCapabilityType;
import io.appium.java_client.remote.MobileCapabilityType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Reporter;

import java.io.File;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Created by codecraft on 08/11/16.
 */
public class InitiateDriver {
    private RemoteWebDriver driver;
    private static final ThreadLocal<AppiumDriver> appiumDriver = new ThreadLocal<AppiumDriver>();
    private Map<String,String> getProperties;
    public static String appUrl;
    private String setup,server, bsUser, bsKey, browser, mbrowser,mUrl,url,runON,runONFromProperty,automationName;
    private String  deviceName,osVersion,deviceID;
    //Windows, OSX or any
    private String platform;
    private static String appiumServerURL;//ServerChanges


    //Instance of classes
    private static InitiateDriver obj=null;
    DeviceConfig deviceConfigObj = DeviceConfig.getInstance();


    private InitiateDriver(){
    }

    //Single instance of class to control the execution
    public static InitiateDriver getInstance()
    {
        if(obj==null)
            obj = new InitiateDriver();
        return obj;

    }


    public void createDriver()
    {
        getProperties= PropertyReader.getInstance().getPropValues("config.properties");


        setup = getProperties.get("SETUP");

        platform= System.getProperty("os.name");

        //runON- Android_APP/iOS_APP/Mobile_Site/Website ..
        runONFromProperty=System.getenv("platform") == null ? getProperties.get("RUN_ON"):System.getenv("platform");
        //runON- Android/iOS/Website ..
        runON= runONFromProperty.split("_")[0];

        if(setup.equalsIgnoreCase("browserstack"))
            setBrowserStackCredentials();
        else
            setConfigValuesForLocalAppTesting();


        appiumServerURL= setURL(setup);
        System.out.println("appiumServerURL: ="+appiumServerURL);

        //creating getDriver()instance
        initiateDriver();
    }

    /**
     * Function assign values to variable with setup=local and runON= android/ioS (mobile app testing)
     * Supports for app and mobile browser testing
     */
    private void setConfigValuesForLocalAppTesting()
    {
        appUrl= getAppPath(setup);

        if(!Boolean.parseBoolean(getProperties.get("Simulator"))) {
            deviceID = deviceConfigObj.getDeviceID(runON);
            osVersion = deviceConfigObj.getPlatformVersion(runON);
            deviceName = deviceConfigObj.getDeviceName(runON);
        }
        else{
            String deviceOS= System.getenv("os") == null? "":System.getenv("os");
            String device= System.getenv("device") == null? Reporter.getCurrentTestResult().getTestContext().getCurrentXmlTest().getParameter("environment") :System.getenv("device")+"("+deviceOS+")";

            Map<String, String> envCapabilities = ReadJson.getInstance().parsingJSONForAParentNode("device_conf.json", "environments", device);

            osVersion=envCapabilities.get("os");
            deviceName= envCapabilities.get("device");
            deviceID= envCapabilities.get("deviceid");
        }

        automationName= runON.equalsIgnoreCase("android")?"UiAutomator2":"XCUITest";

        if(runON.contains("_SITE"))
            mbrowser= System.getProperty("mBrowser") == null ? getProperties.get("MOBILE_BROSWER") : System.getProperty("mBrowser");
    }
    /**
     * Function assign values to variable with setup=local and runON= website (mobile app testing)
     */
    private void setConfigValuesForWebsiteTesting()
    {
        //This also need attention at browser stack level.
        browser=System.getProperty("browser") == null ? getProperties.get("BROWSER") : System.getProperty("browser");
        // URL passed for mobile web app testing
        mUrl =System.getProperty("mUrl") == null ? getProperties.get("mURL") : System.getProperty("mUrl");
        //URL passed to remoteWebDriver
        url = System.getProperty("url") == null ? getProperties.get("SELENIUMSERVERURL") : System.getProperty("url");
    }

    /**
     * Function assign values to variable with setup=browserstack
     */
    private void setBrowserStackCredentials()
    {
        String deviceOS= System.getenv("os") == null? "":System.getenv("os");

        deviceID= System.getenv("device") == null? Reporter.getCurrentTestResult().getTestContext().getCurrentXmlTest().getParameter("environment") :System.getenv("device")+"("+deviceOS+")";

        Map<String, String> envCapabilities = ReadJson.getInstance().parsingJSONForAParentNode("device_conf.json", "environments", deviceID);
        osVersion=envCapabilities.get("os");

        deviceName= envCapabilities.get("device");

        automationName= runON.equalsIgnoreCase("android")?"UiAutomator2":"XCUITest";

        appUrl=  System.getenv("BROWSERSTACK_APP_ID");

        server = ReadJson.getInstance().getValueFromJsonKey("device_conf.json", "server");
        bsUser = ReadJson.getInstance().getValueFromJsonKey("device_conf.json", "user");
        bsKey = ReadJson.getInstance().getValueFromJsonKey("device_conf.json", "key");

    }

    /**
     * Function return the url that is passed into AndroidDriver(new URL(<here></here>))
     * @param setup
     * @return
     */
    private String setURL(String setup)
    {
//        logger.debug("Setting up url for the mode - " +setup);
        switch (setup.toLowerCase()) {
            case "local":
                return getProperties.get("SeverAddress");//URL to be assigned programmatically once when Appium server code is integrated. #ServerChange

            case  "browserstack":
                return "https://"+bsUser+":"+bsKey+"@"+server+"/wd/hub";
            default:
                return "Condition failed";

        }
    }

    /***
     * Function return path to ipa or apk file to execute in local machine or bs id.
     * This is passed into MobileCapability.app
     * @return
     */
    private String getAppPath(String setUp)
    {
        switch (setup.toLowerCase()) {
            case "local":
                locateAppInLocal();
                //Path to apk/ipa is stored with key name as 'apk' and ipa'
                return getProperties.get(
                        runON.equalsIgnoreCase("android")?"apk": Boolean.parseBoolean(getProperties.get("Simulator")) ?"app":"ipa"
                );
            case  "browserstack":
                return "<null>";  //"bs://70c20d9dedd7a97f610579d9c2c616938d1a9f7f" //Need to develop
            default:
                return null;
        }
    }


    private void initiateDriver()
    {

        try {
            if(runON.equalsIgnoreCase("WEBSITE"))
            {

                //With runOn identified as Website, now browser value is picked up (chrome/firefox)
                driver = new RemoteWebDriver(new URL(url), getCapabilities(runONFromProperty));
                driver.manage().window().maximize();
                driver.manage().timeouts().implicitlyWait(5, TimeUnit.SECONDS);

            }else if(runON.equalsIgnoreCase("ANDROID"))
            {

                appiumDriver.set(new AndroidDriver(new URL(appiumServerURL), getCapabilities(runONFromProperty)));
                appiumDriver.get().manage().timeouts().implicitlyWait(1, TimeUnit.SECONDS);
            }else if(runON.equalsIgnoreCase("IOS"))
            {
                appiumDriver.set(new IOSDriver(new URL(appiumServerURL), getCapabilities(runONFromProperty)));
                appiumDriver.get().manage().timeouts().implicitlyWait(1, TimeUnit.SECONDS);
            }
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /****
     * function will locate and add .ipa/.app files.
     * one can place in custom path and mentioned the` path in AppPath key available in config.properties
     * if "AppPath" is config.properties is empty then it will try locating files in workspace.
     *
     *
     */

    private void locateAppInLocal()
    {
        //if AppPath in config.properties is null or empty then work space directory gets assigned.
        String pathToFile = Optional.ofNullable(getProperties.get("AppPath")).orElse(System.getProperty("user.dir"));
        try
        {
            File fileObj = new File(pathToFile);
            if(fileObj.isDirectory() && fileObj.exists()) {
                if(fileObj.list().length==0) {
                }
                getProperties.putAll(Arrays.asList(fileObj.list()).stream().filter(file -> getFileExtension(file).equalsIgnoreCase("apk")
                        || getFileExtension(file).equalsIgnoreCase("ipa") || getFileExtension(file).equalsIgnoreCase("app")).distinct().limit(3)
                        .collect(Collectors.toMap(x -> getFileExtension(x), x -> pathToFile+"/"+x)));
                getProperties.forEach((k, v) -> {
                });
            }
        }catch(Exception e)
        {
            //fatal exception. Terminate the process
        }
    }
    //function to obtain the extension of file eg:.xlsx, .ipa., .apk
    private String getFileExtension(Object fileName)
    {
        if(((String)fileName).lastIndexOf(".")!=-1 && ((String)fileName).lastIndexOf(".")!=-1 )
            return ((String)fileName).substring(((String)fileName).lastIndexOf(".")+1);
        else
            return "";
    }

    //unused
    public RemoteWebDriver getDriver()
    {
        if(driver==null)
            throw new RuntimeException("Driver has not been Instantiated");

        return driver;
    }

    public AppiumDriver getAppiumDriver() {
        if(appiumDriver.get()==null)
            throw new RuntimeException("Driver has not been instantiated");
        System.out.println("get by Thread "+Thread.currentThread().getId()+" - "+ appiumDriver.get());
        return appiumDriver.get();
    }


    private DesiredCapabilities getCapabilities(String runONValue)
    {
        DesiredCapabilities capabilities = null;

        if (runONValue.equalsIgnoreCase("WEBSITE"))
        {
            switch(browser.toLowerCase())
            {
                case "firefox":
                    capabilities = DesiredCapabilities.firefox();
                    capabilities.setBrowserName("firefox");
                    capabilities.setPlatform(Platform.ANY);

                case "chrome":
                    //ChromeDriverManager.getInstance().setup();
                    //System.setProperty("webgetDriver().chrome.getDriver()","/home/" + System.getProperty("user.name") + "/Documents/chromegetDriver()");
                    capabilities = DesiredCapabilities.chrome();
                    ChromeOptions options = new ChromeOptions();
                    options.setExperimentalOption("excludeSwitches", Arrays.asList("disable-component-update")); //To Play DRM Content
                    capabilities.setBrowserName("chrome");
                    capabilities.setCapability(ChromeOptions.CAPABILITY, options);
                    capabilities.setPlatform(Platform.ANY);
                case "ie":
                    //InternetExplorerDriverManager.getInstance().setup();
                    //System.setProperty("webgetDriver().ie.getDriver()", "../../../../resources/IEDriverServer.exe");
                    capabilities = DesiredCapabilities.internetExplorer();
                    capabilities.setBrowserName("internet explorer");
                    capabilities.setCapability("ie.ensureCleanSession", true);
                    capabilities.setPlatform(Platform.WINDOWS);
            };
            capabilities.setCapability(CapabilityType.ACCEPT_SSL_CERTS, true);
        }
        //Mobile_Site
        else if (runONValue.contains("_SITE"))
        {

            switch (runONValue.toLowerCase())
            {
                case "android_site":
                    capabilities = DesiredCapabilities.android();
                    capabilities.setCapability(MobileCapabilityType.BROWSER_NAME, mbrowser);
                case "ios_site":
                    capabilities = DesiredCapabilities.iphone();
                    capabilities.setCapability(MobileCapabilityType.BROWSER_NAME, mbrowser);//likey duplicate

            };
            capabilities.setCapability(MobileCapabilityType.PLATFORM_VERSION, osVersion);
            capabilities.setCapability(MobileCapabilityType.PLATFORM_NAME,runON);
            capabilities.setCapability(MobileCapabilityType.DEVICE_NAME, deviceName);
        }
        else if (runONValue.contains("_APP"))
        {

            //String version=Base.getAndroidVersion().trim();
            capabilities = new DesiredCapabilities();
            switch(runONValue.toLowerCase())
            {
                case "android_app":
                    //
                    capabilities.setCapability(AndroidMobileCapabilityType.APP_PACKAGE, getProperties.get("AndroidAppPackage"));
                    capabilities.setCapability(AndroidMobileCapabilityType.APP_ACTIVITY, getProperties.get("AndroidAppActivity"));
                    capabilities.setCapability("autoGrantPermissions", true);
                    capabilities.setCapability("unicodeKeyboard", true);
                    capabilities.setCapability("resetKeyboard", true);
                    //Hide soft keyboard
                    // capabilities.setCapability("enforceAppInstall", true);
                    System.out.println("appUrl:= "+appUrl);
                    break;

                case "ios_app":
                    capabilities.setCapability("autoAcceptAlerts", true);
                    capabilities.setCapability("waitForAppScript", "$.delay(8000);$.acceptAlert()");
                    capabilities.setCapability("autoAcceptAlerts",true);
                    capabilities.setCapability("udid",deviceID );

            };

            capabilities.setCapability(MobileCapabilityType.DEVICE_NAME, deviceName);
            capabilities.setCapability(MobileCapabilityType.PLATFORM_NAME, runON);
            capabilities.setCapability(MobileCapabilityType.PLATFORM_VERSION, osVersion);
            capabilities.setCapability("name", getProperties.get("TestName"));
            capabilities.setCapability("browserstack.debug", "true");
            capabilities.setCapability("browserstack.networkLogs", "true");
            capabilities.setCapability("browserstack.appium_version", "1.18.0");
            capabilities.setCapability(MobileCapabilityType.AUTOMATION_NAME,automationName);
            capabilities.setCapability(MobileCapabilityType.APP, appUrl);
            capabilities.setCapability(MobileCapabilityType.NEW_COMMAND_TIMEOUT, 180);
            //clears app data(cache)
            capabilities.setCapability(MobileCapabilityType.EVENT_TIMINGS,true);
            capabilities.setCapability("noReset", false);

            // reinstall the app
            //capabilities.setCapability("fullReset", true);


        }

        return capabilities;
    }

}
