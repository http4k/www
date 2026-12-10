package content.howto.secure_a_fanbelt_app

import dev.forkhandles.values.StringValue
import dev.forkhandles.values.StringValueFactory
import dev.forkhandles.values.UUIDValue
import dev.forkhandles.values.UUIDValueFactory
import dev.forkhandles.values.ValueFactory
import dev.forkhandles.values.length
import dev.forkhandles.values.random
import dev.forkhandles.values.regex
import org.http4k.fanbelt.feature.Allowed
import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.feature.Denied
import org.http4k.fanbelt.feature.Feature
import org.http4k.fanbelt.feature.Hidden
import org.http4k.fanbelt.feature.check
import org.http4k.fanbelt.feature.flatMap
import org.http4k.fanbelt.feature.orElse
import org.http4k.fanbelt.input.FieldName
import org.http4k.fanbelt.store.Identified
import org.http4k.fanbelt.store.TableName
import org.http4k.fanbelt.store.Tables
import org.http4k.fanbelt.store.eq
import org.http4k.fanbelt.store.invoke
import java.util.Random
import java.util.UUID

class ViewerId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<ViewerId>(::ViewerId)
}

class ListName private constructor(value: String) : StringValue(value) {
    companion object : StringValueFactory<ListName>(::ListName, "[a-z0-9-]{1,40}".regex)
}

class ListTitle private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<ListTitle, String>(::ListTitle, (1..80).length, String::trim)
}

class TodoId private constructor(value: UUID) : UUIDValue(value) {
    companion object : UUIDValueFactory<TodoId>(::TodoId)
}

class TodoText private constructor(value: String) : StringValue(value) {
    companion object : ValueFactory<TodoText, String>(::TodoText, (1..200).length, String::trim)
}

data class TodoList(override val id: ListName, val title: ListTitle, val owner: ViewerId, val private: Boolean) : Identified<ListName> {
    fun visibleTo(viewer: ViewerId) = !private || viewer == owner
}

data class Todo(override val id: TodoId, val list: ListName, val text: TodoText) : Identified<TodoId>

data class Added(val list: ListName, val text: String)

data class Rename(val list: ListName, val title: String)

class Lists(tables: Tables, private val random: Random) {
    private val lists = tables<ListName, TodoList>(TableName.of("lists"))
    private val todos = tables<TodoId, Todo>(TableName.of("todos"))

    fun list(name: ListName) = lists.get(name)

    fun rename(name: ListName, title: ListTitle) = lists.update(name) { it.copy(title = title) }

    fun todos(list: ListName) = todos.page(Todo::list eq list).items

    fun add(list: ListName, text: TodoText) = todos.insert(Todo(TodoId.random(random), list, text))
}

class ListsFeature(random: Random) : Feature<Lists, ViewerId>({ tables -> Lists(tables, random) }) {
    val list by state(ListName) { lists, name -> lists.list(name) }
    val todos by state(ListName) { lists, name -> lists.todos(name) }

    // region rules
    val visibleList by rule { ctx, viewer, name: ListName ->
        val list = ctx.read(list, name)
        if (list?.visibleTo(viewer) == true) Allowed(list) else Hidden
    }

    val yourList by rule { ctx, viewer, name: ListName ->
        ctx.read(visibleList, viewer, name).flatMap { list -> if (list.owner == viewer) Allowed(list) else Denied }
    }
    // endregion rules

    // region listTodos
    val listTodos by rule { ctx, viewer, name: ListName ->
        ctx.read(visibleList, viewer, name).flatMap { Allowed(ctx.read(todos, name)) }
    }
    // endregion listTodos

    // region add
    val add by operation(visibleList, Added::list) { lists, _, added, _ ->
        val text = FieldName.of("todo").check(TodoText, added.text, "A todo is 1 to 200 characters").orElse { return@operation it }
        lists.add(added.list, text)
        Changes.of(todos.topic(added.list))
    }
    // endregion add

    val rename by operation(yourList, Rename::list) { lists, _, rename, _ ->
        val title = FieldName.of("title").check(ListTitle, rename.title, "A title is 1 to 80 characters").orElse { return@operation it }
        lists.rename(rename.list, title)
        Changes.of(list.topic(rename.list))
    }
}
