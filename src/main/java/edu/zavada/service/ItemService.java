package edu.zavada.service;

import edu.zavada.model.Item;
import edu.zavada.repository.ItemRepository;
import edu.zavada.request.ItemPageRequest;
import edu.zavada.response.ApiResponse;
import edu.zavada.response.BaseMetaData;
import edu.zavada.response.PaginationMetaData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ItemService {
    private final ItemRepository itemRepository;

    @Autowired
    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<Item> getAll() {
        log.info("Entering method: ItemService.getAll");
        List<Item> items = itemRepository.findAll();
        log.info("ItemService.getAll completed successfully, found {} items", items.size());
        return items;
    }

    public ApiResponse<PaginationMetaData, Item> getItemsPage(ItemPageRequest request) {
        if (request != null) {
            log.info("Entering method: ItemService.getItemsPage with request: page={}, size={}", request.getPage(), request.getSize());
        } else {
            log.info("Entering method: ItemService.getItemsPage with request: null");
        }
        
        if (request == null) {
            log.warn("ItemService.getItemsPage completed with error: Request cannot be null");
            return new ApiResponse<>(new PaginationMetaData(false, 400, "Request cannot be null", 0, 0, 0, 0, true, true), new ArrayList<>());
        }
        if (request.getPage() < 0 || request.getSize() <= 0) {
            log.warn("ItemService.getItemsPage completed with error: Invalid page {} or size {}", request.getPage(), request.getSize());
            return new ApiResponse<>(new PaginationMetaData(false, 400, "Page number must be non-negative and size must be positive", 0, 0, 0, 0, true, true), new ArrayList<>());
        }

        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        Page<Item> page = itemRepository.findAll(pageable);

        if (page.isEmpty()) {
            log.info("ItemService.getItemsPage completed successfully: The list is empty");
            return new ApiResponse<>(new PaginationMetaData(true, 200, "The list is empty", 
                    page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), 
                    page.isFirst(), page.isLast()), new ArrayList<>());
        }

        PaginationMetaData meta = new PaginationMetaData(
                true, 200, null,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );

        log.info("ItemService.getItemsPage completed successfully for page {}", page.getNumber());
        return new ApiResponse<>(meta, page.getContent());
    }

    public Item getById(String id) {
        log.info("Entering method: ItemService.getById with id: {}", id);
        if (id == null) {
            log.warn("ItemService.getById completed with error: id is null");
            return null;
        }
        Item item = itemRepository.findById(id).orElse(null);
        if (item != null) {
            log.info("ItemService.getById completed successfully for id: {}, found name: {}", id, item.getName());
        } else {
            log.info("ItemService.getById completed successfully but not found for id: {}", id);
        }
        return item;
    }

    public ApiResponse<BaseMetaData, Item> getByIdAsApiResponse(String id) {
        log.info("Entering method: ItemService.getByIdAsApiResponse with id: {}", id);
        Item item = getById(id);
        if (item != null) {
            log.info("ItemService.getByIdAsApiResponse completed successfully for id: {}", id);
            return new ApiResponse<>(new BaseMetaData(true, 200, null), List.of(item));
        } else {
            log.warn("ItemService.getByIdAsApiResponse completed with error: Not found for id: {}", id);
            return new ApiResponse<>(new BaseMetaData(false, 404, "Not found"), new ArrayList<>());
        }
    }

    public ApiResponse<BaseMetaData, Item> createItemAsApiResponse(Item source) {
        log.info("Entering method: ItemService.createItemAsApiResponse with source name: {}", source != null ? source.getName() : "null");
        if (source == null || source.getName() == null || source.getName().isEmpty()) {
            log.warn("ItemService.createItemAsApiResponse completed with error: Bad request");
            return new ApiResponse<>(new BaseMetaData(false, 400, "Bad request: invalid item"), new ArrayList<>());
        }
        Item saved = itemRepository.save(source);
        log.info("ItemService.createItemAsApiResponse completed successfully, saved id: {}", saved.getId());
        return new ApiResponse<>(new BaseMetaData(true, 201, null), List.of(saved));
    }
    
    public ApiResponse<BaseMetaData, Item> getAllAsApiResponse() {
        log.info("Entering method: ItemService.getAllAsApiResponse");
        List<Item> items = getAll();
        log.info("ItemService.getAllAsApiResponse completed successfully with {} items", items.size());
        return new ApiResponse<>(new BaseMetaData(true, 200, null), items);
    }

    public ApiResponse<BaseMetaData, Item> deleteItemAsApiResponse(String id) {
        log.info("Entering method: ItemService.deleteItemAsApiResponse with id: {}", id);
        Item item = getById(id);
        if (item != null) {
            itemRepository.deleteById(id);
            log.info("ItemService.deleteItemAsApiResponse completed successfully for id: {}", id);
            return new ApiResponse<>(new BaseMetaData(true, 200, null), List.of(item));
        } else {
            log.warn("ItemService.deleteItemAsApiResponse completed with error: Not found to delete for id: {}", id);
            return new ApiResponse<>(new BaseMetaData(false, 404, "Not found to delete"), new ArrayList<>());
        }
    }

    public ApiResponse<BaseMetaData, Item> updateItemAsApiResponse(String id, Item updatedData) {
        log.info("Entering method: ItemService.updateItemAsApiResponse with id: {}", id);
        if (updatedData == null || updatedData.getName() == null || updatedData.getName().isEmpty()) {
            log.warn("ItemService.updateItemAsApiResponse completed with error: Bad request");
            return new ApiResponse<>(new BaseMetaData(false, 400, "Bad request: invalid item data for update"), new ArrayList<>());
        }

        Item existing = getById(id);
        if (existing != null) {
            existing.setName(updatedData.getName());
            existing.setDescription(updatedData.getDescription());
            Item saved = itemRepository.save(existing);
            log.info("ItemService.updateItemAsApiResponse completed successfully for id: {}", id);
            return new ApiResponse<>(new BaseMetaData(true, 200, null), List.of(saved));
        } else {
            log.warn("ItemService.updateItemAsApiResponse completed with error: Item not found for update for id: {}", id);
            return new ApiResponse<>(new BaseMetaData(false, 404, "Item not found for update"), new ArrayList<>());
        }
    }

    public ApiResponse<BaseMetaData, Item> deleteAllItemsAsApiResponse() {
        log.info("Entering method: ItemService.deleteAllItemsAsApiResponse");
        itemRepository.deleteAll();
        log.info("ItemService.deleteAllItemsAsApiResponse completed successfully");
        return new ApiResponse<>(new BaseMetaData(true, 200, "All items deleted"), new ArrayList<>());
    }
}
