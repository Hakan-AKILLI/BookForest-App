package com.example.bookforest.data.remote

import com.example.bookforest.data.model.BookGenre
import com.google.gson.annotations.SerializedName

data class OpenLibraryResponse(
    val docs: List<OpenLibraryDoc>? = null
)

data class OpenLibraryDoc(
    val key: String? = null,
    val title: String? = null,
    @SerializedName("author_name")
    val authorName: List<String>? = null,
    @SerializedName("number_of_pages_median")
    val numberOfPagesMedian: Int? = null,
    val subject: List<String>? = null
)

data class BookSearchResult(
    val id: String,
    val title: String,
    val author: String,
    val pageCount: Int,
    val suggestedGenre: BookGenre
)

fun OpenLibraryDoc.toSearchResult(): BookSearchResult? {
    val bookTitle = title?.trim()
    if (bookTitle.isNullOrEmpty()) return null

    val authorText = authorName
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString(", ")
        ?.takeIf { it.isNotBlank() }
        ?: "Bilinmeyen Yazar"

    val pages = numberOfPagesMedian?.takeIf { it > 0 } ?: 250

    val subjectsLower = subject.orEmpty().map { it.lowercase() }
    val genre = when {
        subjectsLower.any {
            it.contains("poetry") || it.contains("poem") || it.contains("şiir")
        } -> BookGenre.SIIR

        subjectsLower.any {
            it.contains("science fiction") ||
                it.contains("sci-fi") ||
                it.contains("fantasy") ||
                it.contains("bilim kurgu")
        } -> BookGenre.BILIM_KURGU

        else -> BookGenre.ROMAN
    }

    return BookSearchResult(
        id = key ?: bookTitle,
        title = bookTitle,
        author = authorText,
        pageCount = pages,
        suggestedGenre = genre
    )
}
