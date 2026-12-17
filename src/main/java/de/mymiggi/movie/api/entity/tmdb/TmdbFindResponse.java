package de.mymiggi.movie.api.entity.tmdb;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbFindResponse(
	@JsonProperty("movie_results") List<TmdbMovieSummary> movieResults,
	@JsonProperty("tv_results") List<TmdbMovieSummary> tvResults)
{
}
