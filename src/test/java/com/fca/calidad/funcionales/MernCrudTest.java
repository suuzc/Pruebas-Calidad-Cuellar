package com.fca.calidad.funcionales;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MernCrudTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        // Tiempo amplio por posible arranque en frío del servidor gratuito de Render
        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void abrirModalAgregar() {
        WebElement addNewBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Add New']")));
        addNewBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.modal")));
    }

    private void llenarFormularioYEnviar(String nombre, String email, String edad, String genero) {
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        nameInput.clear();
        nameInput.sendKeys(nombre);

        WebElement emailInput = driver.findElement(By.name("email"));
        emailInput.clear();
        emailInput.sendKeys(email);

        WebElement ageInput = driver.findElement(By.name("age"));
        ageInput.clear();
        ageInput.sendKeys(edad);

        // Dropdown de Semantic UI React para Gender
        WebElement genderDropdown = driver.findElement(
                By.cssSelector("div.ui.modal div.ui.selection.dropdown"));
        genderDropdown.click();

        WebElement genderOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'modal')]//div[@role='option']//span[text()='" + genero + "']")));
        genderOption.click();

        WebElement addBtn = driver.findElement(
                By.xpath("//div[contains(@class,'modal')]//button[text()='Add']"));
        addBtn.click();
    }

    @Test
    public void testCrearUsuarioCaminoFeliz() {
        // Arrange
        driver.get(BASE_URL);
        String nombre = "Usuario Selenium";
        String emailUnico = "selenium_" + System.currentTimeMillis() + "@correo.com";
        String edad = "25";
        String genero = "Male";

        // Act
        abrirModalAgregar();
        llenarFormularioYEnviar(nombre, emailUnico, edad, genero);

        // Assert: mensaje de éxito en el modal
        WebElement successMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        String textoExito = successMessage.getText();
        assertThat(textoExito).contains("Nice one!");
        assertThat(textoExito).contains("Successfully added!");

        // Cerrar modal y verificar que el usuario aparezca en la tabla
        driver.findElement(By.cssSelector("div.ui.modal i.close.icon")).click();
        WebElement celdaEmail = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//td[text()='" + emailUnico + "']")));
        assertThat(celdaEmail.isDisplayed()).isTrue();
    }

    @Test
    public void testCrearUsuarioCorreoRepetido() {
        // Arrange: obtener un correo ya registrado de la primera fila de la tabla
        driver.get(BASE_URL);
        WebElement primerCorreoCelda = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("table tbody tr:first-child td:nth-child(2)")));
        String correoExistente = primerCorreoCelda.getText().trim();

        // Act: intentar crear un nuevo usuario usando ese mismo correo
        abrirModalAgregar();
        llenarFormularioYEnviar("Usuario Duplicado", correoExistente, "30", "Female");

        // Assert: mensaje de advertencia por correo repetido
        WebElement warningMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.yellow.warning.message")));
        String textoAdvertencia = warningMessage.getText();
        assertThat(textoAdvertencia).contains("Woah!");
        assertThat(textoAdvertencia.toLowerCase()).contains("email");
    }
}
