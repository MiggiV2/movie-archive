package de.mymiggi.movie.api.poster;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.HttpHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class PosterDownloader
{
	private static final Logger log = LoggerFactory.getLogger(PosterDownloader.class);
	private static final Set<String> ALLOWED_HOSTS = Set.of("m.media-amazon.com", "image.tmdb.org");
	private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
	private static final int MAX_BYTES = 5 * 1024 * 1024;
	private static final Duration TIMEOUT = Duration.ofSeconds(10);

	private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

	public Optional<Poster> download(String url)
	{
		if (!isAllowed(url))
		{
			log.warn("Not archiving poster from unknown source {}", url);
			return Optional.empty();
		}
		HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).build();
		try
		{
			HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
			try (InputStream body = response.body())
			{
				return toPoster(url, response, body.readNBytes(MAX_BYTES + 1));
			}
		}
		catch (IOException e)
		{
			log.warn("Failed to download poster {}: {}", url, e.toString());
			return Optional.empty();
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			return Optional.empty();
		}
	}

	private static Optional<Poster> toPoster(String url, HttpResponse<InputStream> response, byte[] content)
	{
		String contentType = response.headers().firstValue(HttpHeaders.CONTENT_TYPE).orElse("");
		if (response.statusCode() != 200 || !ALLOWED_TYPES.contains(contentType) || content.length > MAX_BYTES)
		{
			log.warn("Unusable poster {}: status {}, type '{}', {} bytes", url, response.statusCode(), contentType, content.length);
			return Optional.empty();
		}
		return Optional.of(new Poster(content, contentType));
	}

	static boolean isAllowed(String url)
	{
		try
		{
			URI uri = URI.create(url);
			return "https".equals(uri.getScheme()) && uri.getHost() != null && ALLOWED_HOSTS.contains(uri.getHost());
		}
		catch (IllegalArgumentException e)
		{
			return false;
		}
	}
}
