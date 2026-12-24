package com.frameender.protobooru.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.frameender.protobooru.data.Format
import com.frameender.protobooru.data.Graph
import com.frameender.protobooru.ui.theme.Ink

/**
 * Asks how much of a search or pool to keep for offline viewing, then starts the save.
 * [total] is how many posts the search has (null if unknown).
 */
@Composable
fun SaveOfflineDialog(
    label: String,
    query: String,
    total: Int?,
    poolId: Int = 0,
    onDismiss: () -> Unit,
) {
    // Fixed sizes smaller than the search, then "All". All (0 here) keeps every post, also
    // the ones that join the search later, so refreshing picks up new favorites or uploads.
    val options = com.frameender.protobooru.data.OfflineCollection.FIXED_SIZES.filter { total == null || it < total } + ALL
    var max by remember { mutableStateOf(options.firstOrNull { it >= 150 } ?: ALL) }
    var videos by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.DownloadForOffline, null, tint = Ink.Amber) },
        title = { Text("Save for offline") },
        text = {
            Column {
                Text(
                    "Keeps “$label” on this phone so it still opens when the server can't be reached.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text("How many posts", style = MaterialTheme.typography.labelMedium, color = Ink.TextDim, modifier = Modifier.padding(top = 12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { n ->
                        FilterChip(
                            max == n, { max = n },
                            { Text(if (n == ALL) (if (total != null) "All ${Format.count(total)}" else "All") else Format.count(n)) },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(videos, { videos = it })
                    Text("Include videos", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    if (max == ALL) "Refreshing keeps it complete: posts added to this search later are saved too."
                    else "Refreshing keeps the newest ${Format.count(max)} posts of this search.",
                    style = MaterialTheme.typography.bodySmall, color = Ink.TextDim, modifier = Modifier.padding(bottom = 4.dp),
                )
                Text(
                    "Pictures and GIFs are always saved. While offline, only saved posts are shown, " +
                        if (videos) "videos included. Videos can take a lot of space." else "so videos won't appear unless you include them.",
                    style = MaterialTheme.typography.bodySmall, color = Ink.TextDim,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                Graph.offlineSaver.save(label, query, max, videos, poolId, all = max == ALL)
                onDismiss()
            }) { Text("Save", maxLines = 1) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", maxLines = 1) } },
        containerColor = Ink.Surface2,
    )
}

/** The "All" choice in [SaveOfflineDialog]. */
private const val ALL = 0
