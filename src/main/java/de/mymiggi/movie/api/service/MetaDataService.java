package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.entity.tmdb.TmdbFindResponse;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieSummary;
import de.mymiggi.movie.api.entity.tmdb.TmdbSearchResponse;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.configuration.ConfigUtils;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MetaDataService
{
	private static final Logger log = LoggerFactory.getLogger(MetaDataService.class);
	private static final String SEARCH_LANGUAGE = "de-DE";
	// English keeps genre names consistent with the IMDb genres already stored in the archive.
	private static final String DETAILS_LANGUAGE = "en-US";
	private static final String IMDB_SOURCE = "imdb_id";

	@RestClient
	TmdbClient tmdbClient;

	@Startup
	void fillMetaData()
	{
		boolean isTest = ConfigUtils.getProfiles().contains("test");
		boolean needFill = MovieMetaData.count() == 0 && MovieEntity.count() > 0 && !isTest;
		if (needFill)
		{
			for (PanacheEntityBase entityBase : MovieEntity.listAll())
			{
				MovieEntity movieEntity = (MovieEntity)entityBase;
				Optional<MovieMetaData> metaData = MovieMetaData.find("movieEntity", movieEntity).firstResultOptional();
				if (metaData.isPresent())
				{
					log.info("Skipping {}", movieEntity.name);
					continue;
				}
				try
				{
					Thread.sleep(1000);
				}
				catch (InterruptedException e)
				{
					throw new RuntimeException(e);
				}
				metaData = getMetaData(movieEntity);
				try
				{
					QuarkusTransaction.begin();
					metaData.ifPresent(m -> m.persist());
					QuarkusTransaction.commit();
				}
				catch (Exception e)
				{
					log.error(e.getMessage());
				}
			}
		}
	}

	public Optional<MovieMetaData> getMetaData(MovieEntity movie)
	{
		try
		{
			return firstMovie(searchByTitle(movie))
				.map(summary -> tmdbClient.movie(summary.id(), DETAILS_LANGUAGE))
				.map(TmdbTitleMapper::toTitle)
				.map(title -> withMovie(new MovieMetaData(title), movie));
		}
		catch (Exception e)
		{
			log.error("Failed to search meta data for movie '{}'", movie.name, e);
			return Optional.empty();
		}
	}

	public Optional<Title> getMetaDataById(String imdbId)
	{
		try
		{
			TmdbFindResponse found = tmdbClient.find(imdbId, IMDB_SOURCE);
			if (found == null)
			{
				return Optional.empty();
			}
			return firstMovie(found.movieResults())
				.map(summary -> tmdbClient.movie(summary.id(), DETAILS_LANGUAGE))
				.map(TmdbTitleMapper::toTitle)
				.or(() -> firstMovie(found.tvResults())
					.map(summary -> tmdbClient.tv(summary.id(), DETAILS_LANGUAGE))
					.map(details -> TmdbTitleMapper.toTitle(details, imdbId)));
		}
		catch (Exception e)
		{
			log.error("Failed to get meta data by id {}", imdbId, e);
			return Optional.empty();
		}
	}

	private List<TmdbMovieSummary> searchByTitle(MovieEntity movie)
	{
		Integer year = movie.year == 0 ? null : movie.year;
		List<TmdbMovieSummary> results = results(tmdbClient.searchMovie(movie.name, year, SEARCH_LANGUAGE));
		if (results.isEmpty() && year != null)
		{
			results = results(tmdbClient.searchMovie(movie.name, null, SEARCH_LANGUAGE));
		}
		return results;
	}

	private static List<TmdbMovieSummary> results(TmdbSearchResponse response)
	{
		return response == null || response.results() == null ? List.of() : response.results();
	}

	private static Optional<TmdbMovieSummary> firstMovie(List<TmdbMovieSummary> movies)
	{
		return movies == null ? Optional.empty() : movies.stream().findFirst();
	}

	private static MovieMetaData withMovie(MovieMetaData metaData, MovieEntity movie)
	{
		metaData.setMovieEntity(movie);
		return metaData;
	}
}
