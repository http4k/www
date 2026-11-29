package content._sites.connect

import dev.forkhandles.result4k.Failure
import dev.forkhandles.result4k.Success
import org.http4k.connect.amazon.s3.S3
import org.http4k.connect.amazon.s3.S3Action
import org.http4k.connect.amazon.s3.model.BucketName
import org.http4k.connect.asRemoteFailure
import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.core.Response
import org.http4k.core.Uri

data class InvertBucket(val bucketName: BucketName) : S3Action<BucketName> {
    override fun toRequest() = Request(POST, Uri.of("/$bucketName/invert"))

    override fun toResult(response: Response) =
        if (response.status.successful)
            Success(BucketName.of(response.bodyString()))
        else Failure(asRemoteFailure(response))
}

fun S3.invertBucket(bucketName: BucketName) = invoke(InvertBucket(bucketName))
