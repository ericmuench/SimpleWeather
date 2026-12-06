package digital.muench.eric.simpleweather.presentation.features.map.components.layers

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.maplibre.compose.expressions.dsl.Feature.get
import org.maplibre.compose.expressions.dsl.any
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.case
import org.maplibre.compose.expressions.dsl.coalesce
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.format
import org.maplibre.compose.expressions.dsl.span
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.sources.VectorSource
import org.maplibre.compose.util.MaplibreComposable
import java.util.Locale

private const val FILTER_CATEGORY_CLASS = "class"

private const val FILTER_CATEGORY_VALUE_TOWN = "town"
private const val FILTER_CATEGORY_VALUE_CITY = "city"

@Composable
@MaplibreComposable
fun MaterialCityNameLayer(
    source: VectorSource,
) {
    SymbolLayer(
        id = "custom-city-labels",
        source = source,
        sourceLayer = "place",
        filter = cityFilter(),
        textField = cityTextField(),
        textColor = const(MaterialTheme.colorScheme.primary),
        textSize = cityTextSize(),
        textFont = const(listOf("Noto Sans Regular")),
        textHaloColor = const(MaterialTheme.colorScheme.background),
        textHaloWidth = const(0.5.dp),
        textOpacity = const(0.75f),
    )
}

private fun cityFilter() = any(
    get(FILTER_CATEGORY_CLASS).asString() eq const(FILTER_CATEGORY_VALUE_CITY),
    get(FILTER_CATEGORY_CLASS).asString() eq const(FILTER_CATEGORY_VALUE_TOWN),
)

private fun cityTextField() = format(
    span(
        coalesce(
            get("name_${Locale.getDefault().language}").asString(),
            get("name").asString()
        )
    )
)

@Composable
private fun cityTextSize() = switch(
    input = get(FILTER_CATEGORY_CLASS),
    cases = listOf(
        case(
            label = FILTER_CATEGORY_VALUE_TOWN,
            output = const(MaterialTheme.typography.bodyMedium.fontSize),
        ),
        case(
            label = FILTER_CATEGORY_VALUE_CITY,
            output = const(MaterialTheme.typography.bodyLarge.fontSize),
        ),
    ),
    fallback = const(MaterialTheme.typography.bodyMedium.fontSize),
)