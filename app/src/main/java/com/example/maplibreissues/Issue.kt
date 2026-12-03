package com.example.maplibreissues

import android.app.Activity
import com.example.maplibreissues.issues.SortKeyFadeActivity

/**
 * A MapLibre issue that the app demonstrates.
 *
 * @property url the issue in the MapLibre issue tracker, or null when it is not filed yet
 * @property steps what the user does to see the issue
 * @property activity the activity that reproduces the issue
 */
data class Issue(
    val title: String,
    val url: String?,
    val steps: List<String>,
    val expected: String,
    val actual: String,
    val activity: Class<out Activity>
)

/** The issues shown in the list of the main screen, in this order. */
val issues: List<Issue> = listOf(
    SortKeyFadeActivity.ISSUE
)
