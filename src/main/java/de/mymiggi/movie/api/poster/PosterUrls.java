package de.mymiggi.movie.api.poster;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PosterUrls
{
	private PosterUrls()
	{
	}

	/** IMDb image URLs accept inline resize/crop directives; request a 380x562 poster instead of the multi-MB original. */
	public static String upstream(String imageUrl)
	{
		return imageUrl.replace("@._V1_.jpg", "@._V1_QL75_UX380_CR0,0,380,562_.jpg");
	}

	/** Storage key derived from the source image, so a changed poster never hits the old archived file. */
	public static String key(String imageUrl)
	{
		try
		{
			byte[] hash = MessageDigest.getInstance("SHA-256").digest(upstream(imageUrl).getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		}
		catch (NoSuchAlgorithmException e)
		{
			throw new IllegalStateException(e);
		}
	}

	public static String local(long movieId)
	{
		return "/ui/movies/" + movieId + "/poster";
	}
}
