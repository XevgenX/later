package ru.xevgenx.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.xevgenx.api.dto.ItemDto;
import ru.xevgenx.api.dto.NewItemDto;
import ru.xevgenx.domain.model.Item;
import ru.xevgenx.domain.model.UrlMetadata;
import ru.xevgenx.domain.model.User;
import ru.xevgenx.domain.model.UserState;
import ru.xevgenx.domain.service.UserService;
import ru.xevgenx.domain.util.UrlMetadataRetriever;
import ru.xevgenx.persistence.entity.ItemEntity;
import ru.xevgenx.persistence.jpa.ItemRepository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ItemControllerTest {
    public static final long USER_ID = 1L;
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserService userService;

    @MockBean
    private UrlMetadataRetriever metadataRetriever;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
        userService.saveUser(User.builder().id(USER_ID)
                .email("evgen@mail.ru")
                .firstName("evgen")
                .registrationDate(LocalDateTime.now())
                .lastName("kh").state(UserState.ACTIVE).build());
    }

    @Test
    void fullFlow_CreateReadDelete() throws Exception {
        Long userId = USER_ID;

        NewItemDto newItemDto = new NewItemDto("https://example.com");

        UrlMetadata metadata = mock(UrlMetadata.class);
        when(metadata.getNormalUrl()).thenReturn("https://example.com");
        when(metadata.getResolvedUrl()).thenReturn("https://resolved-example.com");
        when(metadata.getMimeType()).thenReturn("text/html");
        when(metadata.getTitle()).thenReturn("Example Page");
        when(metadata.isHasImage()).thenReturn(true);
        when(metadata.isHasVideo()).thenReturn(false);
        when(metadata.getDateResolved()).thenReturn(Instant.now());

        when(metadataRetriever.retrieve("https://example.com")).thenReturn(metadata);

        // POST запрос
        String response = mockMvc.perform(post("/items")
                        .header("X-Later-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newItemDto)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ItemDto createdItem = objectMapper.readValue(response, ItemDto.class);
        assertEquals(1L, createdItem.id());
        assertEquals("text/html", createdItem.mimeType());
        assertEquals("Example Page", createdItem.title());
        assertEquals("https://example.com", createdItem.normalUrl());
        assertEquals("https://resolved-example.com", createdItem.resolvedUrl());
        assertTrue(createdItem.hasImage());
        assertFalse(createdItem.hasVideo());
        Long itemId = createdItem.id();

        // 2. Получаем все items пользователя
        response = mockMvc.perform(get("/items")
                        .header("X-Later-User-Id", userId))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        List<ItemDto> items = (List<ItemDto>) objectMapper.readValue(response, List.class);
        assertEquals(1, items.size());

        // 3. Удаляем item
        mockMvc.perform(delete("/items/{itemId}", itemId)
                        .header("X-Later-User-Id", userId))
                .andExpect(status().isOk());

        // 4. Проверяем, что item удален
        mockMvc.perform(get("/items")
                        .header("X-Later-User-Id", userId))
                .andExpect(status().isOk());
    }

    @Test
    void addItem_DuplicateResolvedUrl_UpdatesExisting() throws Exception {
        Long userId = 1L;

        // Сначала создаем item вручную
        ItemEntity existingItem = itemRepository.save(ItemEntity.builder()
                .userId(userId)
                .normalUrl("https://short.url")
                .resolvedUrl("https://long-example.com/page")
                .title("Existing Page")
                .mimeType("text/html")
                .dateResolved(Instant.now())
                .build());

        // Теперь пытаемся добавить новый item с тем же resolvedUrl
        NewItemDto newItemDto = new NewItemDto("https://different-short.url");

        UrlMetadata metadata = mock(UrlMetadata.class);
        when(metadata.getNormalUrl()).thenReturn("https://different-short.url");
        when(metadata.getResolvedUrl()).thenReturn("https://long-example.com/page"); // Тот же resolvedUrl!
        when(metadata.getMimeType()).thenReturn("text/html");
        when(metadata.getTitle()).thenReturn("Updated Page");
        when(metadata.isHasImage()).thenReturn(true);
        when(metadata.isHasVideo()).thenReturn(false);
        when(metadata.getDateResolved()).thenReturn(Instant.now());

        when(metadataRetriever.retrieve("https://different-short.url")).thenReturn(metadata);

        // POST запрос - должен обновить существующий
        String response = mockMvc.perform(post("/items")
                        .header("X-Later-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newItemDto)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();// И новый normalUrl
        ItemDto createdItem = objectMapper.readValue(response, ItemDto.class);
        assertEquals(existingItem.getId(), createdItem.id());
        assertEquals("Updated Page", createdItem.title());
        assertEquals("https://different-short.url", createdItem.normalUrl());

    }
}

