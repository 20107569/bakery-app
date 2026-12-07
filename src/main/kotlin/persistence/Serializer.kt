package persistence

/**
 * Defines how data is saved to and loaded from storage.
 * Classes such as [XMLSerializer] implement this interface
 * so the services can store their data without knowing the file format.
 */
interface Serializer {
    /**
     * Writes the given object to storage.
     *
     * @param obj The object to be saved.
     */
    fun write(obj: Any?)

    /**
     * Reads an object from storage.
     *
     * @param T The type of object being read.
     * @param classType The class of the object to read, such as `Array<BakedGood>::class.java`.
     * @return the object that was read from storage.
     */
    fun <T> read(classType: Class<T>): T
}
