package pk.woodyard.core.query

import pk.woodyard.core.text.UiText

/**
 * State of a read. Success may hold empty data; emptiness is the screen's business, not an error.
 * Kotlin analogy: the `{ data, isLoading, error }` result of `useQuery`, but as one type that cannot
 * be loading and failed at once.
 */
sealed interface QueryState<out T> {
    data object Loading : QueryState<Nothing>
    data class Success<T>(val data: T) : QueryState<T>
    data class Failure(val error: UiText) : QueryState<Nothing>
}

inline fun <T, R> QueryState<T>.map(transform: (T) -> R): QueryState<R> = when (this) {
    is QueryState.Loading -> QueryState.Loading
    is QueryState.Failure -> this
    is QueryState.Success -> QueryState.Success(transform(data))
}

val <T> QueryState<T>.dataOrNull: T? get() = (this as? QueryState.Success<T>)?.data
