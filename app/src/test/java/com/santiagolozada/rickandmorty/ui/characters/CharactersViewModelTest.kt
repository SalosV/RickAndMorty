package com.santiagolozada.rickandmorty.ui.characters

import app.cash.turbine.test
import com.santiagolozada.rickandmorty.data.model.Character
import com.santiagolozada.rickandmorty.data.model.CharacterStatus
import com.santiagolozada.rickandmorty.data.repository.CharacterRepository
import com.santiagolozada.rickandmorty.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CharactersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: CharacterRepository = mockk()

    @Test
    fun `emits Success when repository returns characters`() = runTest {
        // Given
        val characters = listOf(rick, morty)
        coEvery { repository.getCharacters() } returns characters

        // When
        val viewModel = CharactersViewModel(repository)

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is CharactersUiState.Success)
            assertEquals(characters, (state as CharactersUiState.Success).characters)
        }
    }

    @Test
    fun `emits Error with NETWORK type when repository throws IOException`() = runTest {
        coEvery { repository.getCharacters() } throws IOException("no internet")

        val viewModel = CharactersViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is CharactersUiState.Error)
            assertEquals(ErrorType.NETWORK, (state as CharactersUiState.Error).type)
        }
    }

    @Test
    fun `emits Error with SERVER type and code when repository throws HttpException`() = runTest {
        val response = Response.error<Any>(500, "".toResponseBody())
        coEvery { repository.getCharacters() } throws HttpException(response)

        val viewModel = CharactersViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem() as CharactersUiState.Error
            assertEquals(ErrorType.SERVER, state.type)
            assertEquals(500, state.code)
        }
    }

    @Test
    fun `emits Error with UNKNOWN type on unexpected exception`() = runTest {
        coEvery { repository.getCharacters() } throws RuntimeException("boom")

        val viewModel = CharactersViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem() as CharactersUiState.Error
            assertEquals(ErrorType.UNKNOWN, state.type)
        }
    }

    @Test
    fun `retry recovers from error and emits Success`() = runTest {
        // Primer call falla, segundo call funciona
        coEvery { repository.getCharacters() } throws IOException() andThen listOf(rick)

        val viewModel = CharactersViewModel(repository)

        viewModel.uiState.test {
            val errorState = awaitItem()
            assertTrue(errorState is CharactersUiState.Error)

            viewModel.loadCharacters()

            val successState = awaitItem()
            assertTrue(successState is CharactersUiState.Success)
            assertEquals(1, (successState as CharactersUiState.Success).characters.size)
        }
    }

    companion object {
        private val rick = Character(
            id = 1,
            name = "Rick Sanchez",
            status = CharacterStatus.ALIVE,
            species = "Human",
            image = "https://example.com/rick.png"
        )
        private val morty = Character(
            id = 2,
            name = "Morty Smith",
            status = CharacterStatus.ALIVE,
            species = "Human",
            image = "https://example.com/morty.png"
        )
    }
}