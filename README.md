# MapLibre issues

A small Android app that reproduces issues of
[MapLibre Native](https://github.com/maplibre/maplibre-native). The app starts with a list of
issues. Selecting one opens a screen that shows what to do, what should happen, what happens
instead, and a map on which to try it.

## Issues

| Issue | Code | Reported |
|---|---|---|
| With `symbol-sort-key`, a new symbol with `icon-allow-overlap` is shown, hidden and faded in unless it has the lowest sort key in its tile | [SortKeyFadeActivity.kt](app/src/main/java/com/example/maplibreissues/issues/SortKeyFadeActivity.kt) | [#5194](https://github.com/maplibre/maplibre-native/issues/5194) |

## Running

Open the project in Android Studio, or build and install from the command line:

```
./gradlew :app:installDebug
```

The app needs no API keys or accounts. It uses the MapLibre Android SDK version set as `maplibre`
in [gradle/libs.versions.toml](gradle/libs.versions.toml); change it there to try another release.
The main screen shows the version in use.

## Adding an issue

1. Add an activity to the `issues` package. Give it a companion `ISSUE` with the title, steps,
   expected and actual behaviour, and show it with `IssueScreen` and `MapLibreMapView`.
2. Declare the activity in `AndroidManifest.xml`.
3. Add its `ISSUE` to the list in `Issue.kt`, and a row to the table above.

Keep each reproduction in its own file and as small as the issue allows. Prefer a style written
inline, so that the reproduction needs no network and no keys.

## Licence

BSD 2-Clause, the licence of MapLibre Native. See [LICENSE](LICENSE).
