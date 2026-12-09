/**

HashHash
Copyright (C) 2024 Russell Banks

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.

 */

package preferences

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.klogging.NoCoLogging
import java.util.prefs.Preferences
import kotlin.enums.enumEntries

/**
 * An enum setting saved by name under [key] in [node]. Its [value] is Compose state, so the UI updates when it
 * changes.
 *
 * Settings used to be saved by ordinal. [legacyOrder] lists the entries in the order they had then, so an old ordinal
 * is read once and rewritten as a name. It's a fixed list rather than the enum's current order, so reordering or
 * adding entries can't change what an old setting means.
 */
class EnumPreference<E : Enum<E>>(
    private val node: Preferences,
    private val key: String,
    private val default: E,
    private val entries: List<E>,
    private val legacyOrder: List<E>
) : NoCoLogging {
    private var state by mutableStateOf(load())

    var value: E
        get() = state
        set(value) {
            node.put(key, value.name)
            state = value
            logger.info { "Saved ${value.name} to preferences under \"$key\"" }
        }

    private fun load(): E {
        val saved = node.get(key, null)
        val byName = entries.firstOrNull { it.name == saved }
        val migrated = if (byName == null) saved?.toIntOrNull()?.let(legacyOrder::getOrNull) else null
        if (migrated != null) {
            node.put(key, migrated.name)
            logger.info { "Migrated \"$key\" from ordinal $saved to ${migrated.name}" }
        }
        return byName ?: migrated ?: default
    }
}

inline fun <reified E : Enum<E>> enumPreference(
    node: Preferences,
    key: String,
    default: E,
    legacyOrder: List<E>
) = EnumPreference(node, key, default, enumEntries<E>(), legacyOrder)
