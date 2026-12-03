package com.example.maplibreissues.issues

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PointF
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.maplibreissues.Issue
import com.example.maplibreissues.ui.AppTheme
import com.example.maplibreissues.ui.IssueScreen
import com.example.maplibreissues.ui.MapLibreMapView
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import kotlin.random.Random

/**
 * With `symbol-sort-key`, a new symbol with `icon-allow-overlap` is shown, hidden and faded in
 * unless it has the lowest sort key in its tile.
 *
 * The button replaces the data of a GeoJSON source with two new points, one with sort key 1 and
 * one with sort key 2.
 */
class SortKeyFadeActivity : ComponentActivity() {

    private var style by mutableStateOf<Style?>(null)
    private var map: MapLibreMap? = null
    private var source: GeoJsonSource? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                var sortKey by rememberSaveable { mutableStateOf(true) }
                var allowOverlap by rememberSaveable { mutableStateOf(true) }

                LaunchedEffect(style, sortKey, allowOverlap) {
                    style?.let { setLayer(it, sortKey, allowOverlap) }
                }

                IssueScreen(
                    issue = ISSUE,
                    controls = {
                        SwitchRow("symbol-sort-key: [\"get\", \"key\"]", sortKey) { sortKey = it }
                        SwitchRow("icon-allow-overlap: true", allowOverlap) { allowOverlap = it }
                        Button(onClick = ::setNewPoints, enabled = style != null) {
                            Text("Set new points")
                        }
                    }
                ) {
                    MapLibreMapView(Modifier.fillMaxSize(), ::onMapReady)
                }
            }
        }
    }

    private fun onMapReady(map: MapLibreMap) {
        // The centre of a tile, zoomed in so that the tile covers the screen of a phone: the
        // two points have to be in the same tile.
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(61.5227, 23.7305), 10.9))
        map.setStyle(Style.Builder().fromJson(EMPTY_STYLE)) { loadedStyle ->
            loadedStyle.addImage("blue", square(Color.BLUE))
            loadedStyle.addImage("red", square(Color.RED))
            source = GeoJsonSource(SOURCE_ID).also { loadedStyle.addSource(it) }
            this.map = map
            style = loadedStyle
        }
    }

    /** Sets sort key 1 at a random point near the centre of the map and sort key 2 right of it. */
    private fun setNewPoints() {
        val map = map ?: return
        // A touch on the map would render a frame, and a frame less than 0.3 s before the new
        // data leaves out the first part of the issue. So the points do not come from a tap.
        val x = map.width / 2 + Random.nextInt(-200, 200)
        val y = map.height / 2 + Random.nextInt(-200, 200)
        val left = map.projection.fromScreenLocation(PointF(x.toFloat(), y.toFloat()))
        val right = map.projection.fromScreenLocation(PointF(x + 2f * ICON_SIZE, y.toFloat()))
        source?.setGeoJson(
            FeatureCollection.fromFeatures(
                listOf(feature(left, key = 1, icon = "blue"), feature(right, key = 2, icon = "red"))
            )
        )
    }

    private fun setLayer(style: Style, sortKey: Boolean, allowOverlap: Boolean) {
        style.removeLayer(LAYER_ID)
        val layer = SymbolLayer(LAYER_ID, SOURCE_ID).withProperties(
            PropertyFactory.iconImage(Expression.get("icon")),
            PropertyFactory.iconAllowOverlap(allowOverlap)
        )
        if (sortKey) {
            layer.setProperties(PropertyFactory.symbolSortKey(Expression.get("key")))
        }
        style.addLayer(layer)
    }

    private fun feature(latLng: LatLng, key: Int, icon: String): Feature =
        Feature.fromGeometry(Point.fromLngLat(latLng.longitude, latLng.latitude)).apply {
            addNumberProperty("key", key)
            addStringProperty("icon", icon)
        }

    private fun square(color: Int): Bitmap =
        Bitmap.createBitmap(ICON_SIZE, ICON_SIZE, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }

    companion object {
        val ISSUE = Issue(
            title = "symbol-sort-key: new symbol is shown, hidden and faded in",
            url = "https://github.com/maplibre/maplibre-native/issues/5194",
            steps = listOf(
                "Press \"Set new points\" without touching the map. A blue square (sort key 1) " +
                    "and a red square (sort key 2) are set as the new data of a GeoJSON source.",
                "Watch the red square for a second, then press again."
            ),
            expected = "Both squares appear at once and stay, as they do with symbol-sort-key " +
                "switched off.",
            actual = "The red square appears, disappears after about 0.3 s and fades back in. " +
                "If the map has drawn a frame during the 0.3 s before the press, it only fades " +
                "in. The blue square, with the lowest sort key in the tile, does neither.",
            activity = SortKeyFadeActivity::class.java
        )

        private const val SOURCE_ID = "points"
        private const val LAYER_ID = "points"
        private const val ICON_SIZE = 64

        // Needs no network: a background and nothing else.
        private const val EMPTY_STYLE = """
            {
              "version": 8,
              "sources": {},
              "layers": [
                {"id": "background", "type": "background", "paint": {"background-color": "#f2f2f2"}}
              ]
            }
        """
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onCheckedChange)
    }
}
