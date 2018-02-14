package com.intermarche.moninter.utils

import com.google.gson.*
import org.threeten.bp.*
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.temporal.Temporal
import java.lang.reflect.Type

/**
 * This is a generic serializer for Gson, that will help parse and format `java.time` objects.
 * It uses a formatter and a reference to the static
 * `java.time.*.parse()` that constructs the time object instance. (for now, it works upon
 * the `JSR.3-10` backbports of the `java.time` library)
 */
private class TemporalSerializer<T : Temporal>(private val formatter: DateTimeFormatter, private val parse: (String, DateTimeFormatter) -> T) :
        JsonSerializer<T>, JsonDeserializer<T> {
    override fun serialize(src: T?, typeOfSrc: Type?, context: JsonSerializationContext): JsonElement =
            src?.let { JsonPrimitive(formatter.format(it)) } ?: JsonNull.INSTANCE

    override fun deserialize(json: JsonElement, typeOfT: Type?, context: JsonDeserializationContext): T =
            json.asString!!.let { parse(it, formatter) }
}

/**
 * Provides a java.time capable Gson. This JSON parser can read and write ISO-8601 dateTimes, using standard formats
 * for Local Dates, Times and DateTimes, and using offset-only transport for ZonedDateTimes (because using zones is
 * not always supported on server-side)
 */
fun buildGson(): Gson = GsonBuilder()
        .registerTypeAdapter(ZonedDateTime::class.java, TemporalSerializer<ZonedDateTime>(DateTimeFormatter.ISO_OFFSET_DATE_TIME, ZonedDateTime::parse))
        .registerTypeAdapter(OffsetDateTime::class.java, TemporalSerializer<OffsetDateTime>(DateTimeFormatter.ISO_OFFSET_DATE_TIME, OffsetDateTime::parse))
        .registerTypeAdapter(LocalDateTime::class.java, TemporalSerializer<LocalDateTime>(DateTimeFormatter.ISO_LOCAL_DATE_TIME, LocalDateTime::parse))
        .registerTypeAdapter(LocalDate::class.java, TemporalSerializer<LocalDate>(DateTimeFormatter.ISO_LOCAL_DATE, LocalDate::parse))
        .registerTypeAdapter(LocalTime::class.java, TemporalSerializer<LocalTime>(DateTimeFormatter.ISO_LOCAL_TIME, LocalTime::parse))
        .create()
