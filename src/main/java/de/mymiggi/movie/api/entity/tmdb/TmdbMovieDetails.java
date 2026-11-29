package de.mymiggi.movie.api.entity.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbMovieDetails(
	long id,
	@JsonProperty("imdb_id") String imdbId,
	String title,
	@JsonProperty("original_title") String originalTitle,
	@JsonProperty("release_date") String releaseDate,
	Integer runtime,
	List<TmdbGenre> genres,
	@JsonProperty("vote_average") Double voteAverage,
	@JsonProperty("vote_count") Long voteCount,
	@JsonProperty("poster_path") String posterPath,
	String overview)
{
}
