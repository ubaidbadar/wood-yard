package pk.woodyard.core.form

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pk.woodyard.data.SlipDraft

/** Photos attached to the entry being filled in. They are stored together with the entry when it is saved. */
class SlipDrafts {
    private val mutableItems = MutableStateFlow<List<SlipDraft>>(emptyList())
    val items: StateFlow<List<SlipDraft>> = mutableItems.asStateFlow()

    fun add(slip: SlipDraft) {
        mutableItems.update { current ->
            if (current.size >= MAX_SLIPS) current else current + slip
        }
    }

    fun remove(id: String) {
        mutableItems.update { current -> current.filterNot { it.id == id } }
    }

    companion object {
        /** Keeps one entry well under Firestore's batch size and the owner's data usage in check. */
        const val MAX_SLIPS = 4
    }
}
