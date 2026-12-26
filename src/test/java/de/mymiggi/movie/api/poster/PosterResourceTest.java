package de.mymiggi.movie.api.poster;

import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@QuarkusTest
@TestSecurity(user = "test", roles = "movie_group@sso.mymiggi.de")
class PosterResourceTest
{
	private static final String IMAGE = "https://image.tmdb.org/t/p/w500/resource-test.jpg";
	private static final Poster POSTER = new Poster(new byte[] { 1, 2, 3 }, "image/jpeg");

	@InjectMock
	PosterStorage storage;

	@InjectMock
	PosterDownloader downloader;

	private long movieId;

	@BeforeEach
	void createMovie()
	{
		when(storage.isEnabled()).thenReturn(true);
		when(storage.find(any())).thenReturn(Optional.empty());
		when(downloader.download(any())).thenReturn(Optional.empty());
		movieId = QuarkusTransaction.requiringNew().call(() -> {
			MovieEntity movie = new MovieEntity(2020, "Poster Movie", null, null, "BD");
			movie.persist();
			MovieMetaData metaData = new MovieMetaData();
			metaData.setPrimaryImage(IMAGE);
			metaData.setMovieEntity(movie);
			metaData.persist();
			return movie.id;
		});
	}

	@AfterEach
	void deleteMovie()
	{
		QuarkusTransaction.requiringNew().run(() -> {
			MovieMetaData.delete("movieEntity.id", movieId);
			MovieEntity.deleteById(movieId);
		});
	}

	@Test
	void serves_archived_poster_without_upstream_call()
	{
		when(storage.find(PosterUrls.key(IMAGE))).thenReturn(Optional.of(POSTER));

		byte[] body = getPoster().statusCode(200)
			.contentType("image/jpeg")
			.header("Cache-Control", containsString("private"))
			.header("X-Content-Type-Options", is("nosniff"))
			.extract().asByteArray();

		assertArrayEquals(POSTER.content(), body);
		verify(downloader, never()).download(any());
	}

	@Test
	void downloads_and_archives_a_missing_poster()
	{
		when(downloader.download(IMAGE)).thenReturn(Optional.of(POSTER));

		getPoster().statusCode(200).contentType("image/jpeg");

		verify(storage).save(eq(PosterUrls.key(IMAGE)), eq(POSTER));
	}

	@Test
	void redirects_upstream_when_storage_is_unreachable()
	{
		when(storage.find(any())).thenThrow(new IllegalStateException("storage down"));

		getPoster().statusCode(307).header("Location", is(IMAGE));
	}

	@Test
	void still_serves_the_download_when_saving_fails()
	{
		when(downloader.download(IMAGE)).thenReturn(Optional.of(POSTER));
		doThrow(new IllegalStateException("storage full")).when(storage).save(any(), any());

		getPoster().statusCode(200);
	}

	@Test
	void redirects_upstream_without_a_bucket()
	{
		when(storage.isEnabled()).thenReturn(false);

		getPoster().statusCode(307).header("Location", is(IMAGE));
		verify(downloader, never()).download(any());
	}

	@Test
	@TestSecurity(user = "")
	void requires_a_login()
	{
		when(storage.find(PosterUrls.key(IMAGE))).thenReturn(Optional.of(POSTER));

		getPoster().statusCode(anyOf(is(401), is(302)));
		verify(storage, never()).find(any());
	}

	@Test
	void unknown_movie_has_no_poster()
	{
		given().when().get("/ui/movies/999999/poster").then().statusCode(404);
		verify(downloader, never()).download(any());
	}

	private ValidatableResponse getPoster()
	{
		return given().redirects().follow(false).when()
			.get("/ui/movies/" + movieId + "/poster")
			.then();
	}
}
