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
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@QuarkusTest
@TestSecurity(user = "admin", roles = "movie_admins@sso.mymiggi.de")
class AddMovieActionTest
{
	@Inject
	AddMovieAction addMovieAction;

	@InjectMock
	MetaDataService metaDataService;

	@InjectMock
	PosterStorage posterStorage;

	@InjectMock
	PosterDownloader posterDownloader;

	@Test
	@Transactional
	void keepsExternalIdWhenEnrichmentFails()
	{
		// given
		when(metaDataService.getMetaDataById(any())).thenReturn(Optional.empty());
		DetailedMovie movie = new DetailedMovie();
		movie.setTitle("Enrichment Down Movie");
		movie.setType("BD");
		movie.setYear(2019);
		movie.setExternalId("tt1833116");

		// when
		DetailedMovie result = addMovieAction.run(movie);

		// then
		assertNotEquals(0, result.getId());
		assertEquals("tt1833116", result.getExternalId());
		MovieEntity saved = MovieEntity.findById(result.getId());
		MovieMetaData metaData = MovieMetaData.<MovieMetaData>find("movieEntity", saved).firstResult();
		assertEquals("tt1833116", metaData.getImdbId());

		QuarkusTransaction.setRollbackOnly();
	}

	@Test
	@Transactional
	void addsMovieWithoutMetadataWhenAutoDetectFindsNothing()
	{
		// given
		when(metaDataService.getMetaData(any())).thenReturn(Optional.empty());
		DetailedMovie movie = new DetailedMovie();
		movie.setTitle("Nobody Knows This Movie");
		movie.setType("BD");
		movie.setYear(2019);

		// when
		DetailedMovie result = addMovieAction.run(movie);

		// then
		assertNotEquals(0, result.getId());
		assertEquals("Nobody Knows This Movie", result.getTitle());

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
		title.primaryImage.url = "https://image.tmdb.org/t/p/w500/add.jpg";
		when(metaDataService.getMetaDataById("tt1833116")).thenReturn(Optional.of(title));
		when(posterStorage.isEnabled()).thenReturn(true);
		DetailedMovie movie = new DetailedMovie();
		movie.setTitle("Poster Movie");
		movie.setType("BD");
		movie.setYear(2019);
		movie.setExternalId("tt1833116");

		// when
		addMovieAction.run(movie);

		// then
		verify(posterDownloader, timeout(5000)).download(title.primaryImage.url);

		QuarkusTransaction.setRollbackOnly();
	}
}
