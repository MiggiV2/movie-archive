package de.mymiggi.movie.api.actions.user;

import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.entity.config.DefaultPage;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import de.mymiggi.movie.api.entity.db.MovieMetaData;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class GetMoviesAction
{
	public static List<MoviePreview> enrichMovies(List<MovieEntity> movies)
	{
		if (movies.isEmpty())
		{
			return List.of();
		}
		Map<Long, MovieMetaData> metaDataByMovieId = MovieMetaData.<MovieMetaData>list("movieEntity in ?1", movies).stream()
			.collect(Collectors.toMap(m -> m.getMovieEntity().id, Function.identity(), (first, second) -> first));
		return movies.stream()
			.map(movie -> new MoviePreview(movie, Optional.ofNullable(metaDataByMovieId.get(movie.id))))
			.toList();
	}

	public List<MovieEntity> run(int page, DefaultPage defaultPage)
	{
		PanacheQuery<MovieEntity> movieArchive = MovieEntity.findAll();
		movieArchive.page(Page.ofSize(defaultPage.Size()));
		if (movieArchive.pageCount() <= page || page < 0)
		{
			return new ArrayList<>();
		}
		return movieArchive.page(page, defaultPage.Size()).list();
	}
}
