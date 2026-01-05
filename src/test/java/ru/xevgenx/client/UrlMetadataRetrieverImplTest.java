package ru.xevgenx.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.xevgenx.domain.exception.ItemRetrieverException;
import ru.xevgenx.domain.util.UrlMetadataRetriever;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UrlMetadataRetrieverImplTest {
    @Mock
    private HttpClient client;

    @Mock
    private HttpResponse<Void> headResponse;

    @Mock
    private HttpResponse<String> getResponse;

    private UrlMetadataRetriever retriever;

    @BeforeEach
    void setUp() {
        retriever = new UrlMetadataRetrieverImpl(client);
    }

    @Test
    void retrieve_InvalidUrl_ThrowsItemRetrieverException() {
        String invalidUrl = "http://[2001:db8]/path";
        assertThrows(ItemRetrieverException.class,
                () -> retriever.retrieve(invalidUrl));
    }

    @Test
    void retrieve_HeadRequestFails_ThrowsItemRetrieverException()
            throws Exception {
        String url = "https://example.com";
        when(client.send(any(HttpRequest.class), any()))
                .thenThrow(new IOException("Connection failed"));
        assertThrows(ItemRetrieverException.class,
                () -> retriever.retrieve(url));
    }

    @Test
    void retrieve_TextHtml_Success() throws Exception {
        // Arrange
        String url = "https://example.com";
        URI uri = URI.create(url);
        String contentType = "text/html; charset=utf-8";
        String htmlContent = """
            <html>
                <head><title>Test Page</title></head>
                <body>
                    <img src="image.jpg">
                    <video src="video.mp4"></video>
                </body>
            </html>
            """;

        when(headResponse.uri()).thenReturn(uri);
        when(headResponse.headers()).thenReturn(
                HttpHeaders.of(Map.of("Content-Type",
                        List.of(contentType)), (a, b) -> true)
        );

        when(getResponse.body()).thenReturn(htmlContent);

        HttpRequest headerRequest = HttpRequest.newBuilder()
                .uri(new URI(url))
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        when(client.send(headerRequest, HttpResponse.BodyHandlers.discarding()))
                .thenReturn(headResponse);

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(new URI(url))
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        when(client.send(getRequest, HttpResponse.BodyHandlers.ofString()))
                .thenReturn(getResponse);
        var result = retriever.retrieve(url);
        assertEquals(url, result.getNormalUrl());
        assertEquals(url, result.getResolvedUrl());
        assertEquals("text", result.getMimeType());
        assertEquals("Test Page", result.getTitle());
        assertTrue(result.isHasImage());
        assertTrue(result.isHasVideo());
        assertNotNull(result.getDateResolved());
    }

    @Test
    void retrieve_TextHtml_NoMediaElements() throws Exception {
        // Arrange
        String url = "https://example.com";
        URI uri = URI.create(url);
        String contentType = "text/html";
        String htmlContent = """
            <html>
                <head><title>Simple Page</title></head>
                <body>No media here</body>
            </html>
            """;

        when(headResponse.uri()).thenReturn(uri);
        when(headResponse.headers()).thenReturn(
                HttpHeaders.of(Map.of("Content-Type",
                        List.of(contentType)), (a, b) -> true)
        );

        when(getResponse.body()).thenReturn(htmlContent);

        HttpRequest headerRequest = HttpRequest.newBuilder()
                .uri(new URI(url))
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        when(client.send(headerRequest, HttpResponse.BodyHandlers.discarding()))
                .thenReturn(headResponse);

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(new URI(url))
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        when(client.send(getRequest, HttpResponse.BodyHandlers.ofString()))
                .thenReturn(getResponse);
        var result = retriever.retrieve(url);
        assertEquals("Simple Page", result.getTitle());
        assertFalse(result.isHasImage());
        assertFalse(result.isHasVideo());
    }

    @Test
    void retrieve_ImageJpeg_Success() throws Exception {
        String url = "https://example.com/image.jpg";
        URI uri = URI.create(url);
        String contentType = "image/jpeg";
        when(headResponse.uri()).thenReturn(uri);
        when(headResponse.headers()).thenReturn(
                HttpHeaders.of(Map.of("Content-Type",
                        List.of(contentType)), (a, b) -> true)
        );

        HttpRequest headerRequest = HttpRequest.newBuilder()
                .uri(new URI(url))
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        when(client.send(headerRequest, HttpResponse.BodyHandlers.discarding()))
                .thenReturn(headResponse);
        var result = retriever.retrieve(url);
        assertEquals("image", result.getMimeType());
        assertEquals("image.jpg", result.getTitle());
        assertTrue(result.isHasImage());
        assertFalse(result.isHasVideo());
    }

    @Test
    void retrieve_VideoMp4_Success() throws Exception {
        String url = "https://example.com/video.mp4";
        URI uri = URI.create(url);
        String contentType = "video/mp4";
        when(headResponse.uri()).thenReturn(uri);
        when(headResponse.headers()).thenReturn(
                HttpHeaders.of(Map.of("Content-Type",
                        List.of(contentType)), (a, b) -> true)
        );

        HttpRequest headerRequest = HttpRequest.newBuilder()
                .uri(new URI(url))
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        when(client.send(headerRequest, HttpResponse.BodyHandlers.discarding()))
                .thenReturn(headResponse);
        var result = retriever.retrieve(url);
        assertEquals("video", result.getMimeType());
        assertEquals("video.mp4", result.getTitle());
        assertFalse(result.isHasImage());
        assertTrue(result.isHasVideo());
    }
}
