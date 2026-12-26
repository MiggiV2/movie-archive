package de.mymiggi.movie.api.actions.admin;

import de.mymiggi.movie.api.actions.auditlog.AbstractAuditLogAction;
import de.mymiggi.movie.api.actions.auditlog.SaveAuditLogAction;
import de.mymiggi.movie.api.entity.AuditLogType;
import de.mymiggi.movie.api.entity.DetailedMovie;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import de.mymiggi.movie.api.poster.PosterReferenced;
import de.mymiggi.movie.api.service.MetaDataService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.Objects;
import java.util.Optional;

@ApplicationScoped
public class UpdateMovieAction extends AbstractAuditLogAction
{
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
		if (!checkMovie(detailedMovie))
		{
			throw new BadRequestException("You object needs: String name, String type, int year!");
		}
		Optional<MovieEntity> dbEntity = MovieEntity.findByIdOptional(detailedMovie.getId());
		if (dbEntity.isEmpty())
		{
			throw new NotFoundException("I can't find your movie by id " + detailedMovie.getId());
		}
		MovieEntity savedEntity = dbEntity.get();
		String message = getUpdateMessage(savedEntity, detailedMovie);
		update(savedEntity, detailedMovie);
		savedEntity.persist();
		MovieMetaData metaData = updateMetadata(detailedMovie, savedEntity);
		new SaveAuditLogAction().run(identity.getPrincipal().getName(), this, message, savedEntity);
		return new DetailedMovie(savedEntity, metaData);
	}

	private MovieMetaData updateMetadata(DetailedMovie detailedMovie, MovieEntity movieEntity)
	{
		Optional<MovieMetaData> meta = MovieMetaData.find("movieEntity", movieEntity).firstResultOptional();
		String externalId = detailedMovie.getExternalId();
		if (externalId == null || externalId.isBlank())
		{
			return meta.orElseGet(MovieMetaData::new);
		}
		if (meta.isPresent())
		{
			MovieMetaData movieMetaData = meta.get();
			if (Objects.equals(movieMetaData.getImdbId(), externalId) && isEnriched(movieMetaData))
			{
				return movieMetaData;
			}
			movieMetaData.delete();
			MovieMetaData.flush();
		}
		return persistNewData(externalId, movieEntity);
	}

	private static boolean isEnriched(MovieMetaData metaData)
	{
		return metaData.getGenres() != null || metaData.getPrimaryImage() != null;
	}

	private MovieMetaData persistNewData(String externalId, MovieEntity movieEntity)
	{
		MovieMetaData fetchData = metaDataService.getMetaDataById(externalId)
			.map(MovieMetaData::new)
			.orElseGet(MovieMetaData::new);
		fetchData.setImdbId(externalId);
		fetchData.setMovieEntity(movieEntity);
		fetchData.persist();
		if (fetchData.getPrimaryImage() != null)
		{
			posterReferenced.fireAsync(new PosterReferenced(fetchData.getPrimaryImage()));
		}
		return fetchData;
	}

	private String getUpdateMessage(MovieEntity entityOld, DetailedMovie entityNew)
	{
		if (!Objects.equals(entityOld.name, entityNew.getTitle()))
		{
			return String.format("Updated movie name from '%s' to '%s'", entityOld.name, entityNew.getTitle());
		}
		if (!Objects.equals(entityOld.wikiUrl, entityNew.getWikiUrl()))
		{
			return String.format("Updated movie wiki-url from '%s' to '%s'", entityOld.wikiUrl, entityNew.getWikiUrl());
		}
		if (!Objects.equals(entityOld.block, entityNew.getBlock()))
		{
			return String.format("Updated movie block from '%s' to '%s'", entityOld.block, entityNew.getBlock());
		}
		if (entityOld.year != entityNew.getYear())
		{
			return String.format("Updated movie year from '%s' to '%s'", entityOld.year, entityNew.getYear());
		}
		if (!Objects.equals(entityOld.originalName, entityNew.getOriginalName()))
		{
			return String.format("Updated movie originalName from '%s' to '%s'", entityOld.originalName, entityNew.getOriginalName());
		}
		return String.format("Updated movie '%s'", entityNew.getOriginalName());
	}

	private void update(MovieEntity entityOld, DetailedMovie entityNew)
	{
		entityOld.block = entityNew.getBlock();
		entityOld.name = entityNew.getTitle();
		entityOld.type = entityNew.getType();
		entityOld.wikiUrl = entityNew.getWikiUrl();
		entityOld.year = entityNew.getYear();
		entityOld.originalName = entityNew.getOriginalName();
	}

	private boolean checkMovie(DetailedMovie movieEntity)
	{
		return movieEntity.getTitle() != null && movieEntity.getType() != null && movieEntity.getYear() != 0 && movieEntity.getId() != 0;
	}

	@Override
	public AuditLogType getLogType()
	{
		return AuditLogType.UPDATE;
	}
}
