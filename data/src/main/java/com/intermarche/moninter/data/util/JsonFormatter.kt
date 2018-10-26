package com.intermarche.moninter.data.util

import com.google.gson.*
import org.threeten.bp.*
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.temporal.Temporal
import java.lang.reflect.Type

/**
 * This is a generic serializer for Gson, that will help parse and format `java.time` objects.
 * It uses a outFormatter and a reference to the static
 * `java.time.*.parse()` that constructs the time object instance. (for now, it works upon
 * the `JSR.3-10` backbports of the `java.time` library)
 */
private class TemporalSerializer<T : Temporal>(private val outFormatter: DateTimeFormatter, private val parse: (String) -> T) :
        JsonSerializer<T>, JsonDeserializer<T> {
    override fun serialize(src: T?, typeOfSrc: Type?, context: JsonSerializationContext): JsonElement =
            src?.let { JsonPrimitive(outFormatter.format(it)) } ?: JsonNull.INSTANCE

    override fun deserialize(json: JsonElement, typeOfT: Type?, context: JsonDeserializationContext): T =
            parse(json.asString!!)
}

/**
 * Provides a java.time capable Gson. This JSON parser can read and write ISO-8601 dateTimes, using standard formats
 * for Local Dates, Times and DateTimes, and using offset-only transport for ZonedDateTimes (because using zones is
 * not always supported on server-side)
 */
fun buildGson(): Gson {
    val offset8601 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
    val dateTime8601 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    val time8601 = DateTimeFormatter.ofPattern("HH:mm:ss")
    return GsonBuilder()
            .registerTypeAdapter(ZonedDateTime::class.java, TemporalSerializer<ZonedDateTime>(offset8601, ZonedDateTime::parse))
            .registerTypeAdapter(OffsetDateTime::class.java, TemporalSerializer<OffsetDateTime>(offset8601, OffsetDateTime::parse))
            .registerTypeAdapter(LocalDateTime::class.java, TemporalSerializer<LocalDateTime>(dateTime8601, LocalDateTime::parse))
            .registerTypeAdapter(LocalDate::class.java, TemporalSerializer<LocalDate>(DateTimeFormatter.ISO_LOCAL_DATE, LocalDate::parse))
            .registerTypeAdapter(LocalTime::class.java, TemporalSerializer<LocalTime>(time8601, LocalTime::parse))
            .create()
}
