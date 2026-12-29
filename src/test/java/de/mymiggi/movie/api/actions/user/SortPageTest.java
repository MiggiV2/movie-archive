package de.mymiggi.movie.api.actions.user;

import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.entity.config.DefaultPage;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

@QuarkusTest
// Add to config:
// %test.quarkus.flyway.locations=filesystem:src/main/resources/dev-db/migration,filesystem:src/main/resources/db/migration
public class SortPageTest
{
	private static final int TEST_YEAR = 1801;

	@Inject
	GetSortedMoviesAction getSortedMoviesAction;

	@Test
	void shouldNotContainDuplicates()
	{
		// given
		int page = 0;
		boolean desc = true;
		DefaultPage mockedConfig = () -> 30;
		Set<Long> seenIds = new java.util.HashSet<>();

		// when
		while (true)
		{
			List<MoviePreview> currentPage = getSortedMoviesAction.previewsByYear(page, desc, mockedConfig);
			if (currentPage.isEmpty())
			{
				break;
			}

			for (MoviePreview movie : currentPage)
			{
				if (seenIds.contains(movie.getId()))
				{
					fail("Duplicate found: " + movie.getId() + " - " + movie.getTitle());
				}
				seenIds.add(movie.getId());
			}
			page++;
		}
	}

	@Test
	@TestTransaction
	void sortsTitlesAlphabeticallyWithinAYearInBothDirections()
	{
		for (String name : List.of("Beta", "Gamma", "Alpha"))
		{
			new MovieEntity(TEST_YEAR, name, "1A", "", "BD").persist();
		}

		assertEquals(List.of("Alpha", "Beta", "Gamma"), titlesOfTestYear(true));
		assertEquals(List.of("Alpha", "Beta", "Gamma"), titlesOfTestYear(false));
	}

	private List<String> titlesOfTestYear(boolean desc)
	{
		return getSortedMoviesAction.runByYear(0, desc, () -> Integer.MAX_VALUE).stream()
			.filter(movie -> movie.year == TEST_YEAR)
			.map(movie -> movie.name)
			.toList();
	}
}
