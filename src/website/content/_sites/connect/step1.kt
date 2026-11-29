package content._sites.connect

import dev.forkhandles.result4k.Result
import dev.forkhandles.result4k.map
import org.http4k.client.JavaHttpClient
import org.http4k.connect.RemoteFailure
import org.http4k.connect.orThrow
import org.http4k.connect.amazon.s3.Http
import org.http4k.connect.amazon.s3.S3
import org.http4k.connect.amazon.s3.action.BucketList
import org.http4k.connect.amazon.s3.listBuckets
import org.http4k.connect.amazon.s3.model.BucketName

val s3 = S3.Http(http = JavaHttpClient())

val buckets: Result<BucketList, RemoteFailure> = s3.listBuckets()

val bucketNames: List<BucketName> = buckets.map { it.items }.orThrow()
