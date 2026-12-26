package de.mymiggi.movie.api.ui;

import de.mymiggi.movie.api.entity.DetailedMovie;
import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.poster.PosterUrls;
import io.quarkus.qute.TemplateExtension;

import java.util.List;
import java.util.stream.Stream;

/**
 * Qute template extensions for movie view models, e.g. {@code {movie.runtimeMinutes}} or
 * {@code {movie.posterThumb}}.
 */
@TemplateExtension
public class MovieTemplateExtensions
{
	/** Fallback poster shipped with the UI, shown when a movie has no image. */
	private static final String DEFAULT_POSTER = "/img/default-poster.webp";

	private static final List<String> TYPES = List.of("BD", "4K BD");

	private static final List<String> SHELVES = List.of(
		"1A", "1B", "1C", "1D",
		"2A", "2B", "2C", "2D",
		"3A", "3B", "3C", "3D",
		"4A", "4B", "4C", "4D",
		"Show-Room");

	public static List<String> typeOptions(DetailedMovie movie)
	{
		return withStoredValue(TYPES, movie.getType());
	}

	public static List<String> shelfOptions(DetailedMovie movie)
	{
		return withStoredValue(SHELVES, movie.getBlock());
	}

	/** Keeps a legacy value selectable, otherwise saving the form would silently replace it. */
	private static List<String> withStoredValue(List<String> options, String stored)
	{
		if (stored == null || stored.isBlank() || options.contains(stored))
		{
			return options;
		}
		return Stream.concat(options.stream(), Stream.of(stored)).toList();
	}

	/** Runtime is stored in seconds; render it in whole minutes. */
	public static int runtimeMinutes(DetailedMovie movie)
	{
		return movie.getRuntime() / 60;
	}

	public static String posterThumb(MoviePreview movie)
	{
		return hasImage(movie.getImage()) ? PosterUrls.local(movie.getId()) : DEFAULT_POSTER;
	}

	public static String posterFull(DetailedMovie movie)
	{
		return hasImage(movie.getImage()) ? PosterUrls.local(movie.getId()) : DEFAULT_POSTER;
	}

	private static boolean hasImage(String image)
	{
		return image != null && !image.isBlank();
	}
}
