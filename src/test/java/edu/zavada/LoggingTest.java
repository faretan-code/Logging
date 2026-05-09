package edu.zavada;

import edu.zavada.model.Item;
import edu.zavada.repository.ItemRepository;
import edu.zavada.request.ItemPageRequest;
import edu.zavada.service.ItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest
@Testcontainers
public class LoggingTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0").withExposedPorts(27017);

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private ItemService itemService;

    @Autowired
    private ItemRepository itemRepository;

    private Item testItem;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
        testItem = itemRepository.save(new Item(null, "TestName", "TestDesc"));
    }

    @AfterEach
    void tearDown() {
        itemRepository.deleteAll();
    }

    // --- getAll tests ---
    @Test
    void testLoggingOutputBeforeMethodGetAll(CapturedOutput output) {
        itemService.getAll();
        assertTrue(output.getOut().contains("Entering method: ItemService.getAll"));
    }

    @Test
    void testLoggingOutputAfterMethodGetAll(CapturedOutput output) {
        itemService.getAll();
        assertTrue(output.getOut().contains("ItemService.getAll completed successfully, found 1 items"));
    }

    // --- getItemsPage tests ---
    @Test
    void testLoggingOutputBeforeMethodGetItemsPage(CapturedOutput output) {
        itemService.getItemsPage(new ItemPageRequest(0, 5));
        assertTrue(output.getOut().contains("Entering method: ItemService.getItemsPage with request: page=0, size=5"));
    }

    @Test
    void testLoggingOutputBeforeMethodGetItemsPageNull(CapturedOutput output) {
        itemService.getItemsPage(null);
        assertTrue(output.getOut().contains("Entering method: ItemService.getItemsPage with request: null"));
    }

    @Test
    void testLoggingOutputAfterMethodGetItemsPageNullError(CapturedOutput output) {
        itemService.getItemsPage(null);
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed with error: Request cannot be null"));
    }

    @Test
    void testLoggingOutputAfterMethodGetItemsPageInvalid(CapturedOutput output) {
        itemService.getItemsPage(new ItemPageRequest(-1, 5));
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed with error: Invalid page -1 or size 5"));
    }

    @Test
    void testLoggingOutputAfterMethodGetItemsPageEmpty(CapturedOutput output) {
        itemRepository.deleteAll();
        itemService.getItemsPage(new ItemPageRequest(0, 5));
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed successfully: The list is empty"));
    }

    @Test
    void testLoggingOutputAfterMethodGetItemsPageSuccess(CapturedOutput output) {
        itemService.getItemsPage(new ItemPageRequest(0, 5));
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed successfully for page 0"));
    }

    // --- getById tests ---
    @Test
    void testLoggingOutputBeforeMethodGetById(CapturedOutput output) {
        itemService.getById(testItem.getId());
        assertTrue(output.getOut().contains("Entering method: ItemService.getById with id: " + testItem.getId()));
    }

    @Test
    void testLoggingOutputAfterMethodGetByIdNull(CapturedOutput output) {
        itemService.getById(null);
        assertTrue(output.getOut().contains("ItemService.getById completed with error: id is null"));
    }

    @Test
    void testLoggingOutputAfterMethodGetByIdSuccess(CapturedOutput output) {
        itemService.getById(testItem.getId());
        assertTrue(output.getOut().contains("ItemService.getById completed successfully for id: " + testItem.getId() + ", found name: TestName"));
    }

    @Test
    void testLoggingOutputAfterMethodGetByIdNotFound(CapturedOutput output) {
        itemService.getById("non-existent-id");
        assertTrue(output.getOut().contains("ItemService.getById completed successfully but not found for id: non-existent-id"));
    }

    // --- getByIdAsApiResponse tests ---
    @Test
    void testLoggingOutputBeforeMethodGetByIdAsApiResponse(CapturedOutput output) {
        itemService.getByIdAsApiResponse(testItem.getId());
        assertTrue(output.getOut().contains("Entering method: ItemService.getByIdAsApiResponse with id: " + testItem.getId()));
    }

    @Test
    void testLoggingOutputAfterMethodGetByIdAsApiResponseSuccess(CapturedOutput output) {
        itemService.getByIdAsApiResponse(testItem.getId());
        assertTrue(output.getOut().contains("ItemService.getByIdAsApiResponse completed successfully for id: " + testItem.getId()));
    }

    @Test
    void testLoggingOutputAfterMethodGetByIdAsApiResponseNotFound(CapturedOutput output) {
        itemService.getByIdAsApiResponse("non-existent-id");
        assertTrue(output.getOut().contains("ItemService.getByIdAsApiResponse completed with error: Not found for id: non-existent-id"));
    }

    // --- createItemAsApiResponse tests ---
    @Test
    void testLoggingOutputBeforeMethodCreateItemAsApiResponse(CapturedOutput output) {
        Item newItem = new Item(null, "NewName", "NewDesc");
        itemService.createItemAsApiResponse(newItem);
        assertTrue(output.getOut().contains("Entering method: ItemService.createItemAsApiResponse with source name: NewName"));
    }

    @Test
    void testLoggingOutputAfterMethodCreateItemAsApiResponseErrorNull(CapturedOutput output) {
        itemService.createItemAsApiResponse(null);
        assertTrue(output.getOut().contains("ItemService.createItemAsApiResponse completed with error: Bad request"));
    }

    @Test
    void testLoggingOutputAfterMethodCreateItemAsApiResponseErrorEmptyName(CapturedOutput output) {
        itemService.createItemAsApiResponse(new Item(null, "", "Desc"));
        assertTrue(output.getOut().contains("ItemService.createItemAsApiResponse completed with error: Bad request"));
    }

    @Test
    void testLoggingOutputAfterMethodCreateItemAsApiResponseSuccess(CapturedOutput output) {
        Item newItem = new Item(null, "NewName", "NewDesc");
        itemService.createItemAsApiResponse(newItem);
        assertTrue(output.getOut().contains("ItemService.createItemAsApiResponse completed successfully, saved id:"));
    }

    // --- getAllAsApiResponse tests ---
    @Test
    void testLoggingOutputBeforeMethodGetAllAsApiResponse(CapturedOutput output) {
        itemService.getAllAsApiResponse();
        assertTrue(output.getOut().contains("Entering method: ItemService.getAllAsApiResponse"));
    }

    @Test
    void testLoggingOutputAfterMethodGetAllAsApiResponseSuccess(CapturedOutput output) {
        itemService.getAllAsApiResponse();
        assertTrue(output.getOut().contains("ItemService.getAllAsApiResponse completed successfully with 1 items"));
    }

    // --- deleteItemAsApiResponse tests ---
    @Test
    void testLoggingOutputBeforeMethodDeleteItemAsApiResponse(CapturedOutput output) {
        itemService.deleteItemAsApiResponse(testItem.getId());
        assertTrue(output.getOut().contains("Entering method: ItemService.deleteItemAsApiResponse with id: " + testItem.getId()));
    }

    @Test
    void testLoggingOutputAfterMethodDeleteItemAsApiResponseSuccess(CapturedOutput output) {
        itemService.deleteItemAsApiResponse(testItem.getId());
        assertTrue(output.getOut().contains("ItemService.deleteItemAsApiResponse completed successfully for id: " + testItem.getId()));
    }

    @Test
    void testLoggingOutputAfterMethodDeleteItemAsApiResponseNotFound(CapturedOutput output) {
        itemService.deleteItemAsApiResponse("non-existent-id");
        assertTrue(output.getOut().contains("ItemService.deleteItemAsApiResponse completed with error: Not found to delete for id: non-existent-id"));
    }

    // --- updateItemAsApiResponse tests ---
    @Test
    void testLoggingOutputBeforeMethodUpdateItemAsApiResponse(CapturedOutput output) {
        itemService.updateItemAsApiResponse(testItem.getId(), new Item(null, "UpdatedName", ""));
        assertTrue(output.getOut().contains("Entering method: ItemService.updateItemAsApiResponse with id: " + testItem.getId()));
    }

    @Test
    void testLoggingOutputAfterMethodUpdateItemAsApiResponseErrorNull(CapturedOutput output) {
        itemService.updateItemAsApiResponse(testItem.getId(), null);
        assertTrue(output.getOut().contains("ItemService.updateItemAsApiResponse completed with error: Bad request"));
    }

    @Test
    void testLoggingOutputAfterMethodUpdateItemAsApiResponseNotFound(CapturedOutput output) {
        itemService.updateItemAsApiResponse("non-existent-id", new Item(null, "UpdatedName", ""));
        assertTrue(output.getOut().contains("ItemService.updateItemAsApiResponse completed with error: Item not found for update for id: non-existent-id"));
    }

    @Test
    void testLoggingOutputAfterMethodUpdateItemAsApiResponseSuccess(CapturedOutput output) {
        itemService.updateItemAsApiResponse(testItem.getId(), new Item(null, "UpdatedName", ""));
        assertTrue(output.getOut().contains("ItemService.updateItemAsApiResponse completed successfully for id: " + testItem.getId()));
    }

    // --- deleteAllItemsAsApiResponse tests ---
    @Test
    void testLoggingOutputBeforeMethodDeleteAllItemsAsApiResponse(CapturedOutput output) {
        itemService.deleteAllItemsAsApiResponse();
        assertTrue(output.getOut().contains("Entering method: ItemService.deleteAllItemsAsApiResponse"));
    }

    @Test
    void testLoggingOutputAfterMethodDeleteAllItemsAsApiResponseSuccess(CapturedOutput output) {
        itemService.deleteAllItemsAsApiResponse();
        assertTrue(output.getOut().contains("ItemService.deleteAllItemsAsApiResponse completed successfully"));
    }
}
