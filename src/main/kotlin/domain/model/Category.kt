package domain.model

data class Category(
    val id: Long? = null,
    val name: String,
) {
    init {
        require(name.isNotBlank()) { "El nombre de la categoría no puede estar vacío" }
    }
}
