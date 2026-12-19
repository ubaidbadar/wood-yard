package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry

/** Entries that count towards balances, in the order the business recorded them. */
internal fun List<Entry>.activeInOrder(): List<Entry> =
    filter { !it.isVoided }.sortedWith(compareBy<Entry>({ it.epochDay }, { it.createdAt }, { it.id }))
