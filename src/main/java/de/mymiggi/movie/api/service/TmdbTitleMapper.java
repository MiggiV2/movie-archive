package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.metadata.PrimaryImage;
import de.mymiggi.movie.api.entity.metadata.Rating;
import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.entity.tmdb.TmdbGenre;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieDetails;

import java.util.List;

public final class TmdbTitleMapper
{
	private static final String POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500";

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
		title.genres = details.genres() == null ? List.of() : details.genres().stream().map(TmdbGenre::name).toList();
		title.rating = rating(details);
		title.primaryImage = poster(details.posterPath());
		title.plot = details.overview();
		return title;
	}

	private static int releaseYear(String releaseDate)
	{
		if (releaseDate == null || releaseDate.length() < 4)
		{
			return 0;
		}
		return Integer.parseInt(releaseDate.substring(0, 4));
	}

	private static Rating rating(TmdbMovieDetails details)
	{
		Rating rating = new Rating();
		rating.aggregateRating = details.voteAverage() == null ? 0 : details.voteAverage();
		rating.voteCount = details.voteCount() == null ? 0 : details.voteCount();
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
