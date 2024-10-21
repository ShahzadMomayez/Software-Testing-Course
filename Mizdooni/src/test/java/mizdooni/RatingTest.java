package mizdooni;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.After;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import mizdooni.model.Rating;

public class RatingTest {
    private Rating rating;
    @BeforeEach
    void before_each() {
        rating = new Rating();
    }

<<<<<<< HEAD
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
=======
    @ParameterizedTest
    @CsvSource ({
        "4.7 , 5 ",
        "3.12 , 3 ",
        "7.3 , 5 "
    })
    void RatingParameterizedTest(float overall ,  float excepted)
>>>>>>> 62875eecedeb86bed7c181a764d0ef8ff13670bb
    {
        rating.overall= overall;
        assertTrue(rating.getStarCount()==excepted);
    }
}