package mizdooni;

import com.fasterxml.jackson.databind.ObjectMapper;
import mizdooni.controllers.TableController;
import mizdooni.model.Address;
import mizdooni.model.Restaurant;
import mizdooni.model.Table;
import mizdooni.model.User;
import mizdooni.response.ResponseException;
import mizdooni.service.RestaurantService;
import mizdooni.service.TableService;
import mizdooni.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = TableController.class)
class TableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RestaurantService restaurantService;

    @MockBean
    private TableService tableService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;
    private Restaurant restaurant;
    private User manger;
    @BeforeEach
    void setup()
    {
        manger = new User("test","test","hatef.1234@gmail.com",new Address("","",""), User.Role.manager);
        restaurant = new Restaurant("test",manger,"test", LocalTime.now(),LocalTime.now().minusHours(-6),"",new Address("","",""),"");
    }
    @Test
    void test()
    {

    }
    @Test
    void testGetTablesSuccess() throws Exception {
        // Mock data
        List<Table> mockTables = List.of(
                new Table(1, 1, 4), // Table 1 for restaurant ID 1 with 4 seats
                new Table(2, 1, 6)  // Table 2 for restaurant ID 1 with 6 seats
        );        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        Mockito.when(tableService.getTables(1)).thenReturn(mockTables);

        // Perform GET request
        mockMvc.perform(get("/tables/1"))
                .andExpect(content().contentType("application/json"))  // Assert Content type
                .andExpect(jsonPath("$.timestamp").isNotEmpty())  // Assert timestamp exists
                .andExpect(jsonPath("$.status").value(200))  // Assert status field in body
                .andExpect(jsonPath("$.success").value(true))  // Assert success field
                .andExpect(jsonPath("$.message").value("tables listed"))  // Assert message
                .andExpect(jsonPath("$.data[0].tableNumber").value(1))  // Assert first table's number
                .andExpect(jsonPath("$.data[0].seatsNumber").value(4))  // Assert first table's seats
                .andExpect(jsonPath("$.data[1].tableNumber").value(2))  // Assert second table's number
                .andExpect(jsonPath("$.data[1].seatsNumber").value(6))  // Assert second table's seats
                .andExpect(header().string("Content-Type", "application/json"))  // Assert header
                .andExpect(header().stringValues("Vary", "Origin", "Access-Control-Request-Method", "Access-Control-Request-Headers"));
    }

    @Test
    void testAddTableSuccess() throws Exception {
        // Mock behavior
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        Mockito.doNothing().when(tableService).addTable(anyInt() , anyInt());
        Map<String, String> requestBody = Map.of("seatsNumber", "4");

        mockMvc.perform(post("/tables/1",requestBody)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("table added"));
    }

    @Test
    void testAddTableMissingParams() throws Exception {
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        Map<String, String> requestBody = Map.of();

        mockMvc.perform(post("/tables/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("parameters missing"));
    }
///
    @Test
    void testAddTableInvalidSeatsNumber() throws Exception {
        // Mock behavior
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);

        Map<String, String> requestBody = Map.of("seatsNumber", "invalid");

        // Perform POST request
        mockMvc.perform(post("/tables/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("bad parameter type"));
    }
}