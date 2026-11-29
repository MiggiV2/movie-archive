package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.entity.tmdb.TmdbGenre;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieDetails;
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
}
