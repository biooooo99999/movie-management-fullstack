package com.moviedb.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moviedb.android.model.Movie

/**
 * Displayed at the top of EVERY page to satisfy Requirement 5:
 * Shows a live running Timer and the IP address used to connect to the REST server.
 */
@Composable
fun ServerTimerBanner(
    serverIp: String,
    serverPort: String,
    contextPath: String,
    timerText: String,
    clockText: String,
    onUpdateServer: (ip: String, port: String, contextPath: String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Timer: $timerText",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Text(
                    text = "Time: $clockText",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Server IP",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "REST Server IP: $serverIp:$serverPort",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "http://$serverIp:$serverPort/$contextPath/api/movies",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Server IP",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        EditServerDialog(
            currentIp = serverIp,
            currentPort = serverPort,
            currentContext = contextPath,
            onDismiss = { showEditDialog = false },
            onSave = { newIp, newPort, newCtx ->
                onUpdateServer(newIp, newPort, newCtx)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun EditServerDialog(
    currentIp: String,
    currentPort: String,
    currentContext: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var ip by remember { mutableStateOf(currentIp) }
    var port by remember { mutableStateOf(currentPort) }
    var ctx by remember { mutableStateOf(currentContext) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("REST Server Connection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Use 10.0.2.2 for Android Emulator, or your PC's Wi-Fi IPv4 address for a physical phone.",
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = ip,
                    onValueChange = { ip = it },
                    label = { Text("Server IP Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = port,
                    onValueChange = { port = it },
                    label = { Text("Port (GlassFish default: 8080)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ctx,
                    onValueChange = { ctx = it },
                    label = { Text("Context Root") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(ip, port, ctx) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun StatusBanner(
    message: String,
    isError: Boolean
) {
    val bgColor = if (isError) Color(0xFFFEE2E2) else Color(0xFFDCFCE7)
    val textColor = if (isError) Color(0xFF991B1B) else Color(0xFF166534)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = message,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
fun MovieDetailCard(
    heading: String,
    movie: Movie
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = heading,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 15.sp
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Movie ID:  ${movie.movieID}", fontWeight = FontWeight.Medium)
            Text("Title:     ${movie.title}", fontWeight = FontWeight.Medium)
            Text("Year:      ${movie.year}", fontWeight = FontWeight.Medium)
            Text("Director:  ${movie.director}", fontWeight = FontWeight.Medium)
        }
    }
}

/**
 * Clean bordered table for displaying movie records (used in Find All and Delete screens).
 */
@Composable
fun MovieTable(
    movies: List<Movie>,
    modifier: Modifier = Modifier
) {
    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val headerBg = MaterialTheme.colorScheme.primary
    val headerText = MaterialTheme.colorScheme.onPrimary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
    ) {
        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .padding(vertical = 10.dp, horizontal = 8.dp)
        ) {
            Text("ID", color = headerText, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(0.7f))
            Text("Title", color = headerText, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1.6f))
            Text("Year", color = headerText, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(0.8f))
            Text("Director", color = headerText, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1.3f))
        }

        if (movies.isEmpty()) {
            Text(
                text = "No movies found in database.",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            movies.forEachIndexed { index, movie ->
                val rowBg = if (index % 2 == 0) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .padding(vertical = 10.dp, horizontal = 8.dp)
                ) {
                    Text("${movie.movieID}", fontSize = 13.sp, modifier = Modifier.weight(0.7f))
                    Text(movie.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.6f))
                    Text("${movie.year}", fontSize = 13.sp, modifier = Modifier.weight(0.8f))
                    Text(movie.director, fontSize = 13.sp, modifier = Modifier.weight(1.3f))
                }
                if (index < movies.lastIndex) {
                    HorizontalDivider(color = borderColor)
                }
            }
        }
    }
}
