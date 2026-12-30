package de.mymiggi.movie.api.actions.user;

import de.mymiggi.movie.api.entity.MoviePreview;
import de.mymiggi.movie.api.entity.db.MovieEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;

import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class SearchAction
{
	private static final String CONTAINS_QUERY_BEST_MATCH_FIRST = """
		name ILIKE ?1
		ORDER BY CASE WHEN name ILIKE ?2 THEN 0 WHEN name ILIKE ?3 THEN 1 ELSE 2 END, name
		""";

	public List<MoviePreview> run(String query)
	{
		if (query == null || query.isBlank())
		{
			throw new BadRequestException("You need a search query!");
		}
		return GetMoviesAction.enrichMovies(search(query));
	}

	private List<MovieEntity> search(String query)
	{
		List<MovieEntity> results = MovieEntity.find(CONTAINS_QUERY_BEST_MATCH_FIRST,
			"%" + query + "%", query + "%", "% " + query + "%").list();
		if (!results.isEmpty())
		{
			return results;
		}
		return findMoviesContainingWords(query);
	}

	private List<MovieEntity> findMoviesContainingWords(String query)
	{
		String[] words = query.split("\\s+");
		StringBuilder sb = new StringBuilder();

		for (int i = 0; i < words.length; i++)
		{
			if (i > 0)
			{
				sb.append(" AND ");
			}

			sb.append("name ILIKE ?").append(i + 1);
		}

		String sqlQuery = sb.toString();
		Object[] args = Arrays.stream(words)
			.map(w -> "%" + w.toLowerCase() + "%")
			.toArray();
		return MovieEntity.find(sqlQuery, args).list();
	}
}