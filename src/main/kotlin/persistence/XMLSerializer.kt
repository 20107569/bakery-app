package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * A [Serializer] that saves and loads data as XML using Jackson.
 *
 * @property file The file the XML data is written to and read from.
 * @constructor Creates an XMLSerializer that uses the given [file].
 */
class XMLSerializer(
    private val file: File,
) : Serializer {
    private val mapper =
        XmlMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    override fun write(obj: Any?) {
        mapper.writeValue(file, obj)
    }

    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)
}
