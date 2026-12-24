package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.metadata.PrimaryImage;
import de.mymiggi.movie.api.entity.metadata.Rating;
import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.entity.tmdb.TmdbGenre;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieDetails;
import de.mymiggi.movie.api.entity.tmdb.TmdbTvDetails;

import java.util.List;
import java.util.Map;

public final class TmdbTitleMapper
{
	private static final String POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500";

	private static final Map<String, List<String>> ARCHIVE_GENRES_BY_TMDB_NAME = Map.of(
		"Science Fiction", List.of("Sci-Fi"),
		"Sci-Fi & Fantasy", List.of("Sci-Fi", "Fantasy"),
		"Action & Adventure", List.of("Action", "Adventure"));

	private TmdbTitleMapper()
	{
	}

	public static Title toTitle(TmdbMovieDetails details)
	{
		Title title = new Title();
		title.id = details.imdbId();
		title.type = "movie";
		title.primaryTitle = details.title();
		title.originalTitle = details.originalTitle();
		title.startYear = releaseYear(details.releaseDate());
		title.runtimeSeconds = details.runtime() == null ? 0 : details.runtime() * 60;
		title.genres = archiveGenres(details.genres());
		title.rating = rating(details.voteAverage(), details.voteCount());
		title.primaryImage = poster(details.posterPath());
		title.plot = details.overview();
		return title;
	}

	public static Title toTitle(TmdbTvDetails details, String imdbId)
	{
		Title title = new Title();
		title.id = imdbId;
		title.type = "tvSeries";
		title.primaryTitle = details.name();
		title.originalTitle = details.originalName();
		title.startYear = releaseYear(details.firstAirDate());
		title.runtimeSeconds = episodeRuntimeSeconds(details.episodeRunTime());
		title.genres = archiveGenres(details.genres());
		title.rating = rating(details.voteAverage(), details.voteCount());
		title.primaryImage = poster(details.posterPath());
		title.plot = details.overview();
		return title;
	}

	private static List<String> archiveGenres(List<TmdbGenre> tmdbGenres)
	{
		if (tmdbGenres == null)
		{
			return List.of();
		}
		return tmdbGenres.stream()
			.map(TmdbGenre::name)
			.flatMap(name -> ARCHIVE_GENRES_BY_TMDB_NAME.getOrDefault(name, List.of(name)).stream())
			.distinct()
			.toList();
	}

	private static int episodeRuntimeSeconds(List<Integer> episodeRunTime)
	{
		if (episodeRunTime == null || episodeRunTime.isEmpty() || episodeRunTime.getFirst() == null)
		{
			return 0;
		}
		return episodeRunTime.getFirst() * 60;
	}

	private static int releaseYear(String releaseDate)
	{
		if (releaseDate == null || releaseDate.length() < 4)
		{
			return 0;
		}
		return Integer.parseInt(releaseDate.substring(0, 4));
	}

	private static Rating rating(Double voteAverage, Long voteCount)
	{
		Rating rating = new Rating();
		rating.aggregateRating = voteAverage == null ? 0 : voteAverage;
		rating.voteCount = voteCount == null ? 0 : voteCount;
		return rating;
	}

	private static PrimaryImage poster(String posterPath)
	{
		if (posterPath == null || posterPath.isBlank())
		{
			return null;
		}
		PrimaryImage image = new PrimaryImage();
		image.url = POSTER_BASE_URL + posterPath;
		return image;
	}
}
