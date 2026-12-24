package de.mymiggi.movie.api.mcp;

import de.mymiggi.movie.api.auth.TokenSecrets;
import de.mymiggi.movie.api.entity.TokenRole;
import de.mymiggi.movie.api.entity.db.ApiTokenEntity;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import io.quarkiverse.mcp.server.test.McpAssured;
import io.quarkiverse.mcp.server.test.McpAssured.McpStreamableTestClient;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.vertx.core.MultiMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tool discovery and read-tool behavior over the MCP Streamable HTTP transport, authenticated
 * with an API token via the {@code add-api-tokens} Bearer mechanism.
 */
@QuarkusTest
class MovieToolsTest
{
	private static final String TEST_GENRE = "McpTestGenre";
	private static final String TEST_MOVIE = "Genre Test Movie";
	private static final List<String> ARCHIVE_GENRES = List.of("Action", "Adventure", "Animation", "Biography", "Comedy", "Crime",
		"Documentary", "Drama", "Family", "Fantasy", "History", "Horror", "Music", "Musical", "Mystery", "Romance", "Sci-Fi", "Short",
		"Sport", "Thriller", "War", "Western");

	private String userSecret;
	private String adminSecret;

	@BeforeEach
	void seed()
	{
		QuarkusTransaction.begin();
		ApiTokenEntity.deleteAll();
		userSecret = TokenSecrets.generateSecret();
		adminSecret = TokenSecrets.generateSecret();
		new ApiTokenEntity("user-tok", TokenSecrets.hash(userSecret), "alice", TokenRole.USER).persist();
		new ApiTokenEntity("admin-tok", TokenSecrets.hash(adminSecret), "boss", TokenRole.ADMIN).persist();

		// Deterministic movie + metadata carrying a known genre for the genre tools.
		persistMovie(TEST_MOVIE, TEST_GENRE);
		ARCHIVE_GENRES.forEach(genre -> persistMovie(movieOf(genre), genre));
		QuarkusTransaction.commit();
	}

	private static void persistMovie(String name, String genre)
	{
		MovieEntity movie = new MovieEntity(2019, name, "BlockX", "https://example.test", "BD");
		movie.persist();
		MovieMetaData meta = new MovieMetaData();
		meta.setGenres(List.of(genre));
		meta.setMovieEntity(movie);
		meta.persist();
	}

	private static String movieOf(String genre)
	{
		return TEST_MOVIE + " [" + genre + "]";
	}

	@AfterEach
	void clean()
	{
		QuarkusTransaction.begin();
		ApiTokenEntity.deleteAll();
		for (MovieEntity movie : MovieEntity.<MovieEntity>list("name like ?1", TEST_MOVIE + "%"))
		{
			MovieMetaData.delete("movieEntity", movie);
			movie.delete();
		}
		QuarkusTransaction.commit();
	}

	private McpStreamableTestClient connect(String secret)
	{
		return McpAssured.newStreamableClient()
			.setMcpPath("/mcp")
			.setAdditionalHeaders(message -> MultiMap.caseInsensitiveMultiMap().add("Authorization", "Bearer " + secret))
			.build()
			.connect();
	}

	@Test
	void discoversAllTools()
	{
		connect(adminSecret).when()
			.toolsList(page -> {
				assertNotNull(page.findByName("search_movies"));
				assertNotNull(page.findByName("list_genres"));
				assertNotNull(page.findByName("find_movies_by_genre"));
				assertNotNull(page.findByName("get_movie"));
				assertNotNull(page.findByName("create_movie"));
				assertNotNull(page.findByName("update_movie"));
			})
			.thenAssertResults();
	}

	@Test
	void describesWhereToFindTheShelfLocation()
	{
		connect(userSecret).when()
			.toolsList(page -> {
				String searchDescription = page.findByName("search_movies").description();
				assertTrue(searchDescription.contains("get_movie"));
				assertTrue(searchDescription.contains("shelf location"));
				String detailDescription = page.findByName("get_movie").description();
				assertTrue(detailDescription.contains("'block'"));
				assertTrue(detailDescription.contains("shelf location"));
			})
			.thenAssertResults();
	}

	@Test
	void searchMoviesFindsByTitle()
	{
		connect(userSecret).when()
			.toolsCall("search_movies", Map.of("query", "Oppenheimer"),
				response -> assertTrue(response.firstContent().asText().text().contains("Oppenheimer")))
			.thenAssertResults();
	}

	@Test
	void getMovieReturnsDetail()
	{
		connect(userSecret).when()
			.toolsCall("get_movie", Map.of("id", 278),
				response -> assertTrue(response.firstContent().asText().text().contains("Oppenheimer")))
			.thenAssertResults();
	}

	@Test
	void getMovieUnknownIdReturnsNotFoundResult()
	{
		connect(userSecret).when()
			.toolsCall("get_movie", Map.of("id", 999999),
				response -> assertTrue(response.firstContent().asText().text().contains("No movie found")))
			.thenAssertResults();
	}

	@Test
	void listGenresReturnsGenres()
	{
		// list_genres returns one TextContent item per genre string, so we must scan all
		// content items — not just the first one (which would be the first genre alphabetically).
		connect(userSecret).when()
			.toolsCall("list_genres",
				response -> assertTrue(
					response.content().stream()
						.map(c -> c.asText().text())
						.anyMatch(t -> t.contains(TEST_GENRE)),
					"Expected genre '" + TEST_GENRE + "' in response"))
			.thenAssertResults();
	}

	@Test
	void findMoviesByGenreIsCaseInsensitive()
	{
		connect(userSecret).when()
			.toolsCall("find_movies_by_genre", Map.of("genre", "mcptestgenre"),
				response -> assertTrue(response.firstContent().asText().text().contains(TEST_MOVIE)))
			.thenAssertResults();
	}

	@ParameterizedTest
	@ValueSource(strings = {"Action", "Adventure", "Animation", "Biography", "Comedy", "Crime", "Documentary", "Drama", "Family",
		"Fantasy", "History", "Horror", "Music", "Musical", "Mystery", "Romance", "Sci-Fi", "Short", "Sport", "Thriller", "War",
		"Western"})
	void findMoviesByGenreKeepsArchiveGenresDistinct(String genre)
	{
		assertFindsOnlySeededMovieOf(genre, genre);
	}

	@ParameterizedTest
	@ValueSource(strings = {"scifi", "SciFi", "sci fi", "SCI-FI", " Sci-Fi ", "sci.fi", "Sci\u2011Fi"})
	void findMoviesByGenreIgnoresCaseWhitespaceAndPunctuation(String genre)
	{
		assertFindsOnlySeededMovieOf("Sci-Fi", genre);
	}

	@ParameterizedTest
	@CsvSource({
		"Actionfilme, Action",
		"Abenteuer, Adventure",
		"Abenteuerfilm, Adventure",
		"Zeichentrick, Animation",
		"Trickfilm, Animation",
		"Animationsfilm, Animation",
		"Biografie, Biography",
		"Biographie, Biography",
		"Biopic, Biography",
		"Komödie, Comedy",
		"Komo\u0308die, Comedy",
		"KOMÖDIE, Comedy",
		"Komoedie, Comedy",
		"Komödien, Comedy",
		"Krimi, Crime",
		"Krimis, Crime",
		"Kriminalfilm, Crime",
		"Doku, Documentary",
		"Dokus, Documentary",
		"Dokumentation, Documentary",
		"Dokumentarfilm, Documentary",
		"Dramen, Drama",
		"Familie, Family",
		"Familienfilm, Family",
		"Geschichte, History",
		"Historie, History",
		"Historienfilm, History",
		"Horrorfilm, Horror",
		"Gruselfilm, Horror",
		"Musik, Music",
		"Musicals, Musical",
		"Liebe, Romance",
		"Liebesfilm, Romance",
		"Romantik, Romance",
		"Romanze, Romance",
		"Science Fiction, Sci-Fi",
		"Science-Fiction, Sci-Fi",
		"Science-Fiction-Filme, Sci-Fi",
		"Kurzfilm, Short",
		"Sports, Sport",
		"Krieg, War",
		"Kriegsfilm, War"
	})
	void findMoviesByGenreUnderstandsSynonymsAndGermanNames(String synonym, String genre)
	{
		assertFindsOnlySeededMovieOf(genre, synonym);
	}

	@ParameterizedTest
	@ValueSource(strings = {"Kochsendung", "Sci", "Dram", "Musi", "Film", "", "-"})
	void findMoviesByUnknownGenreReturnsNothing(String genre)
	{
		assertEquals(List.of(), findByGenre(genre));
	}

	private void assertFindsOnlySeededMovieOf(String expectedGenre, String requestedGenre)
	{
		List<String> seededMovies = findByGenre(requestedGenre).stream().filter(movie -> movie.contains(TEST_MOVIE)).toList();
		assertEquals(1, seededMovies.size(), "Seeded movies found for '" + requestedGenre + "': " + seededMovies);
		assertTrue(seededMovies.getFirst().contains(movieOf(expectedGenre)), seededMovies.getFirst());
	}

	private List<String> findByGenre(String genre)
	{
		List<String> movies = new ArrayList<>();
		connect(userSecret).when()
			.toolsCall("find_movies_by_genre", Map.of("genre", genre),
				response -> {
					assertFalse(response.isError());
					response.content().forEach(content -> movies.add(content.asText().text()));
				})
			.thenAssertResults();
		return movies;
	}
}
