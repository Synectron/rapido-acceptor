package dev.local.inspector

/** Hides names, addresses and long numbers. Keeps the words the parser will need. */
object Redactor {
    private val keep = setOf(
        "accept", "reject", "decline", "skip", "go", "to", "pickup", "pick", "up", "drop",
        "km", "kms", "m", "min", "mins", "away", "rs", "inr", "fare", "tip", "extra",
        "cash", "online", "bike", "auto", "cab", "parcel", "ride", "order", "new",
        "online", "offline", "on", "off", "duty"
    )
    private val longNumber = Regex("""\+?\d(?:[ \-]?\d){4,}""")
    private val word = Regex("""[\p{L}\p{M}]+""")

    fun redact(text: String): String {
        val noNumbers = longNumber.replace(text, "#####")
        return word.replace(noNumbers) { if (it.value.lowercase() in keep) it.value else "x" }
    }
}
