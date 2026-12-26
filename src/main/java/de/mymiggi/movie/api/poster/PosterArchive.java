package de.mymiggi.movie.api.poster;

import de.mymiggi.movie.api.entity.db.MovieMetaData;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.ObservesAsync;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class PosterArchive
{
	private static final Logger log = LoggerFactory.getLogger(PosterArchive.class);

	@Inject
	PosterStorage storage;

	@Inject
	PosterDownloader downloader;

	@ConfigProperty(name = "de.mymiggi.posters.backfill")
	boolean backfillOnStart;

	/** The archived poster, fetched from upstream first if needed. Empty means: use the upstream image. */
	public Optional<Poster> load(String imageUrl)
	{
		if (!storage.isEnabled())
		{
			return Optional.empty();
		}
		String key = PosterUrls.key(imageUrl);
		try
		{
			Optional<Poster> archived = storage.find(key);
			if (archived.isPresent())
			{
				return archived;
			}
		}
		catch (RuntimeException e)
		{
			log.warn("Poster storage is unavailable: {}", e.toString());
			return Optional.empty();
		}
		return fetch(key, imageUrl);
	}

	void onPosterReferenced(@ObservesAsync PosterReferenced event)
	{
		load(event.imageUrl());
	}

	void onStart(@Observes StartupEvent event)
	{
		if (backfillOnStart && storage.isEnabled())
		{
			Thread.ofVirtual().name("poster-backfill").start(this::backfillSafely);
		}
	}

	public int backfill()
	{
		if (!storage.isEnabled())
		{
			return 0;
		}
		Set<String> archived = storage.keys();
		List<String> missing = referencedImages().stream()
			.filter(image -> !archived.contains(PosterUrls.key(image)))
			.toList();
		int saved = 0;
		for (String image : missing)
		{
			if (fetch(PosterUrls.key(image), image).isPresent())
			{
				saved++;
			}
		}
		log.info("Poster backfill fetched {} of {} missing posters", saved, missing.size());
		return saved;
	}

	private void backfillSafely()
	{
		try
		{
			backfill();
		}
		catch (RuntimeException e)
		{
			log.warn("Poster backfill failed, it runs again on the next start", e);
		}
	}

	private Optional<Poster> fetch(String key, String imageUrl)
	{
		Optional<Poster> poster = downloader.download(PosterUrls.upstream(imageUrl));
		poster.ifPresent(found -> save(key, found));
		return poster;
	}

	private void save(String key, Poster poster)
	{
		try
		{
			storage.save(key, poster);
		}
		catch (RuntimeException e)
		{
			log.warn("Failed to archive poster {}: {}", key, e.toString());
		}
	}

	private static List<String> referencedImages()
	{
		return QuarkusTransaction.requiringNew().call(() -> MovieMetaData.<MovieMetaData>listAll().stream()
			.map(MovieMetaData::getPrimaryImage)
			.filter(image -> image != null && !image.isBlank())
			.distinct()
			.toList());
	}
}
