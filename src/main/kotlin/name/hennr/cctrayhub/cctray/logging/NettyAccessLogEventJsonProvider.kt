package name.hennr.cctrayhub.cctray.logging

import ch.qos.logback.classic.spi.ILoggingEvent
import net.logstash.logback.composite.AbstractJsonProvider
import tools.jackson.core.JsonGenerator

class NettyAccessLogEventJsonProvider : AbstractJsonProvider<ILoggingEvent>() {

    private companion object {
        private const val NETTY_ACCESS_LOGGER_NAME = "reactor.netty.http.server.AccessLog"
    }

    override fun writeTo(generator: JsonGenerator, event: ILoggingEvent) {
        if (event.loggerName == NETTY_ACCESS_LOGGER_NAME) {
            val (remoteHost, method, contentLength, statusCode, uri) = event.argumentArray.slice(IntRange(0, 5))
            val (requestDuration, timestamp, host, referer, useragent) = event.argumentArray.slice(IntRange(5, 10))
            val xForwardedFor = event.argumentArray[10]

            generator.writePOJOProperty("@timestamp", timestamp)
            generator.writePOJOProperty("ip", remoteHost)
            generator.writePOJOProperty("method", method)
            generator.writeStringProperty("size", contentLength.toString())
            generator.writeStringProperty("code", statusCode.toString())
            generator.writePOJOProperty("@fields.requested_uri", uri)
            generator.writePOJOProperty("@fields.elapsed_time", requestDuration)
            generator.writePOJOProperty("requested_host", host)
            generator.writePOJOProperty("referer", referer)
            generator.writePOJOProperty("useragent", useragent)
            generator.writePOJOProperty("x-forwarded-for", xForwardedFor)
        }
    }

}
