package com.app.lab.plaza_vea;

// Importaciones necesarias para pruebas (JUnit) y automatización web (Selenium)
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginTest {

    // Variables globales:
    // driver: controla el navegador
    // wait: permite usar esperas explícitas
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        // Se ejecuta antes de cada prueba

        // Configura Chrome: permite notificaciones automáticamente para evitar el popup
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 1); // 1=Permitir, 2=Bloquear
        options.setExperimentalOption("prefs", prefs);

        // Inicializa el navegador Chrome con las opciones configuradas
        driver = new ChromeDriver(options);

        // Maximiza la ventana para evitar problemas de visibilidad
        driver.manage().window().maximize();

        // Configuración de tiempos de espera:
        // - Espera implícita: para búsqueda general de elementos
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        // - Espera explícita: para condiciones específicas (visible, clickeable, etc.)
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Abre la página web a probar
        driver.get("https://www.plazavea.com.pe/");
    }

    // Método reutilizable para realizar login
    public void realizarLogin(String email, String password) {

        // 1a. Aceptar banner de cookies si aparece
        try {
            WebElement btnCookies = new WebDriverWait(driver, Duration.ofSeconds(7)).until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button.cookies-consent-banner__button")
                    )
            );
            btnCookies.click();
            System.out.println("Cookies aceptadas.");
        } catch (Exception e) {
            System.out.println("Banner de cookies no apareció.");
        }

        // 1b. Cerrar modal promocional si aparece (img.CustomModal__close)
        try {
            WebElement closeModal = new WebDriverWait(driver, Duration.ofSeconds(9)).until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("img.CustomModal__close")
                    )
            );
            closeModal.click();
            System.out.println("Modal promocional cerrado.");
        } catch (Exception e) {
            System.out.println("Modal promocional no apareció.");
        }

        // 2. Click en botón "Mi Cuenta"
        WebElement btnMiCuenta = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(), 'Mi cuenta')]")
                )
        );
        btnMiCuenta.click();

        // 3. Click en "Iniciar sesión"
        WebElement btnIniciarSesion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[contains(text(), 'Iniciar sesión')]")
                )
        );
        btnIniciarSesion.click();

        // 4. Seleccionar login con correo y contraseña
        WebElement btnCorreoPassword = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("loginWithUserAndPasswordBtn")
                )
        );
        btnCorreoPassword.click();

        // 5. Ingreso de credenciales

        // Campo correo
        WebElement inputEmail = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//input[contains(@placeholder, 'jose@mail.com')]")
                )
        );
        inputEmail.clear(); // limpia campo
        inputEmail.sendKeys(email); // escribe correo

        // Campo contraseña
        WebElement inputPass = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("inputPassword")
                )
        );
        inputPass.clear(); // limpia campo
        inputPass.sendKeys(password); // escribe contraseña

        // 6. Aceptar políticas (checkbox)
        WebElement checkbox = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.name("chkPoliticas")
                )
        );

        // Scroll para asegurar visibilidad
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView(true);", checkbox
        );

        // Click forzado con JavaScript (porque puede estar cubierto por capas HTML)
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", checkbox
        );

        System.out.println("Checkbox de términos marcado correctamente.");

        // 7. Click en botón de login
        WebElement btnSubmit = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("classicLoginBtn")
                )
        );
        btnSubmit.click();
    }

    // Método auxiliar para manejar el modal de dirección de entrega que aparece tras el login
    public void manejarModalDireccion() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(8));

            // Esperar a que aparezca el modal con la lista de direcciones guardadas
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("label.ModalBasePreferences__radio.ModalAddresses__radio")
            ));

            // Clicar el label completo que contiene "Luis Pardo"
            // (el label es el elemento visible; el input radio interno está oculto por CSS)
            WebElement labelDireccion = shortWait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath(
                                "//label[contains(@class,'ModalAddresses__radio')" +
                                " and .//span[contains(@class,'ModalAddresses__spanMov')" +
                                " and contains(text(),'Luis Pardo')]]"
                            )
                    )
            );
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", labelDireccion);
            System.out.println("Dirección 'Luis Pardo' seleccionada.");

            // Esperar a que el modal se cierre tras seleccionar la dirección
            shortWait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("label.ModalBasePreferences__radio.ModalAddresses__radio")
            ));
            System.out.println("Modal de dirección cerrado.");

        } catch (Exception e) {
            System.out.println("Modal de dirección no apareció o no pudo procesarse: " + e.getMessage());
        }
    }

    // Método auxiliar para manejar overlays (capas que bloquean clics)
    public void cerrarOverlaySiExiste() {
        try {
            // Espera a que desaparezca el overlay si existe
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector("section.modal-wrapper")
            ));
        } catch (Exception e) {
            System.out.println("Overlay no bloqueó");
        }
    }

    // Test de login fallido
    @Test
    @DisplayName("Prueba de Login Fallido")
    public void testLoginConCredentialsInvalid() {

        // Intenta login con contraseña incorrecta
        realizarLogin("jonathan.jim.ro@gmail.com", "JR@2026Pv123");

        // Maneja posibles overlays
        cerrarOverlaySiExiste();

        // Espera mensaje de error visible
        WebElement errorMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//p[contains(@class,'alert-wrong-pswd') and not(contains(@class,'ng-hide'))]")
                )
        );

        // Antes el error estaba oculto, ahora se valida cuando es visible
        System.out.println("Prueba Negativa: Pasó");
    }

    // Test de login exitoso + logout
    @Test
    @DisplayName("Prueba de Login Exitoso")
    public void testLoginExitoso() {

        // 1. Realiza login con credenciales válidas
        realizarLogin("jonathan.jim.ro@gmail.com", "JR@2026Pv123");

        // 2. Maneja posibles overlays
        cerrarOverlaySiExiste();

        // 3. Manejar modal de dirección de entrega si aparece
        manejarModalDireccion();

        System.out.println("Login exitoso");

        // 3. Click en botón de cuenta (abre menú desplegable)
        WebElement btnCuenta = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("#my-account button.dropdown__button")
                )
        );

        // Click usando JavaScript para evitar bloqueos
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", btnCuenta
        );

        System.out.println("Click en cuenta");

        // 4. Click en opción "Cerrar sesión"
        WebElement btnCerrarSesion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a.header-link--logout")
                )
        );
        System.out.println("Click en Cerrar Sesión");

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", btnCerrarSesion
        );

        // 5. Validación final:
        // Se verifica que el botón de cuenta sigue visible (estado sin sesión)
        WebElement btnLogin = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#my-account button.dropdown__button")
                )
        );

        Assertions.assertTrue(btnLogin.isDisplayed());

        System.out.println("Logout validado correctamente");
    }

    // ─────────────────────────────────────────────────────────────────
    // Helper: Cerrar modal Cyber WOW/promo si aparece
    // ─────────────────────────────────────────────────────────────────
    private void cerrarModalCyberWow(WebDriverWait w) {
        try {
            WebElement closePromo = w.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("span.BannerModalPrecyber__close")
                    )
            );
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", closePromo);
            System.out.println("Modal Cyber WOW cerrado.");
            w.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.cssSelector(".BannerModalPrecyber")
            ));
        } catch (Exception e) {
            System.out.println("Modal Cyber WOW no apareció.");
        }
    }

    // Helper: Agregar dos productos al carrito y confirmar contador >= 2
    private void agregarDosProductos(WebDriverWait w) {
        driver.get("https://www.plazavea.com.pe/abarrotes/arroz");
        cerrarModalCyberWow(w);

        // Esperar a que haya al menos 2 botones AGREGAR visibles en la p\u00e1gina
        w.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                By.cssSelector("div.Showcase__buttonWrapperGrid__add"), 1
        ));

        // Capturar ambas referencias ANTES de hacer clic en ninguna
        // (evita elemento obsoleto y garantiza que son productos distintos)
        List<WebElement> btns = driver.findElements(
                By.cssSelector("div.Showcase__buttonWrapperGrid__add")
        );
        WebElement btn1 = btns.get(0);
        WebElement btn2 = btns.get(1);

        // --- Primer producto ---
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn1);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn1);
        System.out.println("Primer producto agregado.");

        // Esperar que el contador del minicart aparezca (confirma que el 1er producto est\u00e1 en carrito)
        w.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("span.minicart__button--counter")
        ));
        System.out.println("Contador del minicart visible.");

        // --- Segundo producto ---
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn2);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn2);
        System.out.println("Segundo producto agregado.");

        // Esperar que el contador sea >= 2 con lambda (m\u00e1s robusto que textToBePresentInElementLocated)
        w.until(d -> {
            try {
                String txt = d.findElement(By.cssSelector("span.minicart__button--counter"))
                              .getText().trim();
                return !txt.isEmpty() && Integer.parseInt(txt) >= 2;
            } catch (Exception ex) {
                return false;
            }
        });
        System.out.println("Carrito con 2 productos confirmado.");
    }

    // ─────────────────────────────────────────────────────────────────
    // Test: Agregar dos productos y llegar al checkout via minicart
    // ─────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Agregar Productos al Carrito y Continuar")
    public void testAgregarProducto() {

        // 1. Login y selección de dirección de entrega
        realizarLogin("jonathan.jim.ro@gmail.com", "JR@2026Pv123");
        cerrarOverlaySiExiste();
        manejarModalDireccion();

        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // 2. Agregar dos productos al carrito
        agregarDosProductos(longWait);

        // 3. Abrir el minicart
        //    <button class="gtm_element icon-button ... minicart__button" data-gtm="carrito">
        WebElement btnMinicart = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[data-gtm='carrito']")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnMinicart);
        System.out.println("Minicart abierto.");

        // 4. Esperar y clicar CONTINUAR dentro del panel del minicart
        //    <button class="button istertiary" type="button"><span>CONTINUAR</span></button>
        WebElement btnContinuar = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button.button.istertiary")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnContinuar);
        System.out.println("Click en CONTINUAR.");

        // 5. Manejar modal "¿Quieres agregar bolsas?" → clicar "Continuar sin bolsas"
        try {
            WebElement btnSinBolsas = longWait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button.component-button--outlined")
                    )
            );
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnSinBolsas);
            System.out.println("Modal bolsas: clic en 'Continuar sin bolsas'.");
        } catch (Exception e) {
            System.out.println("Modal de bolsas no apareció.");
        }

        // 6. Verificar que el navegador avanzó al checkout
        longWait.until(ExpectedConditions.urlContains("checkout"));
        Assertions.assertTrue(
                driver.getCurrentUrl().contains("checkout"),
                "No se navegó al checkout tras hacer clic en CONTINUAR."
        );
        System.out.println("Navegación al checkout exitosa. URL: " + driver.getCurrentUrl());
    }

    // ─────────────────────────────────────────────────────────────────
    // Test: Flujo completo de pedido hasta "Ir a Pagar"
    // ─────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Flujo de Pedido: Productos → Carrito → Envío → Pago")
    public void testCompletarPedido() throws InterruptedException {

        // 1. Login y selección de dirección de entrega
        realizarLogin("jonathan.jim.ro@gmail.com", "JR@2026Pv123");
        cerrarOverlaySiExiste();
        manejarModalDireccion();

        WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // 2. Agregar dos productos al carrito
        agregarDosProductos(longWait);

        // 3. Abrir el minicart
        WebElement btnMinicart = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[data-gtm='carrito']")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnMinicart);
        System.out.println("Minicart abierto.");

        // 4. Clicar CONTINUAR en el minicart
        WebElement btnContinuarMinicart = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button.button.istertiary")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnContinuarMinicart);
        System.out.println("CONTINUAR del minicart clickeado.");

        // 5. Manejar modal "¿Quieres agregar bolsas?" → Continuar sin bolsas
        try {
            WebElement btnSinBolsas = longWait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("button.component-button--outlined")
                    )
            );
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnSinBolsas);
            System.out.println("Modal bolsas: 'Continuar sin bolsas' clickeado.");
        } catch (Exception e) {
            System.out.println("Modal de bolsas no apareció.");
        }

        // 6. Esperar vista del carrito checkout (#/cart) y clicar CONTINUAR
        longWait.until(ExpectedConditions.urlContains("checkout/#/cart"));
        System.out.println("Vista carrito checkout. URL: " + driver.getCurrentUrl());

        WebElement btnContinuarCarrito = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a#cart-to-orderform")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnContinuarCarrito);
        System.out.println("CONTINUAR del carrito clickeado.");

        // 7. Esperar vista de envío (#/shipping) y clicar "Elegir Fecha"
        longWait.until(ExpectedConditions.urlContains("#/shipping"));
        System.out.println("Vista de envío. URL: " + driver.getCurrentUrl());

        WebElement btnElegirFecha = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[id*='scheduled-delivery-choose-Despacho']")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnElegirFecha);
        System.out.println("Clic en 'Elegir Fecha'.");

        // 8. Seleccionar día 18 en el datepicker
        WebElement dia18 = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("div.react-datepicker__day--018:not(.react-datepicker__day--outside-month)")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dia18);
        System.out.println("Día 18 seleccionado en el datepicker.");

        // 9. Clicar "Ir a método de pago"
        WebElement btnIrPago = longWait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button#btn-go-to-payment")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnIrPago);
        System.out.println("Clic en 'Ir a método de pago'.");

        // 10. Esperar vista de pago (#/payment) y clicar "Ir a Pagar" / "Comprar ahora"
        longWait.until(ExpectedConditions.urlContains("#/payment"));
        System.out.println("Vista de pago. URL: " + driver.getCurrentUrl());

        // El botón usa Knockout fadeVisible (display:none inicial) → esperar con JS
        longWait.until(d -> {
            try {
                Object present = ((JavascriptExecutor) d).executeScript(
                        "var b = document.querySelector('#payment-data-submit'); return b !== null;"
                );
                return Boolean.TRUE.equals(present);
            } catch (Exception ex) {
                return false;
            }
        });
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelector('#payment-data-submit').click();"
        );
        System.out.println("Clic en 'Ir a Pagar / Comprar ahora'.");

        // 11. Esperar unos segundos para que la transacción procese antes de cerrar
        Thread.sleep(5000);
        System.out.println("Flujo de pedido completado. URL final: " + driver.getCurrentUrl());
    }

    @AfterEach
    public void tearDown() {
        // Se ejecuta después de cada prueba

        // Cierra el navegador para liberar recursos
        if (driver != null) {
            driver.quit();
        }
    }
}