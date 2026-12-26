package de.mymiggi.movie.api.poster;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PosterUrlsTest
{
	private static final String IMDB_IMAGE = "https://m.media-amazon.com/images/M/abc@._V1_.jpg";

	@Test
	void upstream_requests_the_low_res_imdb_variant()
	{
		assertEquals("https://m.media-amazon.com/images/M/abc@._V1_QL75_UX380_CR0,0,380,562_.jpg",
			PosterUrls.upstream(IMDB_IMAGE));
	}

	@Test
	void key_changes_with_the_image()
	{
		assertTrue(PosterUrls.key(IMDB_IMAGE).matches("[0-9a-f]{64}"));
		assertNotEquals(PosterUrls.key(IMDB_IMAGE), PosterUrls.key(IMDB_IMAGE + "2"));
	}

	@Test
	void local_url_points_to_the_movie()
	{
		assertEquals("/ui/movies/7/poster", PosterUrls.local(7));
	}

	@Test
	void only_known_image_hosts_are_downloaded()
	{
		assertTrue(PosterDownloader.isAllowed(IMDB_IMAGE));
		assertTrue(PosterDownloader.isAllowed("https://image.tmdb.org/t/p/w500/a.jpg"));
		assertFalse(PosterDownloader.isAllowed("http://image.tmdb.org/t/p/w500/a.jpg"));
		assertFalse(PosterDownloader.isAllowed("https://image.tmdb.org.evil.test/a.jpg"));
		assertFalse(PosterDownloader.isAllowed("https://169.254.169.254/latest"));
		assertFalse(PosterDownloader.isAllowed("not a url"));
	}
}
