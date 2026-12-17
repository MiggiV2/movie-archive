package de.mymiggi.movie.api.service;

import de.mymiggi.movie.api.entity.tmdb.TmdbFindResponse;
import de.mymiggi.movie.api.entity.tmdb.TmdbMovieDetails;
import de.mymiggi.movie.api.entity.tmdb.TmdbSearchResponse;
import de.mymiggi.movie.api.entity.tmdb.TmdbTvDetails;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "tmdb")
@ClientHeaderParam(name = "Authorization", value = "{bearerToken}")
public interface TmdbClient
{
	@GET
	@Path("find/{externalId}")
	TmdbFindResponse find(@PathParam("externalId") String externalId, @QueryParam("external_source") String externalSource);

	@GET
	@Path("search/movie")
	TmdbSearchResponse searchMovie(@QueryParam("query") String query, @QueryParam("year") Integer year, @QueryParam("language") String language);

	@GET
	@Path("movie/{id}")
	TmdbMovieDetails movie(@PathParam("id") long id, @QueryParam("language") String language);

	@GET
	@Path("tv/{id}")
	TmdbTvDetails tv(@PathParam("id") long id, @QueryParam("language") String language);

	default String bearerToken()
	{
		return "Bearer " + ConfigProvider.getConfig().getOptionalValue("de.mymiggi.tmdb.api-token", String.class).orElse("");
	}
}
