package de.mymiggi.movie.api.actions.user;

import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.entity.config.DefaultPage;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class PreviewQueryCountTest
{
	private static final DefaultPage PAGE_OF_THIRTY = () -> 30;

	@Inject
	GetSortedMoviesAction getSortedMoviesAction;
	@Inject
	SessionFactory sessionFactory;

	@Test
	@TestTransaction
	void shouldLoadPreviewPageWithConstantNumberOfQueries()
	{
		// given
		Statistics statistics = sessionFactory.getStatistics();
		statistics.clear();

		// when
		List<MoviePreview> previews = getSortedMoviesAction.previewsByName(1, false, PAGE_OF_THIRTY);

		// then
		assertEquals(30, previews.size());
		long statements = statistics.getPrepareStatementCount();
		assertTrue(statements <= 2, "expected at most 2 SQL statements but was " + statements);
	}

	@Test
	@TestTransaction
	void shouldAttachEachMoviesOwnImage()
	{
		// when
		List<MoviePreview> previews = getSortedMoviesAction.previewsByName(0, false, PAGE_OF_THIRTY);

		// then
		for (MoviePreview preview : previews)
		{
			String expected = MovieMetaData.<MovieMetaData>find("movieEntity.id", preview.getId())
				.firstResultOptional()
				.map(MovieMetaData::getPrimaryImage)
				.orElse(null);
			assertEquals(expected, preview.getImage(), "image of movie " + preview.getId());
		}
	}
}
