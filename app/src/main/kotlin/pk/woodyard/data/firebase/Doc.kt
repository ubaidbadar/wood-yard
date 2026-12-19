package pk.woodyard.data.firebase

/** Typed, forgiving reader over a Firestore document map. Missing fields read as empty or zero. */
internal class Doc(private val map: Map<String, Any?>) {
    fun string(key: String): String = (map[key] as? String).orEmpty()

    fun stringOrNull(key: String): String? = map[key] as? String

    fun long(key: String): Long = (map[key] as? Number)?.toLong() ?: 0L

    fun longOrNull(key: String): Long? = (map[key] as? Number)?.toLong()

    fun bool(key: String): Boolean = map[key] as? Boolean ?: false

    fun strings(key: String): List<String> =
        (map[key] as? List<*>)?.mapNotNull { it as? String }.orEmpty()

    fun docs(key: String): List<Doc> =
        (map[key] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let { raw ->
                Doc(raw.entries.associate { it.key.toString() to it.value })
            }
        }.orEmpty()

    fun doc(key: String): Doc? =
        (map[key] as? Map<*, *>)?.let { raw -> Doc(raw.entries.associate { it.key.toString() to it.value }) }

    inline fun <reified E : Enum<E>> enumOrNull(key: String): E? {
        val name = stringOrNull(key) ?: return null
        return enumValues<E>().firstOrNull { it.name == name }
    }
}
