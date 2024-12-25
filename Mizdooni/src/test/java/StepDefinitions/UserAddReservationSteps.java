package StepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import mizdooni.model.Reservation;
import mizdooni.model.Restaurant;
import mizdooni.model.User;
import java.time.LocalDateTime;
import static org.junit.Assert.assertEquals;


public class UserAddReservationSteps {


    private User user;
    private Restaurant restaurant;
    private Reservation reservation;

    @Given("a user with username {string} and email {string}")
    public void aUserWithUsernameAndEmail(String username, String email) {
        user = new User(username, "EOT-x", email, null, User.Role.client);
    }

    @Given("a restaurant named {string}")
    public void aRestaurantNamed(String restaurantName) {
        restaurant = new Restaurant(restaurantName, user, "Fast Food", null, null,
                "The symbol of Capitalism", null, null);
    }

    @Given("the user wants to reserve a table for a time one hour from now")
    public void theUserWantsToReserveATableForATimeOneHourFromNow() {
        LocalDateTime reservationTime = LocalDateTime.now().plusHours(1);
        reservation = new Reservation(user, restaurant, null, reservationTime);
    }

    @When("the user adds the reservation")
    public void theUserAddsTheReservation() {
        user.addReservation(reservation);
    }

    @Then("the user should have exactly {int} reservation")
    public void theUserShouldHaveExactlyReservation(int reservationCount) {
        assertEquals(reservationCount, user.getReservations().size());
    }

    @Then("the reservation should match the created reservation")
    public void theReservationShouldMatchTheCreatedReservation() {
        assertEquals(reservation, user.getReservations().get(0));
    }
}


