package cz.muni.fi.pb175.regsys;

import cz.muni.fi.pb175.regsys.storage.DogRepository;
import cz.muni.fi.pb175.regsys.storage.UserBase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public final class MainTest {
    @Test
    void example() {
        assertThat(Integer.MAX_VALUE)
                .as("This test should always pass")
                .isEqualTo(2_147_483_647);
    }

    @Test
    void testUserBase() {
        UserBase ub = UserBase.load();
        assertThat(ub).isNotNull();
        assertThat(ub.getCurrentUser()).isEqualTo(null);

        assertThat(ub.findAll(e -> false)).isEmpty();
        assertThat(ub.findAll(u -> true)).isNotEmpty();

        assertThat(ub.hasUser("Admin")).isTrue();
        assertThat(ub.hasUser("Michal Pitner")).isTrue();
    }

    @Test
    void testDogRepository() {
        DogRepository dogRepo = DogRepository.load();
        assertThat(dogRepo).isNotNull();

        assertThat(dogRepo.getEntities()).isNotEmpty();
    }
}
