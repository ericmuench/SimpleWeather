package digital.muench.eric.simpleweather.domain.features.rainradar.entities

@JvmInline
value class RainRadarHost(val value: String) {
    override fun toString(): String = value
}