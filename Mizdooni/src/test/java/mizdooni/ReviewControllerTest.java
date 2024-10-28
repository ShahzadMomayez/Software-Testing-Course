package mizdooni;

import mizdooni.controllers.ReviewController;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerTest {
    @InjectMocks
    ReviewController reviewController;
}
