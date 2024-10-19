package mizdooni;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.After;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mizdooni.model.Rating;

public class RatingTest {
    private Rating rating;

    @BeforeEach
    void before_each() {
        rating = new Rating();
    }

    @Test
    void test_get_star_count_below_five() {
        rating.overall = 4.7;
        assertEquals(5, rating.getStarCount(), "Rating 4.7 should return 5 stars");
    }

    @Test
    void test_make_the_star_count_rounded() {
        rating.overall = 3.12;
        assertEquals(3, rating.getStarCount());
    }

    @Test
    void test_get_star_count_above_five() {
        rating.overall = 7.3;
        assertEquals(5, rating.getStarCount());
    }

     @After
    void remove_test_tail()
    {
        rating  = null;
    }
}
