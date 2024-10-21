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

    @ParameterizedTest
    @CsvSource({
            "4.7 , 5 ",
            "3.12 , 3 ",
            "7.3 , 5 ",
            "-1 , -1"
    })
    void rating_max_star_test_returns_expected_value(float overall, float excepted) {
        rating.overall = overall;
        assertTrue(rating.getStarCount() == excepted);
    }
}