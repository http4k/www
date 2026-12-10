package content.ecosystem.pro.reference.postbox

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import dev.forkhandles.time.DeterministicScheduler
import org.http4k.client.OkHttp
import org.http4k.core.HttpHandler
import org.http4k.core.Method.GET
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Status.Companion.ACCEPTED
import org.http4k.core.Status.Companion.INTERNAL_SERVER_ERROR
import org.http4k.core.Status.Companion.OK
import org.http4k.core.Uri
import org.http4k.core.then
import org.http4k.filter.ClientFilters.SetBaseUriFrom
import org.http4k.filter.RequestFilters
import org.http4k.postbox.PendingResponseGenerator
import org.http4k.postbox.PostboxHandlers
import org.http4k.postbox.RequestId
import org.http4k.postbox.RequestIdResolver
import org.http4k.postbox.RequestIdResolvers.fromHeader
import org.http4k.postbox.RequestIdResolvers.fromPath
import org.http4k.postbox.TransactionalPostbox
import org.http4k.postbox.processing.ScheduledPostboxProcessing
import org.http4k.postbox.storage.jdbc.JdbcPostboxSchema
import org.http4k.postbox.storage.jdbc.PostboxTransactor
import org.http4k.routing.bind
import org.http4k.routing.routes
import java.time.Duration
import java.time.Instant

// region adapter
class SmsNotificationClient(val client: HttpHandler) {
    fun sendSms(messageId: String, destination: String, message: String) {
        client(Request(POST, "/sms")
            .header("x-message-id", messageId)
            .header("destination", destination)
            .body(message))
    }
}
// endregion adapter

fun before() {
    // region before
    val client = SetBaseUriFrom(Uri.of("https://sms-service.external")).then(OkHttp())
    val smsClient = SmsNotificationClient(client)
    // endregion before
}

fun after(transactor: TransactionalPostbox) {
    // region after
    val outbox = PostboxHandlers(transactor)
    val smsClient = SmsNotificationClient(outbox.intercepting(fromHeader("x-message-id")))
    // endregion after
}

fun jdbc() {
    // region jdbc
    val datasource = HikariDataSource(HikariConfig().apply {
        driverClassName = "org.postgresql.Driver"
        username = "postgres"
        password = "mysecretpassword"
        jdbcUrl = "jdbc:postgresql://localhost:5432/postgres"
    })

    JdbcPostboxSchema.create(datasource)

    val transactor = PostboxTransactor(datasource)
    // endregion jdbc
}

// region resolver
val myResolver: RequestIdResolver = { request: Request ->
    RequestId.of(request.header("X-Request-Id") ?: error("No request ID found"))
}
// endregion resolver

fun intercept(transactor: TransactionalPostbox) {
    // region intercept
    val postbox = PostboxHandlers(transactor)
    routes("/sms" bind POST to postbox.intercepting(myResolver))
    // endregion intercept
}

fun filtering(transactor: TransactionalPostbox) {
    // region filtering
    val outbox = PostboxHandlers(transactor)
    val outboxClient = RequestFilters.ExcludeHeaders("Authorization")
        .then(outbox.intercepting(fromHeader("x-message-id")))

    val smsClient = SmsNotificationClient(outboxClient)
    // endregion filtering
}

private fun sendTheSms(request: Request) = request.bodyString().isNotEmpty()

fun background(transactor: TransactionalPostbox) {
    // region background
    val myRequestHandler: HttpHandler = { request -> // this is the request stored in the postbox
        val success = sendTheSms(request) // result of processing the request
        if (success) Response(OK) else Response(INTERNAL_SERVER_ERROR) // indicates if the request was processed successfully
    }

    ScheduledPostboxProcessing(transactor, myRequestHandler).start()
    // endregion background
}

fun testing(transactor: TransactionalPostbox, myRequestHandler: HttpHandler) {
    // region testing
    val scheduler = DeterministicScheduler(Instant.EPOCH)

    ScheduledPostboxProcessing(
        transactor,
        myRequestHandler,
        externalScheduler = scheduler,
        timeSource = scheduler::currentTime
    ).start()

    scheduler.runUntilIdle() // first poll
    scheduler.tick(Duration.ofSeconds(5)) // next poll
    // endregion testing
}

fun pendingResponse(transactor: TransactionalPostbox) {
    // region pending-response
    val myCustomResult: PendingResponseGenerator = {
        Response(ACCEPTED).body("Your request is being processed. Please check back later")
    }

    val postbox = PostboxHandlers(transactor, myCustomResult)
    // endregion pending-response
}

fun status(transactor: TransactionalPostbox) {
    // region status
    val handlers = PostboxHandlers(transactor)

    routes("/status/{requestId}" bind GET to handlers.status(fromPath("requestId")))
    // endregion status
}
