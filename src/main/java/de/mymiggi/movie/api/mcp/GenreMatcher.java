package de.mymiggi.movie.api.mcp;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

final class GenreMatcher
{
	private static final Map<String, List<String>> SYNONYMS_BY_GENRE = Map.ofEntries(
		Map.entry("Adventure", List.of("Abenteuer")),
		Map.entry("Animation", List.of("Animationsfilm", "Zeichentrick", "Trickfilm")),
		Map.entry("Biography", List.of("Biografie", "Biographie", "Biopic")),
		Map.entry("Comedy", List.of("Komödie", "Komödien")),
		Map.entry("Crime", List.of("Krimi", "Krimis", "Kriminalfilm")),
		Map.entry("Documentary", List.of("Doku", "Dokus", "Dokumentation", "Dokumentarfilm")),
		Map.entry("Drama", List.of("Dramen")),
		Map.entry("Family", List.of("Familie", "Familienfilm")),
		Map.entry("History", List.of("Geschichte", "Historie", "Historienfilm")),
		Map.entry("Horror", List.of("Gruselfilm")),
		Map.entry("Music", List.of("Musik")),
		Map.entry("Musical", List.of("Musicals")),
		Map.entry("Romance", List.of("Liebe", "Liebesfilm", "Romantik", "Romanze")),
		Map.entry("Sci-Fi", List.of("Science Fiction")),
		Map.entry("Short", List.of("Kurzfilm")),
		Map.entry("Sport", List.of("Sports")),
		Map.entry("War", List.of("Krieg", "Kriegsfilm")));

	private static final Map<String, String> GENRE_KEY_BY_SYNONYM_KEY = SYNONYMS_BY_GENRE.entrySet().stream()
		.flatMap(entry -> entry.getValue().stream().map(synonym -> Map.entry(normalize(synonym), normalize(entry.getKey()))))
		.collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));

	private GenreMatcher()
	{
	}

	static List<String> matching(String requestedGenre, List<String> archiveGenres)
	{
		String requestedKey = genreKey(requestedGenre);
		return archiveGenres.stream()
			.filter(Objects::nonNull)
			.filter(archiveGenre -> genreKey(archiveGenre).equals(requestedKey))
			.toList();
	}

	private static String genreKey(String genre)
	{
		String normalized = normalize(genre);
		return GENRE_KEY_BY_SYNONYM_KEY.getOrDefault(normalized, normalized);
	}

	private static String normalize(String genre)
	{
		return Normalizer.normalize(genre, Normalizer.Form.NFC)
			.toLowerCase(Locale.ROOT)
			.replace("ä", "ae")
			.replace("ö", "oe")
			.replace("ü", "ue")
			.replace("ß", "ss")
			.replaceAll("[^\\p{L}\\p{N}]", "")
			.replaceAll("(?<=.)filme?$", "");
	}
}
