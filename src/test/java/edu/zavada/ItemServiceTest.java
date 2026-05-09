package edu.zavada;

import edu.zavada.model.Item;
import edu.zavada.repository.ItemRepository;
import edu.zavada.service.ItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.List;

import edu.zavada.response.ApiResponse;
import edu.zavada.response.BaseMetaData;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class ItemServiceTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0").withExposedPorts(27017);

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private ItemService underTest;

    @Autowired
    private ItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            items.add(new Item(null, "Item " + i, "Description " + i));
        }
        itemRepository.saveAll(items);
    }

    @AfterEach
    void tearDown() {
        itemRepository.deleteAll();
    }

    @Test
    void whenGetAllItemsListThenSizeIs30() {
        int size = underTest.getAll().size();
        assertEquals(30, size, "There should be exactly 30 items in the database");
    }

    @Test
    void whenItemIsPresentThenReturnAsOkApiResponse() {
        // given
        Item firstItem = underTest.getAll().get(0);
        String id = firstItem.getId();
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.getByIdAsApiResponse(id);
        
        //then
        assertNotNull(response);
        assertFalse(response.getData().isEmpty());
        assertNotNull(response.getData().get(0));
        assertTrue(response.getMeta().isSuccess());
        assertEquals(200, response.getMeta().getCode());
        assertNull(response.getMeta().getErrorMessage());
        assertEquals(firstItem.getId(), response.getData().get(0).getId());
    }

    @Test
    void whenItemIsNotPresentThenReturn400ApiResponseCode_404() {
        // given
        String id = "69aeefcbe5c3d";
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.getByIdAsApiResponse(id);
        
        //then
        assertNotNull(response);
        assertTrue(response.getData().isEmpty());
        assertFalse(response.getMeta().isSuccess());
        assertEquals(404, response.getMeta().getCode());
        assertNotNull(response.getMeta().getErrorMessage());
        assertEquals("Not found", response.getMeta().getErrorMessage());
    }

    @Test
    void whenCreateValidItemThenReturn201ApiResponse() {
        // given
        Item newItem = new Item(null, "New Item", "Description");
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.createItemAsApiResponse(newItem);
        
        //then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(201, response.getMeta().getCode());
        assertFalse(response.getData().isEmpty());
        assertEquals("New Item", response.getData().get(0).getName());
    }

    @Test
    void whenCreateInvalidItemThenReturn400ApiResponse() {
        // given (item without name)
        Item invalidItem = new Item(null, null, "No Name Description");
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.createItemAsApiResponse(invalidItem);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(400, response.getMeta().getCode());
        assertTrue(response.getData().isEmpty());
    }

    @Test
    void whenGetAllAsApiResponseThenReturn200AndSize30() {
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.getAllAsApiResponse();
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(200, response.getMeta().getCode());
        assertEquals(30, response.getData().size());
    }

    @Test
    void whenDeleteItemIsPresentThenReturn200() {
        // given
        Item firstItem = underTest.getAll().get(0);
        String id = firstItem.getId();
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.deleteItemAsApiResponse(id);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(200, response.getMeta().getCode());
        assertFalse(response.getData().isEmpty());
        assertEquals(id, response.getData().get(0).getId());
        
        // verify deletion
        assertNull(underTest.getById(id));
    }

    @Test
    void whenDeleteItemIsNotPresentThenReturn404() {
        // given
        String fakeId = "non_existent_id";
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.deleteItemAsApiResponse(fakeId);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(404, response.getMeta().getCode());
        assertTrue(response.getData().isEmpty());
    }
    @Test
    void whenUpdateExistingItemThenReturn200AndUpdatedData() {
        // given
        Item firstItem = underTest.getAll().get(0);
        String id = firstItem.getId();
        Item updateData = new Item(null, "Updated Name", "Updated Desc");
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.updateItemAsApiResponse(id, updateData);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(200, response.getMeta().getCode());
        assertFalse(response.getData().isEmpty());
        assertEquals("Updated Name", response.getData().get(0).getName());
        assertEquals("Updated Desc", response.getData().get(0).getDescription());
        assertEquals(id, response.getData().get(0).getId());
    }

    @Test
    void whenUpdateNonExistingItemThenReturn404() {
        // given
        String id = "fake_id_12345";
        Item updateData = new Item(null, "Updated Name", "Updated Desc");
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.updateItemAsApiResponse(id, updateData);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(404, response.getMeta().getCode());
        assertTrue(response.getData().isEmpty());
    }

    @Test
    void whenUpdateItemWithInvalidDataThenReturn400() {
        // given
        Item firstItem = underTest.getAll().get(0);
        String id = firstItem.getId();
        Item invalidData = new Item(null, "", "Desc"); // empty name
        
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.updateItemAsApiResponse(id, invalidData);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(400, response.getMeta().getCode());
        assertTrue(response.getData().isEmpty());
    }

    @Test
    void whenDeleteAllItemsThenReturn200AndVerifyEmpty() {
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.deleteAllItemsAsApiResponse();
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(200, response.getMeta().getCode());
        assertEquals("All items deleted", response.getMeta().getErrorMessage());
        
        // verify
        assertEquals(0, underTest.getAll().size());
    }

    @Test
    void whenCreateAndRetrieveItemThenDataMatchesPerfectly() {
        // given
        Item newItem = new Item(null, "Unique Test Item", "Unique Description");
        
        // when
        ApiResponse<BaseMetaData, Item> createResponse = underTest.createItemAsApiResponse(newItem);
        String newId = createResponse.getData().get(0).getId();
        
        ApiResponse<BaseMetaData, Item> fetchResponse = underTest.getByIdAsApiResponse(newId);
        
        // then
        assertNotNull(fetchResponse);
        assertTrue(fetchResponse.getMeta().isSuccess());
        assertEquals(200, fetchResponse.getMeta().getCode());
        assertEquals("Unique Test Item", fetchResponse.getData().get(0).getName());
        assertEquals("Unique Description", fetchResponse.getData().get(0).getDescription());
    }

    @Test
    void whenGetByIdWithNullStringThenReturn404() {
        // when
        ApiResponse<BaseMetaData, Item> response = underTest.getByIdAsApiResponse(null);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(404, response.getMeta().getCode());
        assertEquals("Not found", response.getMeta().getErrorMessage());
    }
}
