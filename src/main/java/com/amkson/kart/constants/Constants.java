package com.amkson.kart.constants;

/**
 * Application constants.
 * This class contains all string constants used throughout the application
 * to avoid magic strings and improve maintainability.
 */
public final class Constants {

  // Private constructor to prevent instantiation
  private Constants() {
    throw new UnsupportedOperationException("Constants class cannot be instantiated");
  }

  // API Path Constants
  public static final String API_BASE_PATH = "/api";
  public static final String ITEMS_PATH = "/items";
  public static final String ORDERS_PATH = "/order";

  // HTTP Methods
  public static final String GET_METHOD = "GET";
  public static final String POST_METHOD = "POST";
  public static final String PUT_METHOD = "PUT";
  public static final String DELETE_METHOD = "DELETE";

  // Content Types
  public static final String APPLICATION_JSON = "application/json";
  public static final String CONTENT_TYPE_HEADER = "Content-Type";

  // Error Messages
  public static final String ITEM_NOT_FOUND = "Item not found with id: ";
  public static final String ORDER_NOT_FOUND = "Order not found with id: ";
  public static final String INVALID_ITEM_ID = "Invalid item ID provided";
  public static final String INVALID_ORDER_ID = "Invalid order ID provided";
  public static final String ITEM_ID_REQUIRED = "Item ID is required";
  public static final String ORDER_ID_REQUIRED = "Order ID is required";
  public static final String TITLE_REQUIRED = "Item title is required";
  public static final String DESCRIPTION_REQUIRED = "Item description is required";
  public static final String PRICE_REQUIRED = "Item price is required";
  public static final String ORDER_ITEMS_REQUIRED = "Order must contain at least one item";
  public static final String NO_ITEMS_AVAILABLE = "No items available to create order";
  public static final String INVALID_QUANTITY = "Quantity must be greater than 0";
  public static final String ITEM_ALREADY_EXISTS = "Item with this title already exists";

  // Success Messages
  public static final String ITEM_CREATED_SUCCESSFULLY = "Item created successfully";
  public static final String ITEM_UPDATED_SUCCESSFULLY = "Item updated successfully";
  public static final String ITEM_DELETED_SUCCESSFULLY = "Item deleted successfully";
  public static final String ORDER_CREATED_SUCCESSFULLY = "Order created successfully";
  public static final String ORDER_UPDATED_SUCCESSFULLY = "Order updated successfully";
  public static final String ORDER_DELETED_SUCCESSFULLY = "Order deleted successfully";
  public static final String ITEMS_GENERATED_SUCCESSFULLY = "Sample items generated successfully";

  // Validation Messages
  public static final String UUID_FORMAT_INVALID = "Invalid UUID format";
  public static final String PRICE_FORMAT_INVALID = "Invalid price format";
  public static final String TITLE_TOO_LONG = "Title cannot exceed 255 characters";
  public static final String DESCRIPTION_TOO_LONG = "Description cannot exceed 1000 characters";

  // Database Field Names
  public static final String ID_FIELD = "id";
  public static final String TITLE_FIELD = "title";
  public static final String DESCRIPTION_FIELD = "description";
  public static final String PRICE_FIELD = "price";
  public static final String CHECKOUT_FIELD = "checkout";
  public static final String ORDER_ID_FIELD = "orderId";
  public static final String ITEM_ID_FIELD = "itemId";
  public static final String QUANTITY_FIELD = "quantity";

  // Default Values
  public static final String DEFAULT_PRICE = "0.00";
  public static final int DEFAULT_QUANTITY = 1;
  public static final boolean DEFAULT_CHECKOUT_STATUS = false;

  // Sample Data
  public static final String SAMPLE_ITEM_TITLE_PREFIX = "title";
  public static final String SAMPLE_ITEM_DESCRIPTION_PREFIX = "Desc";
  public static final int SAMPLE_ITEMS_COUNT = 6;

  // Logging Messages
  public static final String LOG_ITEM_CREATION = "Creating new item: {}";
  public static final String LOG_ITEM_UPDATE = "Updating item with id: {}";
  public static final String LOG_ITEM_DELETION = "Deleting item with id: {}";
  public static final String LOG_ORDER_CREATION = "Creating new order";
  public static final String LOG_ORDER_UPDATE = "Updating order with id: {}";
  public static final String LOG_ORDER_DELETION = "Deleting order with id: {}";
  public static final String LOG_SAMPLE_DATA_GENERATION = "Generating {} sample items";

  // Cache Keys (if caching is implemented later)
  public static final String ITEMS_CACHE_KEY = "items";
  public static final String ORDERS_CACHE_KEY = "orders";
  public static final String ITEM_CACHE_KEY_PREFIX = "item:";
  public static final String ORDER_CACHE_KEY_PREFIX = "order:";

  // Pagination Constants (if pagination is implemented later)
  public static final String PAGE_PARAM = "page";
  public static final String SIZE_PARAM = "size";
  public static final String SORT_PARAM = "sort";
  public static final int DEFAULT_PAGE_SIZE = 20;
  public static final int MAX_PAGE_SIZE = 100;

  // Time Constants
  public static final String UTC_TIMEZONE = "UTC";
  public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
}
