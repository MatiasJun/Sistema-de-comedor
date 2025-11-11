package ar.uba.fi.ingsoft1.canteen.orders;

import ar.uba.fi.ingsoft1.canteen.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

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

    @Column(name = "hour", nullable = false)
    private LocalDateTime hour;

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
        this.hour = hour;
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

    public Double getTotal() {
        return items.stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum();
    }
}
