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
    void whenMethodGetAllIsCalledThenLogEnteringMethod(CapturedOutput output) {
        // given
        // nothing to setup
        // when
        itemService.getAll();
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.getAll"));
    }

    @Test
    void whenMethodGetAllIsCalledThenLogCompletedSuccessfully(CapturedOutput output) {
        // given
        // nothing to setup
        // when
        itemService.getAll();
        // then
        assertTrue(output.getOut().contains("ItemService.getAll completed successfully, found 1 items"));
    }

    // --- getItemsPage tests ---
    @Test
    void whenGetItemsPageIsCalledWithValidRequestThenLogEnteringMethod(CapturedOutput output) {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 5);
        // when
        itemService.getItemsPage(request);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.getItemsPage with request: page=0, size=5"));
    }

    @Test
    void whenGetItemsPageIsCalledWithNullRequestThenLogEnteringMethodWithNull(CapturedOutput output) {
        // given
        ItemPageRequest request = null;
        // when
        itemService.getItemsPage(request);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.getItemsPage with request: null"));
    }

    @Test
    void whenGetItemsPageIsCalledWithNullRequestThenLogErrorMessage(CapturedOutput output) {
        // given
        ItemPageRequest request = null;
        // when
        itemService.getItemsPage(request);
        // then
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed with error: Request cannot be null"));
    }

    @Test
    void whenGetItemsPageIsCalledWithInvalidPageThenLogErrorMessage(CapturedOutput output) {
        // given
        ItemPageRequest request = new ItemPageRequest(-1, 5);
        // when
        itemService.getItemsPage(request);
        // then
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed with error: Invalid page -1 or size 5"));
    }

    @Test
    void whenGetItemsPageIsCalledAndListIsEmptyThenLogCompletedSuccessfullyEmptyList(CapturedOutput output) {
        // given
        itemRepository.deleteAll();
        ItemPageRequest request = new ItemPageRequest(0, 5);
        // when
        itemService.getItemsPage(request);
        // then
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed successfully: The list is empty"));
    }

    @Test
    void whenGetItemsPageIsCalledWithValidRequestThenLogCompletedSuccessfullyForPage(CapturedOutput output) {
        // given
        ItemPageRequest request = new ItemPageRequest(0, 5);
        // when
        itemService.getItemsPage(request);
        // then
        assertTrue(output.getOut().contains("ItemService.getItemsPage completed successfully for page 0"));
    }

    // --- getById tests ---
    @Test
    void whenGetByIdIsCalledWithValidIdThenLogEnteringMethod(CapturedOutput output) {
        // given
        String id = testItem.getId();
        // when
        itemService.getById(id);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.getById with id: " + testItem.getId()));
    }

    @Test
    void whenGetByIdIsCalledWithNullIdThenLogErrorMessage(CapturedOutput output) {
        // given
        String id = null;
        // when
        itemService.getById(id);
        // then
        assertTrue(output.getOut().contains("ItemService.getById completed with error: id is null"));
    }

    @Test
    void whenGetByIdIsCalledWithValidIdThenLogCompletedSuccessfullyFoundName(CapturedOutput output) {
        // given
        String id = testItem.getId();
        // when
        itemService.getById(id);
        // then
        assertTrue(output.getOut().contains("ItemService.getById completed successfully for id: " + testItem.getId() + ", found name: TestName"));
    }

    @Test
    void whenGetByIdIsCalledWithNonExistentIdThenLogCompletedSuccessfullyButNotFound(CapturedOutput output) {
        // given
        String id = "non-existent-id";
        // when
        itemService.getById(id);
        // then
        assertTrue(output.getOut().contains("ItemService.getById completed successfully but not found for id: non-existent-id"));
    }

    // --- getByIdAsApiResponse tests ---
    @Test
    void whenGetByIdAsApiResponseIsCalledWithValidIdThenLogEnteringMethod(CapturedOutput output) {
        // given
        String id = testItem.getId();
        // when
        itemService.getByIdAsApiResponse(id);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.getByIdAsApiResponse with id: " + testItem.getId()));
    }

    @Test
    void whenGetByIdAsApiResponseIsCalledWithValidIdThenLogCompletedSuccessfully(CapturedOutput output) {
        // given
        String id = testItem.getId();
        // when
        itemService.getByIdAsApiResponse(id);
        // then
        assertTrue(output.getOut().contains("ItemService.getByIdAsApiResponse completed successfully for id: " + testItem.getId()));
    }

    @Test
    void whenGetByIdAsApiResponseIsCalledWithNonExistentIdThenLogErrorMessageNotFound(CapturedOutput output) {
        // given
        String id = "non-existent-id";
        // when
        itemService.getByIdAsApiResponse(id);
        // then
        assertTrue(output.getOut().contains("ItemService.getByIdAsApiResponse completed with error: Not found for id: non-existent-id"));
    }

    // --- createItemAsApiResponse tests ---
    @Test
    void whenCreateItemAsApiResponseIsCalledWithValidItemThenLogEnteringMethod(CapturedOutput output) {
        // given
        Item newItem = new Item(null, "NewName", "NewDesc");
        // when
        itemService.createItemAsApiResponse(newItem);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.createItemAsApiResponse with source name: NewName"));
    }

    @Test
    void whenCreateItemAsApiResponseIsCalledWithNullItemThenLogErrorMessageBadRequest(CapturedOutput output) {
        // given
        Item newItem = null;
        // when
        itemService.createItemAsApiResponse(newItem);
        // then
        assertTrue(output.getOut().contains("ItemService.createItemAsApiResponse completed with error: Bad request"));
    }

    @Test
    void whenCreateItemAsApiResponseIsCalledWithEmptyNameThenLogErrorMessageBadRequest(CapturedOutput output) {
        // given
        Item newItem = new Item(null, "", "Desc");
        // when
        itemService.createItemAsApiResponse(newItem);
        // then
        assertTrue(output.getOut().contains("ItemService.createItemAsApiResponse completed with error: Bad request"));
    }

    @Test
    void whenCreateItemAsApiResponseIsCalledWithValidItemThenLogCompletedSuccessfullySavedId(CapturedOutput output) {
        // given
        Item newItem = new Item(null, "NewName", "NewDesc");
        // when
        itemService.createItemAsApiResponse(newItem);
        // then
        assertTrue(output.getOut().contains("ItemService.createItemAsApiResponse completed successfully, saved id:"));
    }

    // --- getAllAsApiResponse tests ---
    @Test
    void whenGetAllAsApiResponseIsCalledThenLogEnteringMethod(CapturedOutput output) {
        // given
        // nothing to setup
        // when
        itemService.getAllAsApiResponse();
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.getAllAsApiResponse"));
    }

    @Test
    void whenGetAllAsApiResponseIsCalledThenLogCompletedSuccessfully(CapturedOutput output) {
        // given
        // nothing to setup
        // when
        itemService.getAllAsApiResponse();
        // then
        assertTrue(output.getOut().contains("ItemService.getAllAsApiResponse completed successfully with 1 items"));
    }

    // --- deleteItemAsApiResponse tests ---
    @Test
    void whenDeleteItemAsApiResponseIsCalledWithValidIdThenLogEnteringMethod(CapturedOutput output) {
        // given
        String id = testItem.getId();
        // when
        itemService.deleteItemAsApiResponse(id);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.deleteItemAsApiResponse with id: " + testItem.getId()));
    }

    @Test
    void whenDeleteItemAsApiResponseIsCalledWithValidIdThenLogCompletedSuccessfully(CapturedOutput output) {
        // given
        String id = testItem.getId();
        // when
        itemService.deleteItemAsApiResponse(id);
        // then
        assertTrue(output.getOut().contains("ItemService.deleteItemAsApiResponse completed successfully for id: " + testItem.getId()));
    }

    @Test
    void whenDeleteItemAsApiResponseIsCalledWithNonExistentIdThenLogErrorMessageNotFound(CapturedOutput output) {
        // given
        String id = "non-existent-id";
        // when
        itemService.deleteItemAsApiResponse(id);
        // then
        assertTrue(output.getOut().contains("ItemService.deleteItemAsApiResponse completed with error: Not found to delete for id: non-existent-id"));
    }

    // --- updateItemAsApiResponse tests ---
    @Test
    void whenUpdateItemAsApiResponseIsCalledWithValidIdThenLogEnteringMethod(CapturedOutput output) {
        // given
        String id = testItem.getId();
        Item updateData = new Item(null, "UpdatedName", "");
        // when
        itemService.updateItemAsApiResponse(id, updateData);
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.updateItemAsApiResponse with id: " + testItem.getId()));
    }

    @Test
    void whenUpdateItemAsApiResponseIsCalledWithNullDataThenLogErrorMessageBadRequest(CapturedOutput output) {
        // given
        String id = testItem.getId();
        Item updateData = null;
        // when
        itemService.updateItemAsApiResponse(id, updateData);
        // then
        assertTrue(output.getOut().contains("ItemService.updateItemAsApiResponse completed with error: Bad request"));
    }

    @Test
    void whenUpdateItemAsApiResponseIsCalledWithNonExistentIdThenLogErrorMessageNotFound(CapturedOutput output) {
        // given
        String id = "non-existent-id";
        Item updateData = new Item(null, "UpdatedName", "");
        // when
        itemService.updateItemAsApiResponse(id, updateData);
        // then
        assertTrue(output.getOut().contains("ItemService.updateItemAsApiResponse completed with error: Item not found for update for id: non-existent-id"));
    }

    @Test
    void whenUpdateItemAsApiResponseIsCalledWithValidIdThenLogCompletedSuccessfully(CapturedOutput output) {
        // given
        String id = testItem.getId();
        Item updateData = new Item(null, "UpdatedName", "");
        // when
        itemService.updateItemAsApiResponse(id, updateData);
        // then
        assertTrue(output.getOut().contains("ItemService.updateItemAsApiResponse completed successfully for id: " + testItem.getId()));
    }

    // --- deleteAllItemsAsApiResponse tests ---
    @Test
    void whenDeleteAllItemsAsApiResponseIsCalledThenLogEnteringMethod(CapturedOutput output) {
        // given
        // nothing to setup
        // when
        itemService.deleteAllItemsAsApiResponse();
        // then
        assertTrue(output.getOut().contains("Entering method: ItemService.deleteAllItemsAsApiResponse"));
    }

    @Test
    void whenDeleteAllItemsAsApiResponseIsCalledThenLogCompletedSuccessfully(CapturedOutput output) {
        // given
        // nothing to setup
        // when
        itemService.deleteAllItemsAsApiResponse();
        // then
        assertTrue(output.getOut().contains("ItemService.deleteAllItemsAsApiResponse completed successfully"));
    }
}
