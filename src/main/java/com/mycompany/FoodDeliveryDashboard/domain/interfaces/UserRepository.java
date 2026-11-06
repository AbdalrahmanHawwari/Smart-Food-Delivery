
package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserCredentials;
import java.util.Optional;

public interface UserRepository {

    Optional<UserCredentials> findEmployeeByEmail(String email);

    Optional<UserCredentials> findCustomerByEmail(String email);
}
