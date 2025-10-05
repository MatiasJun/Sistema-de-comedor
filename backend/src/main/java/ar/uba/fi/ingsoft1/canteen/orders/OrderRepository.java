package ar.uba.fi.ingsoft1.canteen.orders;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStudentId(Long studentId);
    List<Order> findByState(String state); // buscamos por el estado del pedido
}
