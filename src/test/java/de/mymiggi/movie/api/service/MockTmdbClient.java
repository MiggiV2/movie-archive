package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.tmdb.TmdbFindResponse;
import de.mymiggi.movie.api.entity.tmdb.TmdbGenre;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieDetails;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieSummary;
import de.mymiggi.movie.api.entity.tmdb.TmdbSearchResponse;
import de.mymiggi.movie.api.entity.tmdb.TmdbTvDetails;
import io.quarkus.test.Mock;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ProcessingException;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@Mock
@ApplicationScoped
@RestClient
public class MockTmdbClient implements TmdbClient
{
	public static final String MOCK_IMDB_ID = "tt0000001";
	public static final String UNKNOWN_IMDB_ID = "tt9999999";
	public static final String FAILING_QUERY = "Unreachable Movie";
	public static final long MOCK_TMDB_ID = 42L;
	public static final int MOCK_YEAR = 2020;
	public static final String MOCK_POSTER_PATH = "/mockPoster.jpg";
	public static final String MOCK_TV_IMDB_ID = "tt0000002";
	public static final long MOCK_TMDB_TV_ID = 43L;
	public static final String MOCK_TV_POSTER_PATH = "/mockTvPoster.jpg";

	@Override
	public TmdbFindResponse find(String externalId, String externalSource)
	{
		if (UNKNOWN_IMDB_ID.equals(externalId))
		{
			return new TmdbFindResponse(List.of(), List.of());
		}
		if (MOCK_TV_IMDB_ID.equals(externalId))
		{
			return new TmdbFindResponse(List.of(), List.of(new TmdbMovieSummary(MOCK_TMDB_TV_ID)));
		}
		return new TmdbFindResponse(List.of(new TmdbMovieSummary(MOCK_TMDB_ID)), List.of());
	}

	@Override
	public TmdbSearchResponse searchMovie(String query, Integer year, String language)
	{
		if (FAILING_QUERY.equals(query))
		{
			throw new ProcessingException("UnknownHostException: api.themoviedb.org");
		}
		return new TmdbSearchResponse(List.of(new TmdbMovieSummary(MOCK_TMDB_ID)));
	}

	@Override
	public TmdbMovieDetails movie(long id, String language)
	{
		return new TmdbMovieDetails(id, MOCK_IMDB_ID, "Mock Movie", "Mock Movie", MOCK_YEAR + "-05-01", 100,
			List.of(new TmdbGenre(18, "Drama")), 7.4, 1200L, MOCK_POSTER_PATH, "A mock plot.");
	}

	@Override
	public TmdbTvDetails tv(long id, String language)
	{
		return new TmdbTvDetails(id, "Mock Series", "Mock Series", "2022-05-05", List.of(50),
			List.of(new TmdbGenre(10765, "Sci-Fi & Fantasy")), 8.1, 900L, MOCK_TV_POSTER_PATH, "A mock series plot.");
	}
}
