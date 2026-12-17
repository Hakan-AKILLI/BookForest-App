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
    val suggestedGenre: BookGenre?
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
    val titleLower = bookTitle.lowercase()
    val genre = when {
        subjectsLower.any {
            it.contains("poetry") || it.contains("poem") || it.contains("şiir")
        } || titleLower.contains("şiir") || titleLower.contains("poem") -> BookGenre.SIIR

        subjectsLower.any {
            it.contains("science fiction") ||
                it.contains("sci-fi") ||
                it.contains("fantasy") ||
                it.contains("bilim kurgu")
        } -> BookGenre.BILIM_KURGU

        subjectsLower.any {
            it.contains("biography") ||
                it.contains("autobiography") ||
                it.contains("memoir") ||
                it.contains("biyografi") ||
                it.contains("anı")
        } || titleLower.contains("biyografi") || titleLower.contains("biography") || titleLower.contains("hatırat") -> BookGenre.BIYOGRAFI

        subjectsLower.any {
            it.contains("travel") ||
                it.contains("voyages") ||
                it.contains("exploration") ||
                it.contains("geography") ||
                it.contains("seyahat") ||
                it.contains("gezi")
        } || titleLower.contains("seyahatname") || titleLower.contains("seyahat") -> BookGenre.SEYAHATNAME

        subjectsLower.any {
            it.contains("academic") ||
                it.contains("science") ||
                it.contains("mathematics") ||
                it.contains("computer") ||
                it.contains("engineering") ||
                it.contains("medicine") ||
                it.contains("history") ||
                it.contains("philosophy") ||
                it.contains("economics") ||
                it.contains("psychology") ||
                it.contains("textbook") ||
                it.contains("research") ||
                it.contains("akademik") ||
                it.contains("bilim") ||
                it.contains("tarih") ||
                it.contains("felsefe")
        } -> BookGenre.AKADEMIK

        subjectsLower.any {
            it.contains("fiction") ||
                it.contains("novel") ||
                it.contains("roman") ||
                it.contains("stories") ||
                it.contains("story") ||
                it.contains("öykü") ||
                it.contains("hikaye")
        } -> BookGenre.ROMAN

        else -> null
    }

    return BookSearchResult(
        id = key ?: bookTitle,
        title = bookTitle,
        author = authorText,
        pageCount = pages,
        suggestedGenre = genre
    )
}
