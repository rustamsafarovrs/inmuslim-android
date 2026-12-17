package tj.rsdevteam.inmuslim.data.models

/**
 * Created by Rustam Safarov on 6/25/24.
 * github.com/rustamsafarovrs
 */

data class Region(
    val id: Long,
    val name: String,
)

fun List<Region>.matching(query: String): List<Region> {
    val q = query.trim()
    return if (q.isEmpty()) this else filter { it.name.contains(q, ignoreCase = true) }
}
