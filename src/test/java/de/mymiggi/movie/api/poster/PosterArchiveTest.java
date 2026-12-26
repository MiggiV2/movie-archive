package de.mymiggi.movie.api.poster;

import de.mymiggi.movie.api.entity.db.MovieMetaData;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@QuarkusTest
class PosterArchiveTest
{
	private static final String IMAGE = "https://image.tmdb.org/t/p/w500/archive-test.jpg";
	private static final Poster POSTER = new Poster(new byte[] { 1 }, "image/jpeg");

	@Inject
	PosterArchive archive;

	@Inject
	Event<PosterReferenced> posterReferenced;

	@InjectMock
	PosterStorage storage;

	@InjectMock
	PosterDownloader downloader;

	@BeforeEach
	void setup()
	{
		when(storage.isEnabled()).thenReturn(true);
		when(storage.find(any())).thenReturn(Optional.empty());
		when(downloader.download(any())).thenReturn(Optional.of(POSTER));
	}

	@Test
	void archives_referenced_posters_in_the_background()
	{
		posterReferenced.fireAsync(new PosterReferenced(IMAGE));

		verify(storage, timeout(5000)).save(PosterUrls.key(IMAGE), POSTER);
	}

	@Test
	void backfill_downloads_only_missing_posters()
	{
		List<String> images = MovieMetaData.<MovieMetaData>listAll().stream()
			.map(MovieMetaData::getPrimaryImage)
			.filter(image -> image != null && !image.isBlank())
			.distinct()
			.toList();
		String missing = images.getFirst();
		Set<String> archived = new HashSet<>(images.stream().map(PosterUrls::key).toList());
		archived.remove(PosterUrls.key(missing));
		when(storage.keys()).thenReturn(archived);

		assertEquals(1, archive.backfill());
		verify(storage).save(PosterUrls.key(missing), POSTER);
	}

	@Test
	void backfill_does_nothing_without_a_bucket()
	{
		when(storage.isEnabled()).thenReturn(false);

		assertEquals(0, archive.backfill());
		verify(downloader, never()).download(any());
	}
}
