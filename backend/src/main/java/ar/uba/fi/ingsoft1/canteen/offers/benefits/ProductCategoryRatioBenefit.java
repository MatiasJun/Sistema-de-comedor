package ar.uba.fi.ingsoft1.canteen.offers.benefits;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import ar.uba.fi.ingsoft1.canteen.orders.Order;
import ar.uba.fi.ingsoft1.canteen.orders.OrderItem;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;

@Getter
public class ProductCategoryRatioBenefit implements OfferBenefit {
    private final String productCategory;
    private final Integer take;
    private final Integer pay;

    @JsonCreator
    public ProductCategoryRatioBenefit(
            @JsonProperty("productCategory") String productCategory,
            @JsonProperty("take") Integer take,
            @JsonProperty("pay") Integer pay) {
        this.productCategory = productCategory;
        this.take = take;
        this.pay = pay;
    }

    @Override
    public Float calculateDiscount(Order order) {
        // Get all items from the specified category
        var categoryItems = order.findProductItem(productCategory);

        // Group by product ID (each product is evaluated independently)
        Map<Long, OrderItem> itemsByProductId = categoryItems.stream()
                .collect(Collectors.toMap(
                        item -> item.getProduct().getId(),
                        item -> item,
                        (existing, replacement) -> existing // In case of duplicate, keep first
                ));

        float totalDiscount = 0.0f;

        // Calculate discount for each product ID separately
        for (OrderItem item : itemsByProductId.values()) {
            int quantity = item.getQuantity();
            float unitPrice = item.getProduct().getPrice();

            // Calculate how many complete groups we have
            int completeGroups = quantity / take;

            // Each group gives us (take - pay) free items
            int freeItemsPerGroup = take - pay;

            // Total discount for this product
            float discountForProduct = completeGroups * freeItemsPerGroup * unitPrice;

            totalDiscount += discountForProduct;
        }

        return totalDiscount;
    }
}
