package de.mymiggi.movie.api.poster;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class PosterStorage
{
	@Inject
	S3Client s3;

	@ConfigProperty(name = "de.mymiggi.posters.bucket")
	Optional<String> bucket;

	public boolean isEnabled()
	{
		return bucket.isPresent();
	}

	public Optional<Poster> find(String key)
	{
		try
		{
			ResponseBytes<GetObjectResponse> object = s3.getObjectAsBytes(request -> request.bucket(bucket.orElseThrow()).key(key));
			return Optional.of(new Poster(object.asByteArray(), object.response().contentType()));
		}
		catch (NoSuchKeyException e)
		{
			return Optional.empty();
		}
	}

	public void save(String key, Poster poster)
	{
		s3.putObject(request -> request.bucket(bucket.orElseThrow()).key(key).contentType(poster.contentType()),
			RequestBody.fromBytes(poster.content()));
	}

	public Set<String> keys()
	{
		return s3.listObjectsV2Paginator(request -> request.bucket(bucket.orElseThrow()))
			.contents().stream()
			.map(S3Object::key)
			.collect(Collectors.toSet());
	}
}
