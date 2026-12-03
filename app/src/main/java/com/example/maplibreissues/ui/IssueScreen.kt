package com.example.maplibreissues.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.maplibreissues.Issue
import com.example.maplibreissues.issues

/**
 * The screen of one issue: its instructions on top, then [controls], and [map] in the remaining
 * space.
 *
 * @param controls switches and buttons that change what the reproduction does
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueScreen(
    issue: Issue,
    controls: @Composable ColumnScope.() -> Unit = {},
    map: @Composable () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(issue.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                actions = {
                    issue.url?.let { url ->
                        TextButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        ) { Text("Open issue") }
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                issue.steps.forEachIndexed { index, step ->
                    Text("${index + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                }
                Labelled("Expected", issue.expected)
                Labelled("Actual", issue.actual)
                controls()
            }
            Box(Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp)) { map() }
        }
    }
}

@Composable
private fun Labelled(label: String, text: String) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
    )
    Text(text, style = MaterialTheme.typography.bodyMedium)
}

@Preview
@Composable
private fun IssueScreenPreview() {
    AppTheme { IssueScreen(issues.first()) {} }
}
