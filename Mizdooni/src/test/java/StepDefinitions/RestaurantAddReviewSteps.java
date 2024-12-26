package StepDefinitions;

import io.cucumber.java.en.*;
import mizdooni.model.*;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
public class RestaurantAddReviewSteps {
    private Restaurant restaurant;

    @Given("a restaurant {string} with a manager {string}")
    public void aRestaurantWithManager(String restaurantName, String managerName) {
        User manager = new User(managerName, "password", managerName + "@example.com", null, User.Role.manager);
        restaurant = new Restaurant(restaurantName, manager, "Fine Dining", null, null, "Great ambiance", null, null);
    }

    @Given("a restaurant {string} managed by user {string}")
    public void aRestaurantManagedByUser(String restaurantName, String managerName) {
        User manager = new User(managerName, "password", managerName + "@example.com", null, User.Role.manager);
        restaurant = new Restaurant(restaurantName, manager, "Fine Dining", null, null, "Great ambiance", null, null);
    }

    @Given("the restaurant has a customer {string} who adds a review")
    public void theRestaurantHasACustomerWhoAddsAReview(String customerName) {
        User customer = new User(customerName, "password", customerName + "@example.com", null, User.Role.client);
    }

    @When("the review is added with a rating of {double} for food, {double} for service, {double} for ambiance, and {double} for overall")
    public void theReviewIsAddedWithARating(Double food, Double service, Double ambiance, Double overall) {
        Rating rating = new Rating();
        rating.food = food;
        rating.service = service;
        rating.ambiance = ambiance;
        rating.overall = overall;

        Review review = new Review(new User("Customer", "password", "customer@example.com", null, User.Role.client), rating, "Great place!", LocalDateTime.now());
        restaurant.addReview(review);
    }

    @Then("the restaurant's star count should be {int}")
    public void theRestaurantStarCountShouldBe(int expectedStarCount) {
        assertEquals(expectedStarCount, restaurant.getStarCount());
    }


    @Given("the restaurant has the following reviews with username {string}:")
    public void theRestaurantHasTheFollowingReviews(String username, io.cucumber.datatable.DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps();
        User user = new User(username, "password", username + "@example.com", null, User.Role.client); // Create the user once
        for (Map<String, String> row : rows) {
            double food = Double.parseDouble(row.get("Food"));
            double service = Double.parseDouble(row.get("Service"));
            double ambiance = Double.parseDouble(row.get("Ambiance"));
            double overall = Double.parseDouble(row.get("Overall"));
            String comment = row.get("Comment");

            Rating rating = new Rating();
            rating.food = food;
            rating.service = service;
            rating.ambiance = ambiance;
            rating.overall = overall;

            Review review = new Review(user, rating, comment, LocalDateTime.now());
            restaurant.addReview(review);
            System.out.println("Added review for user: " + user.getUsername());
        }
    }

    @When("I replace the review by {string} with:")
    public void iReplaceTheReviewByWith(String username, io.cucumber.datatable.DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps();
        User user = restaurant.getReviews().stream() // Retrieve the existing user
                .filter(r -> r.getUser().getUsername().equals(username))
                .map(Review::getUser)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User not found in reviews: " + username)); // Throw if user is not found

        for (Map<String, String> row : rows) {
            double food = Double.parseDouble(row.get("Food"));
            double service = Double.parseDouble(row.get("Service"));
            double ambiance = Double.parseDouble(row.get("Ambiance"));
            double overall = Double.parseDouble(row.get("Overall"));
            String comment = row.get("Comment");

            Rating rating = new Rating();
            rating.food = food;
            rating.service = service;
            rating.ambiance = ambiance;
            rating.overall = overall;

            Review updatedReview = new Review(user, rating, comment, LocalDateTime.now());
            restaurant.addReview(updatedReview); // Replace the review for the existing user
            System.out.println("Replaced review for user: " + user.getUsername());
        }
    }

    @Then("the restaurant should have {int} review")
    public void theRestaurantShouldHaveReview(Integer expectedCount) {
       assertEquals(expectedCount.intValue(), restaurant.getReviews().size());
    }

    @Then("the reviews should include:")
    public void theReviewsShouldInclude(io.cucumber.datatable.DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps();
        for (Map<String, String> row : rows) {
            String username = row.get("User");
            double food = Double.parseDouble(row.get("Food"));
            double service = Double.parseDouble(row.get("Service"));
            double ambiance = Double.parseDouble(row.get("Ambiance"));
            double overall = Double.parseDouble(row.get("Overall"));
            String comment = row.get("Comment");

            boolean found = restaurant.getReviews().stream().anyMatch(review ->
                    review.getUser().getUsername().equals(username) &&
                            review.getRating().food == food &&
                            review.getRating().service == service &&
                            review.getRating().ambiance == ambiance &&
                            review.getRating().overall == overall
            );

            assertTrue("review was found", found);
        }
    }



}
