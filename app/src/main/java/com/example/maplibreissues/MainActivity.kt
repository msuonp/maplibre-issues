package com.example.maplibreissues

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.maplibreissues.ui.AppTheme
import org.maplibre.android.BuildConfig

/** Lists the issues. Selecting one opens the activity that reproduces it. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                IssueList(issues) { startActivity(Intent(this, it.activity)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IssueList(issues: List<Issue>, onSelect: (Issue) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.app_name) + " · SDK " + BuildConfig.MAPLIBRE_VERSION_STRING)
                }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            items(issues) { issue ->
                ListItem(
                    headlineContent = { Text(issue.title) },
                    supportingContent = { Text(issue.url ?: "Not filed yet") },
                    modifier = Modifier.clickable { onSelect(issue) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Preview
@Composable
private fun IssueListPreview() {
    AppTheme { IssueList(issues) {} }
}
