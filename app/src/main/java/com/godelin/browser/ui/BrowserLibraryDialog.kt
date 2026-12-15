package com.godelin.browser.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.godelin.browser.data.SavedPage

internal val READER_MODE_SCRIPT = """
(function() {
  var old = document.getElementById('godelin-reader-style');
  if (old) old.remove();
  var style = document.createElement('style');
  style.id = 'godelin-reader-style';
  style.textContent = 'body{max-width:760px!important;margin:24px auto!important;padding:24px!important;background:#f6f4ee!important;color:#222!important;font:19px/1.75 Georgia,serif!important} img,video,iframe,aside,nav,footer,header{max-width:100%}';
  document.head.appendChild(style);
})();
""".trimIndent()

@Composable
internal fun BrowserLibraryDialog(
    title: String,
    pages: List<SavedPage>,
    onDismiss: () -> Unit,
    onOpen: (String) -> Unit,
    onRemove: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null
) {
    var query by remember(title) { mutableStateOf("") }
    val filtered = pages.filter {
        query.isBlank() || it.title.contains(query, true) || it.url.contains(query, true)
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(.82f).padding(18.dp)
                .clip(RoundedCornerShape(26.dp)).background(Color(0xFF171A1D)).padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, modifier = Modifier.weight(1f), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                if (onClear != null) IconButton(onClick = onClear) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear", tint = Color(0xFFB9C1C6))
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFFB9C1C6))
                }
            }
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search") }, singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF9BDCCF), unfocusedBorderColor = Color(0xFF41484B),
                    cursorColor = Color(0xFF9BDCCF)
                )
            )
            Spacer(Modifier.height(12.dp))
            if (filtered.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(if (pages.isEmpty()) "Nothing saved yet" else "No matching pages", color = Color(0xFF9DA7A5))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items(filtered, key = { it.url }) { page ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFF22272A)).clickable { onOpen(page.url) }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = Color(0xFF9BDCCF))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(page.title.ifBlank { page.url }, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(page.url, color = Color(0xFF9DA7A5), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (onRemove != null) IconButton(onClick = { onRemove(page.url) }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color(0xFFB9C1C6))
                            }
                        }
                    }
                }
            }
        }
    }
}
