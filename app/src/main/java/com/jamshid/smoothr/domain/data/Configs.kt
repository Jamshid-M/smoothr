import kotlinx.serialization.Serializable

@Serializable
data class ConfigOption(
    val id: String,
    val name: String,
    val extraPrice: Double
)

@Serializable
enum class SelectionType { SINGLE, MULTIPLE }

@Serializable
data class ConfigGroup(
    val id: String,
    val name: String,
    val type: SelectionType,
    val options: List<ConfigOption>
)