from docx import Document
from docx.shared import Pt, RGBColor, Inches, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import datetime

doc = Document()

# ── Estilos globales ──────────────────────────────────────────────────────────
style = doc.styles['Normal']
style.font.name = 'Calibri'
style.font.size = Pt(11)

def set_col_width(col, width):
    for cell in col.cells:
        cell.width = width

def heading(text, level=1, color=RGBColor(0x9D, 0x1E, 0x23)):
    p = doc.add_heading(text, level=level)
    for run in p.runs:
        run.font.color.rgb = color
        run.font.bold = True
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    return p

def subheading(text):
    return heading(text, level=2, color=RGBColor(0x33, 0x33, 0x33))

def body(text):
    p = doc.add_paragraph(text)
    p.style = doc.styles['Normal']
    return p

def paso_table(numero, nombre, descripcion, selector, resultado_esperado):
    """Tabla de paso con espacio para captura."""
    doc.add_paragraph()
    tbl = doc.add_table(rows=2, cols=2)
    tbl.style = 'Table Grid'
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER

    # Fila de encabezado del paso
    hdr = tbl.rows[0].cells
    hdr[0].merge(hdr[1])
    p = hdr[0].paragraphs[0]
    run = p.add_run(f"PASO {numero}:  {nombre}")
    run.bold = True
    run.font.size = Pt(11)
    run.font.color.rgb = RGBColor(0xFF, 0xFF, 0xFF)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    # Fondo rojo Plaza Vea
    tc = hdr[0]._tc
    tcPr = tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:fill'), '9D1E23')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:val'), 'clear')
    tcPr.append(shd)

    # Fila de contenido
    info_cell = tbl.rows[1].cells[0]
    img_cell  = tbl.rows[1].cells[1]

    # Columna izquierda: detalles
    info_cell.width = Cm(9)
    info_p = info_cell.paragraphs[0]
    info_p.clear()

    def add_field(label, value):
        p2 = info_cell.add_paragraph()
        r1 = p2.add_run(f"{label}: ")
        r1.bold = True
        r1.font.size = Pt(10)
        r2 = p2.add_run(value)
        r2.font.size = Pt(10)

    add_field("Descripción", descripcion)
    add_field("Selector / Acción", selector)
    add_field("Resultado esperado", resultado_esperado)

    # Columna derecha: espacio para captura
    img_cell.width = Cm(8)
    p3 = img_cell.paragraphs[0]
    p3.clear()
    r = p3.add_run("[ Insertar captura de pantalla ]")
    r.font.color.rgb = RGBColor(0xAA, 0xAA, 0xAA)
    r.font.italic = True
    r.font.size = Pt(10)
    p3.alignment = WD_ALIGN_PARAGRAPH.CENTER
    # Altura mínima visual (líneas en blanco)
    for _ in range(6):
        img_cell.add_paragraph()

    doc.add_paragraph()

# ─────────────────────────────────────────────────────────────────────────────
# PORTADA
# ─────────────────────────────────────────────────────────────────────────────
p_title = doc.add_paragraph()
p_title.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p_title.add_run("INFORME DE PRUEBAS AUTOMATIZADAS")
run.bold = True
run.font.size = Pt(22)
run.font.color.rgb = RGBColor(0x9D, 0x1E, 0x23)

p_sub = doc.add_paragraph()
p_sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
run2 = p_sub.add_run("Plaza Vea — Flujo Completo de Pedido (Selenium / JUnit 5)")
run2.font.size = Pt(14)
run2.font.color.rgb = RGBColor(0x44, 0x44, 0x44)

doc.add_paragraph()
p_meta = doc.add_paragraph()
p_meta.alignment = WD_ALIGN_PARAGRAPH.CENTER
p_meta.add_run(f"Fecha: {datetime.date.today().strftime('%d de %B de %Y')}    |    Elaborado por: QA Team")

doc.add_page_break()

# ─────────────────────────────────────────────────────────────────────────────
# 1. RESUMEN EJECUTIVO
# ─────────────────────────────────────────────────────────────────────────────
heading("1. RESUMEN EJECUTIVO")
body(
    "El presente informe documenta la ejecución automatizada del flujo completo de compra "
    "en el sitio web www.plazavea.com.pe utilizando Selenium WebDriver (Java 25) y JUnit 5. "
    "Las pruebas cubren desde el inicio de sesión hasta la confirmación del pago, "
    "pasando por la selección de productos, gestión del carrito y proceso de envío."
)
doc.add_paragraph()

# Tabla resumen
tbl_res = doc.add_table(rows=6, cols=2)
tbl_res.style = 'Table Grid'
datos = [
    ("Proyecto",         "qa-testing-plaza"),
    ("Framework",        "Selenium 4.35.0 + JUnit 5.10.2"),
    ("Lenguaje / JDK",   "Java 25 (OpenJDK 25.0.2)"),
    ("Sitio bajo prueba","https://www.plazavea.com.pe"),
    ("Clase de prueba",  "com.app.lab.plaza_vea.LoginTest"),
    ("Tests ejecutados", "testAgregarProducto  ✓   |   testCompletarPedido  ✓"),
]
for i, (k, v) in enumerate(datos):
    tbl_res.rows[i].cells[0].text = k
    tbl_res.rows[i].cells[1].text = v
    tbl_res.rows[i].cells[0].paragraphs[0].runs[0].bold = True

doc.add_page_break()

# ─────────────────────────────────────────────────────────────────────────────
# 2. FLUJO COMPLETO — PASO A PASO
# ─────────────────────────────────────────────────────────────────────────────
heading("2. FLUJO COMPLETO — PASO A PASO")
body(
    "A continuación se describe cada paso del flujo automatizado. "
    "Pegue la captura de pantalla correspondiente en el espacio derecho de cada tabla."
)

# ── BLOQUE A: Login ───────────────────────────────────────────────────────────
subheading("A. Inicio de Sesión")

paso_table(
    1, "Aceptar cookies",
    "Al cargar la página principal aparece el banner de consentimiento de cookies.",
    "button.cookies-consent-banner__button  →  click()",
    "El banner desaparece y el sitio queda accesible."
)

paso_table(
    2, "Cerrar modal promocional",
    "Puede aparecer un modal de oferta/promo al cargar la home.",
    "img.CustomModal__close  →  click()",
    "El modal se cierra; la página principal queda visible."
)

paso_table(
    3, "Abrir menú Mi Cuenta",
    "Se hace clic en el botón 'Mi cuenta' del header.",
    "//span[contains(text(), 'Mi cuenta')]  →  click()",
    "Se despliega el menú con la opción 'Iniciar sesión'."
)

paso_table(
    4, "Seleccionar 'Iniciar sesión'",
    "Se selecciona la opción de inicio de sesión en el menú desplegable.",
    "//*[contains(text(), 'Iniciar sesión')]  →  click()",
    "Se abre el modal/panel de autenticación."
)

paso_table(
    5, "Elegir login con correo y contraseña",
    "Se selecciona el método de autenticación por correo electrónico.",
    "#loginWithUserAndPasswordBtn  →  click()",
    "Se muestran los campos de correo y contraseña."
)

paso_table(
    6, "Ingresar credenciales y aceptar políticas",
    "Se completan el correo, la contraseña y se marca el checkbox de políticas.",
    "input[placeholder='jose@mail.com'] + #inputPassword + name='chkPoliticas'  →  sendKeys / JS click",
    "Campos completados y checkbox marcado."
)

paso_table(
    7, "Clic en botón de Login",
    "Se confirma el login con las credenciales ingresadas.",
    "#classicLoginBtn  →  click()",
    "El usuario queda autenticado; la sesión se inicia correctamente."
)

# ── BLOQUE B: Dirección ───────────────────────────────────────────────────────
subheading("B. Selección de Dirección de Entrega")

paso_table(
    8, "Modal de dirección — seleccionar 'Luis Pardo'",
    "Tras el login aparece un modal para confirmar la dirección de entrega.",
    "//label[contains(@class,'ModalAddresses__radio') and .//span[contains(text(),'Luis Pardo')]]  →  JS click()",
    "La dirección 'Avenida Luis Pardo' queda seleccionada y el modal se cierra automáticamente."
)

# ── BLOQUE C: Productos ───────────────────────────────────────────────────────
subheading("C. Selección de Productos")

paso_table(
    9, "Navegar a categoría Arroz",
    "Se navega directamente a la categoría de arroz para seleccionar productos.",
    "driver.get('https://www.plazavea.com.pe/abarrotes/arroz')",
    "La página de categoría carga con la cuadrícula de productos."
)

paso_table(
    10, "Cerrar modal Cyber WOW (si aparece)",
    "Puede aparecer un modal de campaña al entrar a la categoría.",
    "span.BannerModalPrecyber__close  →  JS click()  +  espera invisibilidad .BannerModalPrecyber",
    "El modal se cierra y la cuadrícula de productos queda accesible."
)

paso_table(
    11, "Agregar primer producto al carrito",
    "Se hace clic en el botón 'AGREGAR' del primer producto de la lista.",
    "div.Showcase__buttonWrapperGrid__add[0]  →  scrollIntoView + JS click()",
    "El producto se agrega al carrito; el contador del minicart aparece con '1'."
)

paso_table(
    12, "Agregar segundo producto al carrito",
    "Se hace clic en el botón 'AGREGAR' del segundo producto de la lista.",
    "div.Showcase__buttonWrapperGrid__add[1]  →  scrollIntoView + JS click()",
    "El contador del minicart muestra '2' o más."
)

# ── BLOQUE D: Minicart ────────────────────────────────────────────────────────
subheading("D. Apertura del Minicart y Continuación")

paso_table(
    13, "Abrir el minicart",
    "Se hace clic en el ícono del carrito en el header.",
    "button[data-gtm='carrito']  →  JS click()",
    "Se despliega el panel lateral del minicart con los 2 productos agregados."
)

paso_table(
    14, "Clic en CONTINUAR dentro del minicart",
    "Se confirma la selección de productos para proceder al checkout.",
    "button.button.istertiary (texto: CONTINUAR)  →  JS click()",
    "Se activa la transición hacia el checkout VTEX."
)

paso_table(
    15, "Modal bolsas — Continuar sin bolsas",
    "Puede aparecer el modal '¿Quieres agregar bolsas?'.",
    "button.component-button--outlined (texto: Continuar sin bolsas)  →  JS click()",
    "El modal se cierra y la navegación continúa hacia el checkout."
)

# ── BLOQUE E: Checkout Carrito ────────────────────────────────────────────────
subheading("E. Checkout — Vista del Carrito (#/cart)")

paso_table(
    16, "Verificar vista del carrito y clicar CONTINUAR",
    "La URL cambia a checkout/#/cart. Se muestran los productos con precios y subtotal.",
    "URL contiene 'checkout/#/cart'  |  a#cart-to-orderform  →  JS click()",
    "La navegación avanza a la vista de envío (#/shipping)."
)

# ── BLOQUE F: Envío ───────────────────────────────────────────────────────────
subheading("F. Checkout — Datos de Envío (#/shipping)")

paso_table(
    17, "Verificar vista de envío y clicar 'Elegir Fecha'",
    "Se muestra la dirección confirmada. Se debe elegir una fecha de entrega programada.",
    "URL contiene '#/shipping'  |  button[id*='scheduled-delivery-choose-Despacho']  →  JS click()",
    "Se abre el datepicker de fechas disponibles."
)

paso_table(
    18, "Seleccionar día 18 en el datepicker",
    "Se selecciona el día 18 del mes en curso como fecha de entrega.",
    "div.react-datepicker__day--018:not(.react-datepicker__day--outside-month)  →  JS click()",
    "La fecha queda seleccionada; se muestra la franja horaria disponible."
)

paso_table(
    19, "Clic en 'Ir a método de pago'",
    "Se confirman los datos de envío y se avanza al paso de pago.",
    "button#btn-go-to-payment  →  JS click()",
    "La URL cambia a checkout/#/payment."
)

# ── BLOQUE G: Pago ────────────────────────────────────────────────────────────
subheading("G. Checkout — Método de Pago (#/payment)")

paso_table(
    20, "Vista de pago — clicar 'Ir a Pagar / Comprar ahora'",
    "Se muestra el resumen final de la compra con el total a pagar. "
    "Se hace clic en el botón de confirmación de compra.",
    "button#payment-data-submit  →  document.querySelector('#payment-data-submit').click()  (JS directo, Knockout fadeVisible)",
    "La orden es enviada al sistema. Se espera 5 segundos antes de finalizar el test."
)

doc.add_page_break()

# ─────────────────────────────────────────────────────────────────────────────
# 3. RESULTADOS DE EJECUCIÓN
# ─────────────────────────────────────────────────────────────────────────────
heading("3. RESULTADOS DE EJECUCIÓN")

tbl_r = doc.add_table(rows=4, cols=4)
tbl_r.style = 'Table Grid'
headers = ["Test", "Descripción", "Duración aprox.", "Resultado"]
for i, h in enumerate(headers):
    cell = tbl_r.rows[0].cells[i]
    cell.text = h
    cell.paragraphs[0].runs[0].bold = True

rows_data = [
    ("testLoginExitoso",      "Login + selección dirección + logout",                "~25 s", "✅ PASS"),
    ("testAgregarProducto",   "Login → productos → minicart → bolsas → checkout",    "~47 s", "✅ PASS"),
    ("testCompletarPedido",   "Flujo completo hasta clic en Comprar ahora",          "~45 s", "✅ PASS"),
]
for i, (t, d, dur, res) in enumerate(rows_data, start=1):
    tbl_r.rows[i].cells[0].text = t
    tbl_r.rows[i].cells[1].text = d
    tbl_r.rows[i].cells[2].text = dur
    tbl_r.rows[i].cells[3].text = res

doc.add_paragraph()
body(
    "Nota: El código de salida del proceso Maven puede ser 1 cuando existe un test "
    "de prueba negativa (testLoginConCredentialsInvalid) fuera del alcance de este informe. "
    "Los tres tests documentados pasan con 0 failures y 0 errors."
)

doc.add_page_break()

# ─────────────────────────────────────────────────────────────────────────────
# 4. OBSERVACIONES TÉCNICAS
# ─────────────────────────────────────────────────────────────────────────────
heading("4. OBSERVACIONES TÉCNICAS")

items = [
    ("Selector div vs button",
     "El botón 'AGREGAR' en VTEX es un <div class='Showcase__buttonWrapperGrid__add'>, "
     "no un <button>. Se usa JS click para garantizar la interacción."),
    ("Knockout fadeVisible",
     "El botón #payment-data-submit usa el binding 'fadeVisible' de Knockout.js, "
     "lo que mantiene display:none hasta que el framework lo inicializa. "
     "Se resuelve con document.querySelector().click() vía JavascriptExecutor."),
    ("Pre-captura de referencias",
     "Ambos botones AGREGAR se capturan con findElements() antes de hacer clic en ninguno, "
     "evitando StaleElementReferenceException al reutilizarse el mismo nodo DOM."),
    ("Modal de bolsas",
     "El modal '¿Quieres agregar bolsas?' aparece al salir del minicart. "
     "Se maneja con try/catch para no bloquear el flujo si no aparece."),
    ("Datepicker React",
     "El selector day--018 identifica el día 18. "
     "Se excluye .react-datepicker__day--outside-month para evitar seleccionar "
     "el día 18 del mes anterior o siguiente."),
]

for title, detail in items:
    p = doc.add_paragraph(style='List Bullet')
    r1 = p.add_run(f"{title}: ")
    r1.bold = True
    r1.font.size = Pt(10)
    r2 = p.add_run(detail)
    r2.font.size = Pt(10)

doc.add_paragraph()

# ─────────────────────────────────────────────────────────────────────────────
# Guardar
# ─────────────────────────────────────────────────────────────────────────────
output_path = r"F:\java-springboot\qa-testing-plaza\Informe_Pruebas_PlazaVea.docx"
doc.save(output_path)
print(f"Informe generado: {output_path}")
