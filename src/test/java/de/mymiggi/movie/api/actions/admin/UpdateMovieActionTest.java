package de.mymiggi.movie.api.actions.admin;

import de.mymiggi.movie.api.entity.DetailedMovie;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import de.mymiggi.movie.api.entity.metadata.PrimaryImage;
import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.poster.PosterDownloader;
import de.mymiggi.movie.api.poster.PosterStorage;
import de.mymiggi.movie.api.service.MetaDataService;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@QuarkusTest
class UpdateMovieActionTest
{
	@Inject
	UpdateMovieAction updateMovieAction;

	@InjectMock
	MetaDataService metaDataService;

	@InjectMock
	PosterStorage posterStorage;

	@InjectMock
	PosterDownloader posterDownloader;

	@Test
	void testUpdateNull()
	{
		assertThrows(BadRequestException.class, () -> updateMovieAction.run(null));
	}

	@Test
	void testUpdateInvalid()
	{
		DetailedMovie movie = new DetailedMovie();
		assertThrows(BadRequestException.class, () -> updateMovieAction.run(movie));
	}

	@Test
	void testUpdateNotFound()
	{
		DetailedMovie movie = new DetailedMovie();
		movie.setId(999999L);
		movie.setTitle("Title");
		movie.setType("Type");
		movie.setYear(2023);
		
		assertThrows(NotFoundException.class, () -> updateMovieAction.run(movie));
	}

	@Test
	@Transactional
	void testUpdateSuccess()
	{
		// 278 is Oppenheimer from test data
		MovieEntity entity = MovieEntity.findById(278L);
		assertNotNull(entity);
		
		DetailedMovie update = new DetailedMovie(entity, new MovieMetaData());
		update.setTitle("Oppenheimer Updated");
		update.setWikiUrl("https://new.url");
		update.setBlock("Block Z");
		update.setYear(2024);
		update.setOriginalName("Oppenheimer Orig");
		
		DetailedMovie result = updateMovieAction.run(update);
		
		assertEquals("Oppenheimer Updated", result.getTitle());
		assertEquals("https://new.url", result.getWikiUrl());
		assertEquals("Block Z", result.getBlock());
		assertEquals(2024, result.getYear());
		assertEquals("Oppenheimer Orig", result.getOriginalName());
		
		QuarkusTransaction.setRollbackOnly();
	}

	@Test
	@Transactional
	void testUpdateEnrichesPlaceholderMetadataWithSameExternalId()
	{
		// given
		MovieEntity entity = new MovieEntity(2019, "Placeholder Movie", null, null, "BD");
		entity.persist();
		MovieMetaData placeholder = new MovieMetaData();
		placeholder.setImdbId("tt1833116");
		placeholder.setMovieEntity(entity);
		placeholder.persist();
		Title title = new Title();
		title.id = "tt1833116";
		title.startYear = 2019;
		title.runtimeSeconds = 6780;
		title.genres = List.of("Thriller");
		when(metaDataService.getMetaDataById("tt1833116")).thenReturn(Optional.of(title));
		DetailedMovie update = new DetailedMovie(entity, new MovieMetaData());
		update.setExternalId("tt1833116");

		// when
		DetailedMovie result = updateMovieAction.run(update);

		// then
		assertEquals("tt1833116", result.getExternalId());
		assertEquals(List.of("Thriller"), result.getGenres());
		assertEquals(6780, result.getRuntime());

		QuarkusTransaction.setRollbackOnly();
	}

	@Test
	@Transactional
	void testUpdateKeepsExternalIdWhenEnrichmentFails()
	{
		// given
		MovieEntity entity = new MovieEntity(2020, "Unenriched Movie", null, null, "BD");
		entity.persist();
		when(metaDataService.getMetaDataById(any())).thenReturn(Optional.empty());
		DetailedMovie update = new DetailedMovie(entity, new MovieMetaData());
		update.setExternalId("tt9894470");

		// when
		DetailedMovie result = updateMovieAction.run(update);

		// then
		assertEquals("tt9894470", result.getExternalId());
		MovieMetaData stored = MovieMetaData.<MovieMetaData>find("movieEntity", entity).firstResult();
		assertEquals("tt9894470", stored.getImdbId());

		QuarkusTransaction.setRollbackOnly();
	}

	@Test
	@Transactional
	void archivesThePosterOfTheFetchedMetadata()
	{
		// given
		Title title = new Title();
		title.id = "tt1833116";
		title.primaryImage = new PrimaryImage();
		title.primaryImage.url = "https://image.tmdb.org/t/p/w500/upd.jpg";
		when(metaDataService.getMetaDataById("tt1833116")).thenReturn(Optional.of(title));
		when(posterStorage.isEnabled()).thenReturn(true);
		MovieEntity entity = new MovieEntity(2019, "Poster Movie", null, null, "BD");
		entity.persist();
		DetailedMovie update = new DetailedMovie(entity, new MovieMetaData());
		update.setExternalId("tt1833116");

		// when
		updateMovieAction.run(update);

		// then
		verify(posterDownloader, timeout(5000)).download(title.primaryImage.url);

		QuarkusTransaction.setRollbackOnly();
	}
}
