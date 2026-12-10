package content.ecosystem.connect.reference.amazon.dynamodb

import org.http4k.connect.amazon.dynamodb.mapper.DynamoDbTableMapper
import org.http4k.connect.amazon.dynamodb.mapper.query
import org.http4k.connect.amazon.dynamodb.mapper.scan
import org.http4k.connect.amazon.dynamodb.model.Attribute
import org.http4k.connect.amazon.dynamodb.model.Item
import org.http4k.connect.amazon.dynamodb.model.asRequired
import java.util.UUID

private data class Customer(val name: String, val id: UUID = UUID.randomUUID())

private data class Order(val customer: String, val number: Int, val foo: String, val bar: Int, val baz: Int, val quz: Int)

private val john = Customer("John")

fun nullAttribute() {
    // region null-attribute
    val attrS = Attribute.string().optional("optS")
    val item = Item(attrS of null)

    // item now contains "optS": { "NULL": true }
    // endregion null-attribute
}

fun absentAttribute() {
    // region absent-attribute
    val attrS = Attribute.string().optional("optS", ignoreNull = true)
    // endregion absent-attribute
    // region as-required
    // attrS is of type Attribute<String?>

    attrS.asRequired() // will be of type Attribute<String>
    // endregion as-required
}

private fun scanAndQuery(table: DynamoDbTableMapper<Customer, UUID, Unit>) {
    // region scan-and-query
    val idAttr = Attribute.uuid().required("id")
    val nameAttr = Attribute.string().required("name")

    // scan with filter
    val people = table.primaryIndex().scan {
        filterExpression {
            (nameAttr beginsWith "J") and not(nameAttr eq "Jimmy")
        }
    }

    // query with key condition (doesn't actually make much sense is this example)
    val anotherJohn = table.primaryIndex().query {
        keyCondition {
            hashKey eq john.id
        }
    }
    // endregion scan-and-query
}

private fun combined(table: DynamoDbTableMapper<Order, String, Int>, hashValue: String, sortValue: Int) {
    val fooAttr = Attribute.string().required("foo")
    val barAttr = Attribute.int().required("bar")
    val bazAttr = Attribute.int().required("baz")
    val quzAttr = Attribute.int().required("quz")

    // region combined
    table.primaryIndex().query {
        keyCondition {
            (hashKey eq hashValue) and (sortKey gt sortValue)
        }
        filterExpression {
            (fooAttr ne "foo") or (barAttr isIn listOf(5, 6, 7)) and (bazAttr lt quzAttr)
        }
    }
    // endregion combined
}

private fun optionalConditions(table: DynamoDbTableMapper<Customer, UUID, Unit>, name: String?, size: Int?) {
    val nameAttr = Attribute.string().required("name")
    val sizeAttr = Attribute.int().required("size")

    table.primaryIndex().scan {
        // region optional-conditions
        filterExpression {
            val nameFilter = name?.let { nameAttr eq it }
            val sizeFilter = size?.let { sizeAttr eq it }

            // results in either a filter for name, a filter for size, a filter for both, or in no filter at all
            nameFilter and sizeFilter
        }
        // endregion optional-conditions
    }
}
