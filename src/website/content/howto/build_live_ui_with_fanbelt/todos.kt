package content.howto.build_live_ui_with_fanbelt

import dev.forkhandles.values.IntValue
import dev.forkhandles.values.IntValueFactory
import dev.forkhandles.values.StringValue
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.ValueFactory
import dev.forkhandles.values.and
import dev.forkhandles.values.between
import dev.forkhandles.values.length
import dev.forkhandles.values.notBlank
import dev.forkhandles.values.random
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.state.topic
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.Order.Newest
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.invoke
import java.util.Random
import java.util.UUID

class ViewerId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ViewerId>(::ViewerId)
}

class TodoId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<TodoId>(::TodoId)
}

// region todoTitle
class TodoTitle private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<TodoTitle, String>(::TodoTitle, (1..200).length and notBlank(), String::trim)
}

fun todoTitle(raw: String, field: FieldName = FieldName.of("title")) = field.check(TodoTitle, raw, "Title can't be blank or longer than 200 characters")
// endregion todoTitle

class Shown private constructor(value: Int) : IntValue(value) {
    companion object : IntValueFactory<Shown>(::Shown, (1..1000).between)
}

data class Todo(override val id: TodoId, val title: TodoTitle) : Identified<TodoId>

data class Window(val todos: List<Todo>, val more: Boolean)

class Todos(tables: Tables, private val random: Random) {
    private val todos = tables<TodoId, Todo>(TableName.of("todos"))

    fun count() = todos.count()

    fun newest(shown: Shown) = todos.page(order = Newest, limit = shown.value + 1).items
        .let { Window(it.take(shown.value), it.size > shown.value) }

    fun add(title: TodoTitle) = TodoId.random(random).also { todos.insert(Todo(it, title)) }
}

class TodoFeature(random: Random) : Feature<Todos, ViewerId>({ tables -> Todos(tables, random) }) {
    // region newest
    val count by state { it.count() }

    val newest by derived { ctx, shown: Shown ->
        ctx.watch(count.topic())
        ctx.domain.newest(shown)
    }
    // endregion newest

    // region add
    val add by operation { todos, _, raw: String ->
        val title = todoTitle(raw).orElse { return@operation it }
        Changes.of(setOf(count.topic()), todos.add(title))
    }
    // endregion add

    // region checkTitle
    val checkTitle by operation { _, _, raw: String ->
        todoTitle(raw).orElse { return@operation it }
        Changes.none()
    }
    // endregion checkTitle

    // region editing
    val editing by presence(ViewerId, carrying = TodoId)

    val arrive by visit { scope, viewer -> scope.join(editing, viewer) }
    // endregion editing
}
