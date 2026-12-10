// code by jph
package ch.alpine.bridge.io;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/URLRead.html">URLRead</a> */
public enum URIRead {
  ;
  private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder() //
      .connectTimeout(Duration.ofSeconds(10)) //
      .followRedirects(HttpClient.Redirect.NORMAL) //
      .build();

  /** @param uri
   * @return
   * @throws IOException
   * @throws InterruptedException */
  public static byte[] of(URI uri) throws IOException, InterruptedException {
    HttpRequest httpRequest = HttpRequest.newBuilder() //
        .uri(uri) //
        .timeout(Duration.ofSeconds(30)) //
        .GET() //
        .build();
    return HTTP_CLIENT.send( //
        httpRequest, //
        HttpResponse.BodyHandlers.ofByteArray()) //
        .body();
  }

  public static byte[] of(String uri) throws IOException, InterruptedException, URISyntaxException {
    return of(new URI(uri));
  }
}
