package de.mymiggi.movie.api.poster;

import de.mymiggi.movie.api.entity.db.MovieMetaData;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import java.net.URI;

@Path("ui/movies/{id}/poster")
public class PosterResource
{
	private static final String CACHE_ONE_DAY = "private, max-age=86400";

	@Inject
	PosterArchive archive;

	@GET
	public Response poster(@PathParam("id") long movieId)
	{
		String imageUrl = MovieMetaData.<MovieMetaData>find("movieEntity.id", movieId)
			.firstResultOptional()
			.map(MovieMetaData::getPrimaryImage)
			.filter(image -> !image.isBlank())
			.orElseThrow(NotFoundException::new);
		return archive.load(imageUrl)
			.map(PosterResource::image)
			.orElseGet(() -> redirect(imageUrl));
	}

	private static Response image(Poster poster)
	{
		return Response.ok(poster.content(), poster.contentType())
			.header(HttpHeaders.CACHE_CONTROL, CACHE_ONE_DAY)
			.header("X-Content-Type-Options", "nosniff")
			.build();
	}

	private static Response redirect(String imageUrl)
	{
		return Response.temporaryRedirect(URI.create(PosterUrls.upstream(imageUrl)))
			.header(HttpHeaders.CACHE_CONTROL, "no-store")
			.build();
	}
}
