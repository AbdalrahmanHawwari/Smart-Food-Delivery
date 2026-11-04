
package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserProfile;
import java.util.Optional;

//Defines the contract for retrieving user profile information.
 
public interface UserProfileRepository {

    Optional<UserProfile> findById(int userId, String accountType);
}
