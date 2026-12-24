package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.entity.tmdb.TmdbGenre;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieDetails;
import de.mymiggi.movie.api.entity.tmdb.TmdbTvDetails;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TmdbTitleMapperTest
{
	@Test
	void mapsTmdbDetailsToTitle()
	{
		// given
		TmdbMovieDetails details = new TmdbMovieDetails(1, "tt1833116", "The Informer", "The Informer", "2019-08-30", 113,
			List.of(new TmdbGenre(80, "Crime"), new TmdbGenre(53, "Thriller")), 6.5, 900L, "/poster.jpg", "plot");

		// when
		Title title = TmdbTitleMapper.toTitle(details);

		// then
		assertEquals("tt1833116", title.id);
		assertEquals("The Informer", title.primaryTitle);
		assertEquals(2019, title.startYear);
		assertEquals(113 * 60, title.runtimeSeconds);
		assertEquals(List.of("Crime", "Thriller"), title.genres);
		assertEquals(6.5, title.rating.aggregateRating);
		assertEquals("https://image.tmdb.org/t/p/w500/poster.jpg", title.primaryImage.url);
	}

	@Test
	void toleratesMissingOptionalFields()
	{
		// given
		TmdbMovieDetails details = new TmdbMovieDetails(1, "tt0048193", "Piroschka", null, "", null, null, null, null, null, null);

		// when
		Title title = TmdbTitleMapper.toTitle(details);

		// then
		assertEquals(0, title.startYear);
		assertEquals(0, title.runtimeSeconds);
		assertEquals(List.of(), title.genres);
		assertEquals(0, title.rating.aggregateRating);
		assertNull(title.primaryImage);
	}

	@Test
	void mapsTmdbTvDetailsToTitle()
	{
		// given
		TmdbTvDetails details = new TmdbTvDetails(103516, "Star Trek: Strange New Worlds", "Star Trek: Strange New Worlds", "2022-05-05",
			List.of(52), List.of(new TmdbGenre(10765, "Sci-Fi & Fantasy")), 8.1, 1300L, "/snw.jpg", "plot");

		// when
		Title title = TmdbTitleMapper.toTitle(details, "tt12327578");

		// then
		assertEquals("tt12327578", title.id);
		assertEquals("tvSeries", title.type);
		assertEquals("Star Trek: Strange New Worlds", title.primaryTitle);
		assertEquals(2022, title.startYear);
		assertEquals(52 * 60, title.runtimeSeconds);
		assertEquals(List.of("Sci-Fi", "Fantasy"), title.genres);
		assertEquals(8.1, title.rating.aggregateRating);
		assertEquals("https://image.tmdb.org/t/p/w500/snw.jpg", title.primaryImage.url);
	}

	@Test
	void toleratesTvSeriesWithoutEpisodeRuntime()
	{
		// given
		TmdbTvDetails details = new TmdbTvDetails(1, "Series", null, null, List.of(), null, null, null, null, null);

		// when
		Title title = TmdbTitleMapper.toTitle(details, "tt0000002");

		// then
		assertEquals(0, title.startYear);
		assertEquals(0, title.runtimeSeconds);
		assertEquals(List.of(), title.genres);
	}

	@Test
	void normalizesTmdbMovieGenresToArchiveNames()
	{
		// given
		TmdbMovieDetails details = movieWithGenres(new TmdbGenre(878, "Science Fiction"), new TmdbGenre(12, "Adventure"));

		// when
		Title title = TmdbTitleMapper.toTitle(details);

		// then
		assertEquals(List.of("Sci-Fi", "Adventure"), title.genres);
	}

	@Test
	void splitsCombinedTmdbGenresWithoutDuplicates()
	{
		// given
		TmdbMovieDetails details = movieWithGenres(new TmdbGenre(10759, "Action & Adventure"), new TmdbGenre(12, "Adventure"),
			new TmdbGenre(10765, "Sci-Fi & Fantasy"), new TmdbGenre(878, "Science Fiction"));

		// when
		Title title = TmdbTitleMapper.toTitle(details);

		// then
		assertEquals(List.of("Action", "Adventure", "Sci-Fi", "Fantasy"), title.genres);
	}

	private static TmdbMovieDetails movieWithGenres(TmdbGenre... genres)
	{
		return new TmdbMovieDetails(1, "tt0000003", "Movie", "Movie", "2026-01-01", 100, List.of(genres), 7.0, 10L, null, "plot");
	}
}
