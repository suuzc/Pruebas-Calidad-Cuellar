package com.fca.calidad.funcionales;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MernCrudTest {

    private String baseUrl;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        baseUrl = "https://mern-crud-mpfr.onrender.com/";
        driver = new ChromeDriver();
        driver.manage().window().maximize();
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

    private void cerrarModal() {
        WebElement closeIcon = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("div.ui.modal i.close.icon")));
        closeIcon.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal")));
    }

    private void llenarFormularioYEnviar(String nombre, String email, String edad, String genero, String textoBoton) {
        WebElement nameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        nameInput.clear();
        nameInput.sendKeys(nombre);

        if (email != null) {
            WebElement emailInput = driver.findElement(By.name("email"));
            emailInput.clear();
            emailInput.sendKeys(email);
        }

        if (edad != null) {
            WebElement ageInput = driver.findElement(By.name("age"));
            ageInput.clear();
            ageInput.sendKeys(edad);
        }

        if (genero != null) {
            WebElement genderDropdown = driver.findElement(
                    By.cssSelector("div.ui.modal div.ui.selection.dropdown"));
            genderDropdown.click();

            WebElement genderOption = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@class,'modal')]//div[@role='option']//span[text()='" + genero + "']")));
            genderOption.click();
        }

        WebElement submitBtn = driver.findElement(
                By.xpath("//div[contains(@class,'modal')]//button[text()='" + textoBoton + "']"));
        submitBtn.click();
    }

    private void crearUsuarioAuxiliar(String nombre, String email, String edad, String genero) {
        abrirModalAgregar();
        llenarFormularioYEnviar(nombre, email, edad, genero, "Add");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        cerrarModal();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//tbody//tr[td[text()='" + email + "']]")));
    }

    // 1. Crear un usuario - camino feliz
    @Test
    public void testCrearUsuarioCaminoFeliz() {
        driver.get(baseUrl);
        String nombre = "Usuario Selenium";
        String emailUnico = "selenium_" + System.currentTimeMillis() + "@correo.com";

        abrirModalAgregar();
        llenarFormularioYEnviar(nombre, emailUnico, "25", "Male", "Add");

        WebElement successMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        String textoExito = successMessage.getText();
        assertThat(textoExito).contains("Nice one!");
        assertThat(textoExito).contains("Successfully added!");

        cerrarModal();
        WebElement celdaEmail = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//td[text()='" + emailUnico + "']")));
        assertThat(celdaEmail.isDisplayed()).isTrue();
    }

    // 2. Crear usuario - no feliz con correo repetido
    @Test
    public void testCrearUsuarioCorreoRepetido() {
        driver.get(baseUrl);
        WebElement primerCorreoCelda = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("table tbody tr:first-child td:nth-child(2)")));
        String correoExistente = primerCorreoCelda.getText().trim();

        abrirModalAgregar();
        llenarFormularioYEnviar("Usuario Duplicado", correoExistente, "30", "Female", "Add");

        WebElement warningMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.yellow.warning.message")));
        String textoAdvertencia = warningMessage.getText();
        assertThat(textoAdvertencia).contains("Woah!");
        assertThat(textoAdvertencia.toLowerCase()).contains("email");
    }

    // 3. Actualizar usuario - camino feliz
    @Test
    public void testActualizarUsuarioCaminoFeliz() {
        driver.get(baseUrl);
        String emailPrueba = "actualizar_" + System.currentTimeMillis() + "@correo.com";
        String nombreActualizado = "Usuario Editado";

        crearUsuarioAuxiliar("Usuario Original", emailPrueba, "24", "Male");

        WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[td[text()='" + emailPrueba + "']]//button[text()='Edit']")));
        editBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.modal")));

        llenarFormularioYEnviar(nombreActualizado, null, "31", null, "Save");

        WebElement successMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        String textoExito = successMessage.getText();
        assertThat(textoExito).contains("Nice one!");
        assertThat(textoExito).contains("Successfully");

        cerrarModal();
        WebElement celdaNombreActualizado = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[text()='" + emailPrueba + "']]//td[text()='"
                                + nombreActualizado + "']")));
        assertThat(celdaNombreActualizado.isDisplayed()).isTrue();
    }

    // 4. Actualizar usuario - camino no feliz - correo invalido, formato incorrecto
    @Test
    public void testActualizarUsuarioCorreoInvalido() {
        driver.get(baseUrl);
        WebElement editBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("table tbody tr:first-child button.ui.blue.button")));
        editBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.modal")));

        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("email")));
        emailInput.clear();
        emailInput.sendKeys("correo_invalido");

        WebElement saveBtn = driver.findElement(
                By.xpath("//div[contains(@class,'modal')]//button[text()='Save']"));
        saveBtn.click();

        JavascriptExecutor js = (JavascriptExecutor) driver;
        Boolean esValido = (Boolean) js.executeScript("return arguments[0].checkValidity();", emailInput);
        String mensajeValidacion = (String) js.executeScript("return arguments[0].validationMessage;", emailInput);
        WebElement successMessage = driver.findElement(By.cssSelector("div.ui.green.success.message"));

        assertThat(esValido).isFalse();
        assertThat(mensajeValidacion).isNotBlank();
        assertThat(successMessage.isDisplayed()).isFalse();
    }

    // 5. Borrar
    @Test
    public void testBorrarUsuario() {
        driver.get(baseUrl);
        String emailBorrar = "borrar_" + System.currentTimeMillis() + "@correo.com";

        crearUsuarioAuxiliar("Usuario Borrar", emailBorrar, "28", "Female");

        WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[td[text()='" + emailBorrar + "']]//button[text()='Delete']")));
        deleteBtn.click();

        WebElement confirmYesBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.modal div.actions button.ui.red.button")));
        confirmYesBtn.click();

        wait.until(ExpectedConditions.numberOfElementsToBe(
                By.xpath("//table//tbody//tr[td[text()='" + emailBorrar + "']]"), 0));
        assertThat(driver.findElements(
                By.xpath("//table//tbody//tr[td[text()='" + emailBorrar + "']]"))).isEmpty();
    }

    // 6. Buscar usuario en la tabla
    @Test
    public void testBuscarUsuarioEnTabla() {
        driver.get(baseUrl);
        WebElement primeraFilaCorreo = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("table tbody tr:first-child td:nth-child(2)")));
        String emailBuscado = primeraFilaCorreo.getText().trim();

        WebElement filaEncontrada = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[text()='" + emailBuscado + "']]")));

        assertThat(filaEncontrada.isDisplayed()).isTrue();
        assertThat(filaEncontrada.findElement(By.cssSelector("td:nth-child(1)")).getText()).isNotBlank();
        assertThat(filaEncontrada.findElement(By.cssSelector("td:nth-child(2)")).getText()).isEqualTo(emailBuscado);
    }
}
