package de.mymiggi.movie.api.actions.admin;

import de.mymiggi.movie.api.actions.auditlog.AbstractAuditLogAction;
import de.mymiggi.movie.api.actions.auditlog.SaveAuditLogAction;
import de.mymiggi.movie.api.entity.AuditLogType;
import de.mymiggi.movie.api.entity.DetailedMovie;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import de.mymiggi.movie.api.entity.metadata.Title;
import de.mymiggi.movie.api.poster.PosterReferenced;
import de.mymiggi.movie.api.service.MetaDataService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@ApplicationScoped
public class AddMovieAction extends AbstractAuditLogAction
{
	private static final Logger log = LoggerFactory.getLogger(AddMovieAction.class);
	@Inject
	SecurityIdentity identity;

	@Inject
	MetaDataService metaDataService;

	@Inject
	Event<PosterReferenced> posterReferenced;

	public DetailedMovie run(DetailedMovie detailedMovie)
	{
		if (detailedMovie == null)
		{
			throw new BadRequestException("You need an object!");
		}
		MovieEntity movieEntity = toMovieEntity(detailedMovie);
		if (!checkMovie(movieEntity))
		{
			throw new BadRequestException("You object needs: String name, String type, int year!");
		}
		String firstLetter = String.valueOf(movieEntity.name.charAt(0));
		movieEntity.uuid = firstLetter + MovieEntity.startWith(firstLetter).size();
		movieEntity.persist();
		MovieMetaData movieMetaData = fetchMetaData(detailedMovie, movieEntity).orElseGet(() -> placeholder(detailedMovie.getExternalId()));
		if (movieMetaData.getImdbId() != null)
		{
			movieMetaData.setMovieEntity(movieEntity);
			movieMetaData.persist();
			archivePoster(movieMetaData);
		}
		new SaveAuditLogAction().run(identity.getPrincipal().getName(), this, String.format("Added movie '%s'", movieEntity.name), movieEntity);
		return new DetailedMovie(movieEntity, movieMetaData);
	}

	private void archivePoster(MovieMetaData metaData)
	{
		if (metaData.getPrimaryImage() != null)
		{
			posterReferenced.fireAsync(new PosterReferenced(metaData.getPrimaryImage()));
		}
	}

	private static MovieMetaData placeholder(String externalId)
	{
		MovieMetaData metaData = new MovieMetaData();
		metaData.setImdbId(externalId == null || externalId.isBlank() ? null : externalId);
		return metaData;
	}

	private boolean checkMovie(MovieEntity movieEntity)
	{
		return movieEntity.name != null && movieEntity.type != null && movieEntity.year != 0;
	}

	private MovieEntity toMovieEntity(DetailedMovie detailedMovie)
	{
		return new MovieEntity(detailedMovie.getYear(), detailedMovie.getTitle(), detailedMovie.getBlock(), detailedMovie.getWikiUrl(), detailedMovie.getType());
	}

	private Optional<MovieMetaData> fetchMetaData(DetailedMovie detailedMovie, MovieEntity movieEntity)
	{
		if (detailedMovie.getExternalId() == null || detailedMovie.getExternalId().isBlank())
		{
			return metaDataService.getMetaData(movieEntity);
		}
		log.info("Fetching meta data for movie '{}'", detailedMovie.getExternalId());
		Optional<Title> title = metaDataService.getMetaDataById(detailedMovie.getExternalId());
		return title.map(MovieMetaData::new);
	}

	@Override
	public AuditLogType getLogType()
	{
		return AuditLogType.ADD;
	}
}
