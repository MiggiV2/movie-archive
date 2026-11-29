package de.mymiggi.movie.api.entity.tmdb;

import java.util.List;

public record TmdbSearchResponse(List<TmdbMovieSummary> results)
{
}
