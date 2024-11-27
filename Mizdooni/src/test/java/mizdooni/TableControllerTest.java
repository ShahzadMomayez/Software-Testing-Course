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
import org.springframework.http.HttpStatus;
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
    void setup() {
        manger = new User("test", "test", "hatef.1234@gmail.com", new Address("", "", ""), User.Role.manager);
        restaurant = new Restaurant("test", manger, "test", LocalTime.now(), LocalTime.now().minusHours(-6), "", new Address("", "", ""), "");
    }


    @Test
    void testGetTablesSuccess() throws Exception {

        List<Table> mockTables = List.of(
                new Table(1, 1, 4),
                new Table(2, 1, 6)
        );
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        Mockito.when(tableService.getTables(1)).thenReturn(mockTables);

        mockMvc.perform(get("/tables/1"))
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("tables listed"))
                .andExpect(jsonPath("$.data[0].tableNumber").value(1))
                .andExpect(jsonPath("$.data[0].seatsNumber").value(4))
                .andExpect(jsonPath("$.data[1].tableNumber").value(2))
                .andExpect(jsonPath("$.data[1].seatsNumber").value(6))
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(header().stringValues("Vary", "Origin", "Access-Control-Request-Method", "Access-Control-Request-Headers"));
    }

    @Test
    void testAddTableSuccess() throws Exception {

        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        Mockito.doNothing().when(tableService).addTable(anyInt(), anyInt());
        Map<String, String> requestBody = Map.of("seatsNumber", "4");

        mockMvc.perform(post("/tables/1", requestBody)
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

    @Test
    void testAddTableInvalidSeatsNumber() throws Exception {

        Mockito.when(restaurantService.restaurantExists(anyString())).thenReturn(true);
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);

        Map<String, String> requestBody = Map.of("seatsNumber", "invalid");


        mockMvc.perform(post("/tables/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("bad parameter type"));
    }

    @Test
    void testGetTablesForNonExistentRestaurant() throws Exception {
        int restaurantId = 999;
        Mockito.doThrow(new ResponseException(HttpStatus.NOT_FOUND, "restaurant not found"))
                .when(restaurantService).getRestaurant(restaurantId);

        mockMvc.perform(get("/tables/{restaurantId}", restaurantId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("restaurant not found"));
    }
    @Test
    void testGetTablesEmptyList() throws Exception {
        int restaurantId = 1;
        Mockito.when(tableService.getTables(restaurantId)).thenReturn(List.of());
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        mockMvc.perform(get("/tables/{restaurantId}", restaurantId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("tables listed"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void testAddTableInvalidParamType() throws Exception {
        int restaurantId = 1;
        Map<String, String> requestBody = Map.of("seatsNumber", "invalid_number");
        Mockito.when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        mockMvc.perform(post("/tables/{restaurantId}", restaurantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("bad parameter type"));
    }
    @Test
    void testAddTableToNonExistentRestaurant() throws Exception {
        int restaurantId = 999;
        Map<String, String> requestBody = Map.of("seatsNumber", "4");

        Mockito.doThrow(new ResponseException(HttpStatus.NOT_FOUND, "restaurant not found"))
                .when(restaurantService).getRestaurant(restaurantId);

        mockMvc.perform(post("/tables/{restaurantId}", restaurantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("restaurant not found"));
    }



}