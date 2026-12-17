package de.mymiggi.movie.api.entity.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbTvDetails(
	long id,
	String name,
	@JsonProperty("original_name") String originalName,
	@JsonProperty("first_air_date") String firstAirDate,
	@JsonProperty("episode_run_time") List<Integer> episodeRunTime,
	List<TmdbGenre> genres,
	@JsonProperty("vote_average") Double voteAverage,
	@JsonProperty("vote_count") Long voteCount,
	@JsonProperty("poster_path") String posterPath,
	String overview)
{
}
