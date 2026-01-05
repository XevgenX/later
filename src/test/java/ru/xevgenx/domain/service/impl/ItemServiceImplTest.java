package ru.xevgenx.domain.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.xevgenx.domain.exception.ItemRetrieverException;
import ru.xevgenx.domain.exception.ValidationException;
import ru.xevgenx.domain.model.Item;
import ru.xevgenx.domain.model.UrlMetadata;
import ru.xevgenx.domain.repo.ItemRepo;
import ru.xevgenx.domain.service.ItemService;
import ru.xevgenx.domain.util.UrlMetadataRetriever;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceImplTest {
    @Mock
    private ItemRepo repo;

    @Mock
    private UrlMetadataRetriever metadataRetriever;

    private ItemService service;

    @BeforeEach
    void setUp() {
        service = new ItemServiceImpl(repo, metadataRetriever);
    }

    @Test
    void getItems_ValidUserId_ReturnsItems() {
        Long userId = 1L;
        List<Item> expectedItems = List.of(
                Item.builder().id(1L).userId(userId).title("Item 1").build(),
                Item.builder().id(2L).userId(userId).title("Item 2").build()
        );
        when(repo.findAll(userId)).thenReturn(expectedItems);
        List<Item> result = service.getItems(userId);
        assertEquals(expectedItems, result);
        verify(repo, times(1)).findAll(userId);
    }

    @Test
    void getItems_NullUserId_ThrowsValidationException() {
        assertThrows(ValidationException.class, () -> service.getItems(null));
        verify(repo, never()).findAll(any());
    }

    @Test
    void getItems_NegativeUserId_ThrowsValidationException() {
        assertThrows(ValidationException.class, () -> service.getItems(-1L));
        verify(repo, never()).findAll(any());
    }

    @Test
    void addNewItem_ValidItem_AddsMetadataAndCreates() {
        Long userId = 1L;
        String url = "https://example.com";
        Item inputItem = Item.builder()
                .normalUrl(url)
                .build();
        UrlMetadata metadata = mock(UrlMetadata.class);
        when(metadata.getNormalUrl()).thenReturn(url);
        when(metadata.getResolvedUrl()).thenReturn(url);
        when(metadata.getMimeType()).thenReturn("text/html");
        when(metadata.getTitle()).thenReturn("Example Page");
        when(metadata.isHasImage()).thenReturn(true);
        when(metadata.isHasVideo()).thenReturn(false);
        when(metadata.getDateResolved()).thenReturn(Instant.now());
        when(metadataRetriever.retrieve(url)).thenReturn(metadata);
        when(repo.findAll(userId)).thenReturn(Collections.emptyList());
        Item savedItem = Item.builder()
                .id(100L)
                .userId(userId)
                .normalUrl(url)
                .resolvedUrl(url)
                .mimeType("text/html")
                .title("Example Page")
                .hasImage(true)
                .hasVideo(false)
                .dateResolved(metadata.getDateResolved())
                .build();
        when(repo.create(any(Item.class))).thenReturn(savedItem);
        Item result = service.addNewItem(userId, inputItem);
        assertEquals(savedItem, result);
        verify(metadataRetriever, times(1)).retrieve(url);
        verify(repo, times(1)).create(any(Item.class));
        verify(repo, times(1)).findAll(userId);
        assertEquals(userId, inputItem.getUserId());
    }

    @Test
    void addNewItem_ItemWithExistingResolvedUrl_UpdatesExistingId() {
        // Arrange
        Long userId = 1L;
        String url = "https://example.com";
        Long existingItemId = 50L;

        Item existingItem = Item.builder()
                .id(existingItemId)
                .userId(userId)
                .normalUrl("https://short.url")
                .resolvedUrl(url)
                .build();

        Item inputItem = Item.builder()
                .normalUrl(url)
                .build();

        UrlMetadata metadata = mock(UrlMetadata.class);
        when(metadata.getNormalUrl()).thenReturn(url);
        when(metadata.getResolvedUrl()).thenReturn(url);
        when(metadata.getMimeType()).thenReturn("text/html");
        when(metadata.getTitle()).thenReturn("Example");
        when(metadata.isHasImage()).thenReturn(false);
        when(metadata.isHasVideo()).thenReturn(false);
        when(metadata.getDateResolved()).thenReturn(Instant.now());
        when(metadataRetriever.retrieve(url)).thenReturn(metadata);
        when(repo.findAll(userId)).thenReturn(List.of(existingItem));
        Item savedItem = Item.builder()
                .id(existingItemId) // Should keep existing ID
                .userId(userId)
                .normalUrl(url)
                .resolvedUrl(url)
                .mimeType("text/html")
                .title("Example")
                .hasImage(false)
                .hasVideo(false)
                .dateResolved(metadata.getDateResolved())
                .build();
        when(repo.create(any(Item.class))).thenReturn(savedItem);
        Item result = service.addNewItem(userId, inputItem);
        assertEquals(existingItemId, result.getId());
        verify(repo, times(1)).create(any(Item.class));
    }

    @Test
    void addNewItem_NullUserId_ThrowsValidationException() {
        Item item = Item.builder().normalUrl("https://example.com").build();
        assertThrows(ValidationException.class, () -> service.addNewItem(null, item));
        verify(metadataRetriever, never()).retrieve(any());
        verify(repo, never()).create(any());
    }

    @Test
    void addNewItem_NullItem_ThrowsValidationException() {
        assertThrows(ValidationException.class, () -> service.addNewItem(1L, null));
        verify(metadataRetriever, never()).retrieve(any());
        verify(repo, never()).create(any());
    }

    @Test
    void addNewItem_MetadataRetrieverThrowsException_PropagatesException() {
        Long userId = 1L;
        String url = "https://invalid-url";
        Item item = Item.builder().normalUrl(url).build();

        when(metadataRetriever.retrieve(url))
                .thenThrow(new ItemRetrieverException("Failed to retrieve metadata"));
        assertThrows(ItemRetrieverException.class, () -> service.addNewItem(userId, item));
        verify(repo, never()).create(any());
    }

    @Test
    void deleteItem_ValidUserIdAndItemId_DeletesItem() {
        // Arrange
        Long userId = 1L;
        Long itemId = 100L;

        List<Item> userItems = List.of(
                Item.builder().id(itemId).userId(userId).title("Item 1").build(),
                Item.builder().id(200L).userId(userId).title("Item 2").build()
        );

        when(repo.findAll(userId)).thenReturn(userItems);
        service.deleteItem(userId, itemId);
        verify(repo, times(1)).delete(itemId);
        verify(repo, times(1)).findAll(userId);
    }
}
