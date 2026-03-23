package deletingskillset;

import java.io.FileInputStream;
import java.time.Duration;
import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DeletingSkillSet {

    public static void main(String[] args) throws InterruptedException {

        // Run on Chrome
        System.out.println("***Starting test on Chrome*** ");
        WebDriver chromeDriver = new ChromeDriver();
        runTest(chromeDriver);
        System.out.println("***Chrome test completed and browser closed*** \n");

        // Run on Edge
        System.out.println("***Starting test on Edge***");
        WebDriver edgeDriver = new EdgeDriver();
        runTest(edgeDriver);
        System.out.println("***Edge test completed and browser closed*** ");
    }

    // Encapsulate your existing test flow so it can be reused
    public static void runTest(WebDriver driver) throws InterruptedException {
        driver.manage().window().maximize();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
        System.out.println("Navigated to OrangeHRM site");
        try {
            // --- Read test data from Excel ---
            FileInputStream fis = new FileInputStream("MP.xlsx");
            XSSFWorkbook wb = new XSSFWorkbook(fis);
            XSSFSheet sheet = wb.getSheet("Sheet1");
            XSSFRow r1 = sheet.getRow(1);

            XSSFCell c0 = r1.getCell(0); // username
            XSSFCell c1 = r1.getCell(1); // password
            XSSFCell c2 = r1.getCell(2); // job category
            XSSFCell c3 = r1.getCell(3); // skill name
            XSSFCell c4 = r1.getCell(4); // skill description

            String userName = c0.toString().trim();
            String password = c1.toString().trim();
            String jobCategory = c2.toString().trim();
            String skillName = c3.toString().trim();
            String skillDescription = c4.toString().trim();
            
            
        // --- LOGIN ---
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys(userName);
            driver.findElement(By.name("password")).sendKeys(password);
            driver.findElement(By.xpath("//button[@type='submit']")).click();
            System.out.println("Login successful");

            // --- NAVIGATE: Admin -> Job -> Job Categories ---
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Admin"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[normalize-space()='Job']"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Job Categories"))).click();
            System.out.println("Navigated to Job Categories");

            // ADD JOB CATEGORY
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add']"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@class='oxd-input oxd-input--active'])[2]")))
                  .sendKeys(jobCategory);
            driver.findElement(By.xpath("//button[@type='submit']")).click();
            System.out.println("Job category added successfully");

            // DELETE JOB CATEGORY
            deleteRecord(driver, wait, jobCategory);
            System.out.println("Job category deleted successfully");

            // --- NAVIGATE: Qualifications -> Skills ---
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[normalize-space()='Qualifications']"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Skills"))).click();
            System.out.println("Navigated to Skills");

            // ADD SKILL
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add']"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@class='oxd-input oxd-input--active'])[2]")))
                  .sendKeys(skillName);
            driver.findElement(By.xpath("//textarea[@placeholder='Type description here']")).sendKeys(skillDescription);
            driver.findElement(By.xpath("//button[@type='submit']")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-toast")));
            System.out.println("Skill added successfully");

            // DELETE SKILL
            // Wait until the row is visible before deletion
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[@role='row'][contains(normalize-space(.),'" + skillName + "')]")
            ));
            deleteRecord(driver, wait, skillName);
            System.out.println("Skill deleted successfully");

            wb.close();
            fis.close();
        } catch (Exception e) {
            System.out.println(e);
        }
        driver.quit();
    }

    // --- Method with Explicit Wait Logic ---
    public static void deleteRecord(WebDriver driver, WebDriverWait wait, String value) {
        String normalizedValue = value.trim();
        By rowLocator = By.xpath("//div[@class='oxd-table-body']//div[@role='row']//div[contains(normalize-space(text()),'" + normalizedValue + "')]");
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));

        List<WebElement> rows = driver.findElements(By.xpath("//div[@class='oxd-table-body']//div[@role='row']"));

        for (WebElement row : rows) {
            if (row.getText().trim().contains(normalizedValue)) {
                WebElement trashBtn = row.findElement(By.xpath(".//button//i[contains(@class,'bi-trash')]"));
                wait.until(ExpectedConditions.elementToBeClickable(trashBtn)).click();

                WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Yes, Delete']")));
                confirmBtn.click();
                System.out.println("Successfully deleted record: " + normalizedValue);

                wait.until(ExpectedConditions.invisibilityOfElementLocated(rowLocator));
                wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("oxd-toast")));
                break;
            }
        }
    }
}




















