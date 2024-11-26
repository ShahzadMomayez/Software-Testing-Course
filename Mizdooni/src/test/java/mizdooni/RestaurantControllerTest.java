package mizdooni;

import com.fasterxml.jackson.databind.ObjectMapper;
import mizdooni.controllers.RestaurantController;
import mizdooni.model.Address;
import mizdooni.model.Restaurant;
import mizdooni.model.RestaurantSearchFilter;
import mizdooni.response.PagedList;
import mizdooni.response.ResponseException;
import mizdooni.service.RestaurantService;
import mizdooni.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebMvcTest(RestaurantController.class)
class RestaurantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RestaurantService restaurantService;
    @MockBean
    private UserService userService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void test()
    {

    }
    @Test
    void testGetRestaurantSuccess() throws Exception {
        int restaurantId = 1;
        Restaurant restaurant = new Restaurant("Test Restaurant", null, "Fast Food",
                LocalTime.of(8, 0), LocalTime.of(22, 0), "Description",
                new Address("Country", "City", "Street"), "imageLink");

        Mockito.when(restaurantService.getRestaurant(restaurantId)).thenReturn(restaurant);

        mockMvc.perform(get("/restaurants/{restaurantId}", restaurantId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant found"))
                .andExpect(jsonPath("$.data.name").value("Test Restaurant"))
                .andExpect(jsonPath("$.data.type").value("Fast Food"));
    }
    @Test
    void testGetRestaurantsSuccess() throws Exception {
        PagedList<Restaurant> pagedRestaurants = new PagedList<>(
                List.of(new Restaurant("Restaurant A", null, "Type A",
                        LocalTime.of(9, 0), LocalTime.of(21, 0), "Description A",
                        new Address("Country A", "City A", "Street A"), "imageLinkA")),
                1, 10);

        Mockito.when(restaurantService.getRestaurants(Mockito.anyInt(), Mockito.any(RestaurantSearchFilter.class)))
                .thenReturn(pagedRestaurants);

        mockMvc.perform(get("/restaurants")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurants listed"))
                .andExpect(jsonPath("$.data.pageList[0].name").value("Restaurant A"));
    }
    @Test
    void testAddRestaurantSuccess() throws Exception {
        Map<String, Object> requestBody = Map.of(
                "name", "New Restaurant",
                "type", "Fine Dining",
                "startTime", "10:00",
                "endTime", "22:00",
                "description", "A fancy restaurant",
                "image", "imageLink",
                "address", Map.of("country", "Country", "city", "City", "street", "Street")
        );

        Mockito.when(restaurantService.addRestaurant(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(LocalTime.class),
                Mockito.any(LocalTime.class),
                Mockito.anyString(),
                Mockito.any(Address.class),
                Mockito.anyString()
        )).thenReturn(1);

        mockMvc.perform(post("/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant added"))
                .andExpect(jsonPath("$.data").value(1));
    }
    @Test
    void testValidateRestaurantNameSuccess() throws Exception {
        String name = "Unique Restaurant";

        Mockito.when(restaurantService.restaurantExists(name)).thenReturn(false);

        mockMvc.perform(get("/validate/restaurant-name")
                        .param("data", name))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant name is available"));
    }

    @Test
    void testValidateRestaurantNameConflict() throws Exception {
        String name = "Taken Restaurant";

        Mockito.when(restaurantService.restaurantExists(name)).thenReturn(true);

        mockMvc.perform(get("/validate/restaurant-name")
                        .param("data", name))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("restaurant name is taken"));
    }
    @Test
    void testGetRestaurantTypesSuccess() throws Exception {
        Set<String> types = Set.of("Fast Food", "Fine Dining");

        Mockito.when(restaurantService.getRestaurantTypes()).thenReturn(types);

        mockMvc.perform(get("/restaurants/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant types"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0]").value("Fast Food"));
    }
    @Test
    void testGetRestaurantLocationsSuccess() throws Exception {
        Map<String, Set<String>> locations = Map.of(
                "CountryA", Set.of("CityA1", "CityA2"),
                "CountryB", Set.of("CityB1")
        );

        Mockito.when(restaurantService.getRestaurantLocations()).thenReturn(locations);

        mockMvc.perform(get("/restaurants/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant locations"))
                .andExpect(jsonPath("$.data.CountryA[0]").value("CityA1"));
    }
    @Test
    void testGetRestaurantNotFound() throws Exception {
        int restaurantId = 999;
        Mockito.doThrow(new ResponseException(HttpStatus.NOT_FOUND, "restaurant not found"))
                .when(restaurantService).getRestaurant(restaurantId);

        mockMvc.perform(get("/restaurants/{restaurantId}", restaurantId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("restaurant not found"));
    }

    @Test
    void testAddRestaurantMissingParams() throws Exception {
        Map<String, Object> requestBody = Map.of(
                "name", "Incomplete Restaurant"
                // Missing other required fields
        );

        mockMvc.perform(post("/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("parameters missing"));
    }
    @Test
    void testAddRestaurantInvalidTimeFormat() throws Exception {
        Map<String, Object> requestBody = Map.of(
                "name", "Invalid Time Restaurant",
                "type", "Fast Food",
                "startTime", "invalid-time-format",
                "endTime", "22:00",
                "description", "Invalid time",
                "address", Map.of("country", "Country", "city", "City", "street", "Street")
        );

        mockMvc.perform(post("/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("bad parameter type"));
    }
    @Test
    void testValidateRestaurantNameIsDuplicate() throws Exception {
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        mockMvc.perform(get("/validate/restaurant-name").param("data", ""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("restaurant name is taken"));
    }
    @Test
    void testGetRestaurantTypesEmpty() throws Exception {
        Mockito.when(restaurantService.getRestaurantTypes()).thenReturn(Set.of());

        mockMvc.perform(get("/restaurants/types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant types"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void testGetRestaurantLocationsEmpty() throws Exception {
        Mockito.when(restaurantService.getRestaurantLocations()).thenReturn(Map.of());

        mockMvc.perform(get("/restaurants/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant locations"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void testAddRestaurantLargeDescription() throws Exception {
        String largeDescription = "A".repeat(1000);
        Map<String, Object> requestBody = Map.of(
                "name", "Large Description Restaurant",
                "type", "Buffet",
                "startTime", "09:00",
                "endTime", "23:00",
                "description", largeDescription,
                "image", "imageLink",
                "address", Map.of("country", "Country", "city", "City", "street", "Street")
        );

        mockMvc.perform(post("/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("restaurant added"));
    }
    @Test
    void testInvalidEndpoint() throws Exception {
        mockMvc.perform(get("/nonexistent-endpoint"))
                .andExpect(status().isNotFound());
    }




}
