package de.mymiggi.movie.api.mcp;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GenreMatcherTest
{
	@Test
	void ignoresMissingArchiveGenres()
	{
		// given
		List<String> archiveGenres = Arrays.asList("Sci-Fi", null);

		// when
		List<String> matching = GenreMatcher.matching("SciFi", archiveGenres);

		// then
		assertEquals(List.of("Sci-Fi"), matching);
	}
}
