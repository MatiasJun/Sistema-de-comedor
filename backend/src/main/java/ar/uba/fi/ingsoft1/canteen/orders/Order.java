package ar.uba.fi.ingsoft1.canteen.orders;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import ar.uba.fi.ingsoft1.canteen.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity(name = "orders")
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, insertable = true, updatable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "datetime", nullable = false)
    private LocalDateTime datetime;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    // ✅ Combos con cantidad
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderComboItem> comboItems = new ArrayList<>();

    // ✅ Ofertas con cantidad
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderOfferItem> offerItems = new ArrayList<>();

    public Order(Long userId, LocalDateTime hour) {
        this.userId = userId;
        this.datetime = hour;
        this.status = OrderStatus.PENDING;
    }

    public void setComboItems(List<OrderComboItem> comboItems) {
        this.comboItems = comboItems;
    }

    public void setOfferItems(List<OrderOfferItem> offerItems) {
        this.offerItems = offerItems;
    }

    public List<OrderComboItem> getComboItems() {
        return comboItems;
    }

    public List<OrderOfferItem> getOfferItems() {
        return offerItems;
    }

    // 👇 Métodos derivados para acceder directamente a Combos y Offers
    public List<ar.uba.fi.ingsoft1.canteen.combos.Combo> getCombos() {
        return comboItems.stream()
                .map(OrderComboItem::getCombo)
                .toList();
    }

    public List<ar.uba.fi.ingsoft1.canteen.offers.Offer> getOffers() {
        return offerItems.stream()
                .map(OrderOfferItem::getOffer)
                .toList();
    }

    @Getter
    private LocalDateTime timeCreated;

    public Double getSubtotal() {
        return items.stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum()
                +
                comboItems.stream()
                        .mapToDouble(ci -> ci.getCombo().getPrice() * ci.getQuantity())
                        .sum();
    }

    public Double getTotalAmount() {
        Double total = getSubtotal();

        for (OrderOfferItem oi : offerItems) {
            Double discount = oi.getOffer().calculateDiscount(this);
            total -= discount;
        }

        return total;
    }

    public Optional<OrderComboItem> findComboItem(Long comboId) {
        return comboItems.stream()
                .filter(ci -> ci.getCombo().getId().equals(comboId))
                .findFirst();
    }

    public Optional<OrderItem> findProductItem(Long productId) {
        return items.stream()
                .filter(ii -> ii.getProduct().getId().equals(productId))
                .findFirst();
    }

    public List<OrderItem> findProductItem(String productCategory) {
        return items.stream()
                .filter(ii -> ii.getProduct().getCategory().equals(productCategory))
                .toList();
    }

}
