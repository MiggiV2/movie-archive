package de.mymiggi.movie.api.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.mymiggi.movie.api.entity.DetailedMovie;
import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.entity.db.MovieEntity;

import org.junit.jupiter.api.Test;

import java.util.Optional;

class MovieTemplateExtensionsTest
{
	private static final String RAW_IMAGE = "https://m.media-amazon.com/images/M/abc@._V1_.jpg";
	private static final long MOVIE_ID = 7L;
	private static final String LOCAL_POSTER = "/ui/movies/7/poster";
	private static final String DEFAULT_POSTER = "/img/default-poster.webp";

	@Test
	void posterThumbPointsToTheArchive()
	{
		MovieEntity entity = new MovieEntity();
		entity.id = MOVIE_ID;
		MoviePreview preview = new MoviePreview(entity, Optional.empty());
		preview.setImage(RAW_IMAGE);

		assertEquals(LOCAL_POSTER, MovieTemplateExtensions.posterThumb(preview));
	}

	@Test
	void posterFullUsesTheSamePosterAsThePreview()
	{
		DetailedMovie movie = new DetailedMovie();
		movie.setId(MOVIE_ID);
		movie.setImage(RAW_IMAGE);

		assertEquals(LOCAL_POSTER, MovieTemplateExtensions.posterFull(movie));
	}

	@Test
	void posterFullFallsBackWhenImageMissing()
	{
		DetailedMovie movie = new DetailedMovie();
		movie.setImage(null);

		assertEquals(DEFAULT_POSTER, MovieTemplateExtensions.posterFull(movie));
	}
}
