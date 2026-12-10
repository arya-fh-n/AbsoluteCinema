package com.arfdevs.absolutecinema.domain.base

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.arfdevs.absolutecinema.domain.model.PaginatedModel
import com.arfdevs.absolutecinema.domain.utils.timberError
import kotlinx.coroutines.CancellationException


class GenericPagingSource<Source : Any>(
    private val initialPage: Int = 1,
    private val fetchData: suspend (page: Int) -> PaginatedModel<Source>
) : PagingSource<Int, Source>() {

    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, Source> {
        val currentPage = params.key ?: initialPage
        return try {
            val response = fetchData(currentPage)

            val prev = if (currentPage == 1) null else currentPage - 1
            val next = if (currentPage < response.totalPages) {
                currentPage + 1
            } else null

            LoadResult.Page(
                data = response.results,
                prevKey = prev,
                nextKey = next
            )
        } catch (e: CancellationException) {
            timberError("load", e)
            throw e
        } catch (e: Exception) {
            timberError("load", e)
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(
        state: PagingState<Int, Source>
    ): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.let { page ->
                page.prevKey?.plus(1) ?: page.nextKey?.minus(1)
            }
        }
    }


}
