
package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import java.util.Optional;

public interface UserRepository {

    Optional<AuthenticatedUser> findEmployeeByCredentials(
            String email, String password);

    Optional<AuthenticatedUser> findCustomerByCredentials(
            String email, String password);
}
