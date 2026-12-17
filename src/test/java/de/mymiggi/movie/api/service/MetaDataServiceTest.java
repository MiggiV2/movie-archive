package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import de.mymiggi.movie.api.entity.metadata.Title;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class MetaDataServiceTest
{
	@Inject
	MetaDataService metaDataService;

	@Test
	void searchMovie()
	{
		// Arrival - 2016
		MovieEntity movieEntity = MovieEntity.findById(36L);
		assertNotNull(movieEntity);
		assertEquals("Arrival", movieEntity.name);
		Optional<MovieMetaData> metaData = metaDataService.getMetaData(movieEntity);

		assertTrue(metaData.isPresent());
		MovieMetaData movieMetaData = metaData.get();
		assertEquals(MockTmdbClient.MOCK_IMDB_ID, movieMetaData.getImdbId());
		assertEquals(36L, movieMetaData.getMovieEntity().id);
	}

	@Test
	void searchMovieReturnsEmptyWhenMetadataProviderFails()
	{
		MovieEntity movieEntity = new MovieEntity(2020, MockTmdbClient.FAILING_QUERY, null, null, "BD");

		Optional<MovieMetaData> metaData = metaDataService.getMetaData(movieEntity);

		assertTrue(metaData.isEmpty());
	}

	@Test
	void getMetaDataByIdResolvesImdbIdViaTmdb()
	{
		Optional<Title> title = metaDataService.getMetaDataById("tt1833116");

		assertTrue(title.isPresent());
		assertEquals(MockTmdbClient.MOCK_IMDB_ID, title.get().id);
		assertEquals("https://image.tmdb.org/t/p/w500" + MockTmdbClient.MOCK_POSTER_PATH, title.get().primaryImage.url);
	}

	@Test
	void getMetaDataByIdFallsBackToTvSeries()
	{
		Optional<Title> title = metaDataService.getMetaDataById(MockTmdbClient.MOCK_TV_IMDB_ID);

		assertTrue(title.isPresent());
		assertEquals(MockTmdbClient.MOCK_TV_IMDB_ID, title.get().id);
		assertEquals("Mock Series", title.get().primaryTitle);
		assertEquals("https://image.tmdb.org/t/p/w500" + MockTmdbClient.MOCK_TV_POSTER_PATH, title.get().primaryImage.url);
	}

	@Test
	void getMetaDataByIdReturnsEmptyForUnknownImdbId()
	{
		assertTrue(metaDataService.getMetaDataById(MockTmdbClient.UNKNOWN_IMDB_ID).isEmpty());
	}

	@Test
	@Transactional
	void persistMetaData()
	{
		// 300 Rise Of The Empire
		MovieEntity movieEntity = MovieEntity.findById(9L);
		assertNotNull(movieEntity);

		// Remove existing metadata to avoid unique constraint violation
		MovieMetaData.delete("movieEntity", movieEntity);

		// Fetch meta data
		Optional<MovieMetaData> metaData = metaDataService.getMetaData(movieEntity);
		assertTrue(metaData.isPresent());

		// Check persistence
		long countBefore = MovieMetaData.count();
		metaData.get().persist();
		long countAfter = MovieMetaData.count();
		assertEquals(countBefore + 1, countAfter);
	}
}
