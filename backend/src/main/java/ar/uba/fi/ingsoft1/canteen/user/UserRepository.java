package ar.uba.fi.ingsoft1.canteen.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByMail(String mail);
    List<User> findByRoleIn(List<Role> roles);
}
