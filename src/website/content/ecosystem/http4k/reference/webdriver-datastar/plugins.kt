package content.ecosystem.http4k.reference.webdriverdatastar

import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.OK
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.webdriver.datastar.AttributePlugin
import org.http4k.webdriver.datastar.DatastarAttribute
import org.http4k.webdriver.datastar.DatastarPage
import org.http4k.webdriver.datastar.DatastarWebDriver
import org.http4k.webdriver.datastar.ScriptNavigation
import org.jsoup.nodes.Element
import org.openqa.selenium.By

// models a data-upper attribute: the element's text is its expression in upper case
object Upper : AttributePlugin {
    override val name = "upper"

    override fun render(element: Element, attribute: DatastarAttribute, page: DatastarPage) {
        element.text(page.evaluate(attribute).toString().uppercase())
    }
}

fun main() {
    val home = """
        <html><body data-signals="{name: 'ann'}">
            <p id="out" data-upper="${'$'}name"></p>
            <button id="btn" data-on:click="${'$'}name = 'bob'">go</button>
        </body></html>
    """.trimIndent()

    val app = routes("/" bind GET to { Response(OK).body(home) })

    val driver = DatastarWebDriver(app, plugins = listOf(Upper, ScriptNavigation))

    driver.get("/")

    driver.findElement(By.id("btn")).click()

    println(driver.findElement(By.id("out")).text)

// prints:
//
// BOB
}
