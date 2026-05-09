package edu.zavada;

import edu.zavada.model.Item;
import edu.zavada.repository.ItemRepository;
import edu.zavada.request.ItemPageRequest;
import edu.zavada.response.ApiResponse;
import edu.zavada.response.PaginationMetaData;
import edu.zavada.service.ItemService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class ItemServicePagingTest {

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
    void whenHappyPathThenOk() {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 5);
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        //then
        assertNotNull(response);
        assertNotNull(response.getMeta());

        assertEquals(200, response.getMeta().getCode());
        assertTrue(response.getMeta().isSuccess());
        assertNull(response.getMeta().getErrorMessage());

        assertEquals(0, response.getMeta().getNumber());
        assertEquals(5, response.getMeta().getSize());
        assertEquals(30, response.getMeta().getTotalElements());
        assertEquals(6, response.getMeta().getTotalPages());
        assertTrue(response.getMeta().isFirst());
        assertFalse(response.getMeta().isLast());

        assertNotNull(response.getData());
        assertFalse(response.getData().isEmpty());
        assertEquals(5, response.getData().size());
        assertEquals("Item 0", response.getData().get(0).getName());
    }

    @Test
    void whenSizeIs_7_AndPageIs_4_ThenIsLast_TrueAndSizeEquals_2() {
        // given
        ItemPageRequest request = new ItemPageRequest(4, 7); 
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertEquals(200, response.getMeta().getCode());
        assertTrue(response.getMeta().isSuccess());
        
        assertEquals(4, response.getMeta().getNumber());
        assertEquals(2, response.getData().size()); 
        assertEquals(7, response.getMeta().getSize());
        assertTrue(response.getMeta().isLast());
        assertFalse(response.getMeta().isFirst());
    }

    @Test
    void whenTheListIsEmptyThenErrorMessageHasTheWarning() {
        // given
        itemRepository.deleteAll();
        ItemPageRequest request = new ItemPageRequest(0, 5);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertEquals(200, response.getMeta().getCode()); 
        assertEquals("The list is empty", response.getMeta().getErrorMessage());
    }

    @Test
    void whenTheListIsEmptyThenMetadataAndDataAreNotNull() {
        // given
        itemRepository.deleteAll();
        ItemPageRequest request = new ItemPageRequest(0, 5);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response.getMeta());
        assertNotNull(response.getData());
        assertTrue(response.getData().isEmpty());
    }

    @Test
    void whenPageValueIsOutOfRangeThenErrorMessageHasTheWarning() {
        // given
        ItemPageRequest request = new ItemPageRequest(-1, 5);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(400, response.getMeta().getCode());
        assertEquals("Page number must be non-negative and size must be positive", response.getMeta().getErrorMessage());
    }

    @Test
    void whenSizeIs_10_AndPageIs_0_ThenReturn10ItemsAndHasMorePages() {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 10);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(10, response.getData().size());
        assertEquals(30, response.getMeta().getTotalElements());
        assertEquals(3, response.getMeta().getTotalPages());
        assertTrue(response.getMeta().isFirst());
        assertFalse(response.getMeta().isLast());
    }

    @Test
    void whenPageIs_1_AndSizeIs_15_ThenReturn15ItemsAndIsLast() {
        // given
        ItemPageRequest request = new ItemPageRequest(1, 15);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(15, response.getData().size());
        assertEquals(30, response.getMeta().getTotalElements());
        assertEquals(2, response.getMeta().getTotalPages());
        assertFalse(response.getMeta().isFirst());
        assertTrue(response.getMeta().isLast());
    }

    @Test
    void whenRequestIsNullThenErrorMessageHasTheWarning() {
        // given
        ItemPageRequest request = null;
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(400, response.getMeta().getCode());
        assertEquals("Request cannot be null", response.getMeta().getErrorMessage());
    }

    @Test
    void whenSizeEqualsTotalElements_ThenReturnAllItemsInOnePage() {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 30);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(30, response.getData().size());
        assertEquals(1, response.getMeta().getTotalPages());
        assertTrue(response.getMeta().isFirst());
        assertTrue(response.getMeta().isLast());
    }

    @Test
    void whenPageIsBeyondTotalPages_ThenReturnEmptyData() {
        // given
        ItemPageRequest request = new ItemPageRequest(100, 5); 
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertTrue(response.getData().isEmpty());
        assertEquals("The list is empty", response.getMeta().getErrorMessage());
        assertFalse(response.getMeta().isFirst());
        assertTrue(response.getMeta().isLast());
    }

    @Test
    void whenSizeIs_1_ThenTotalPagesEqualsTotalElements() {
        // given
        ItemPageRequest request = new ItemPageRequest(15, 1);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(1, response.getData().size());
        assertEquals(30, response.getMeta().getTotalPages());
        assertFalse(response.getMeta().isFirst());
        assertFalse(response.getMeta().isLast());
    }

    @Test
    void whenSizeIsZero_ThenReturn400() {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 0);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(400, response.getMeta().getCode());
        assertEquals("Page number must be non-negative and size must be positive", response.getMeta().getErrorMessage());
    }

    @Test
    void whenSizeIsNegative_ThenReturn400() {
        // given
        ItemPageRequest request = new ItemPageRequest(0, -5);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertFalse(response.getMeta().isSuccess());
        assertEquals(400, response.getMeta().getCode());
    }

    @Test
    void whenSizeIsLargerThanTotalElements_ThenReturnAllItems() {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 1000);
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(30, response.getData().size());
        assertEquals(1, response.getMeta().getTotalPages());
        assertTrue(response.getMeta().isFirst());
        assertTrue(response.getMeta().isLast());
    }

    @Test
    void whenFetchingMiddlePage_ThenContentOffsetsCorrectly() {
        // given
        ItemPageRequest request = new ItemPageRequest(2, 5); // Page 2 means items 10-14 
        
        // when
        ApiResponse<PaginationMetaData, Item> response = underTest.getItemsPage(request);
        
        // then
        assertNotNull(response);
        assertTrue(response.getMeta().isSuccess());
        assertEquals(5, response.getData().size());
        assertEquals("Item 10", response.getData().get(0).getName());
        assertEquals("Item 14", response.getData().get(4).getName());
    }
}
