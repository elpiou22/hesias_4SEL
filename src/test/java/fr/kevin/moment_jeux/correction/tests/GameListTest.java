package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.GameListPage;
import fr.kevin.moment_jeux.correction.pages.LoginPage;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@Feature("Liste des jeux")
class GameListTest extends BaseTest {
    private GameListPage games;

    @BeforeEach
    void connect() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123").getLoggedUserName();
        games = new GameListPage(driver).open();
    }

    @Test void testGamesFirstPage() {
        assertEquals(6, games.getGameNames().size());
        assertEquals("page 1 sur 4", games.getPaginationText());
        assertEquals("Counter Strike 2", games.getGameNames().getFirst());
    }

    @Test void testGamesPagination() {
        assertEquals("page 2 sur 4", games.nextPage().getPaginationText());
        games.lastPage();
        assertEquals("page 4 sur 4", games.getPaginationText());
        assertEquals(3, games.getGameNames().size());
        assertFalse(games.hasNextPage());
        assertFalse(games.hasLastPage());
    }

    @Test void testSortGamesByName() {
        List<String> names = games.sortByNameAsc().getGameNames();
        assertEquals("Anno 1800", names.getFirst());
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, names);
        assertEquals("Counter Strike 2", games.resetFilters().getGameNames().getFirst());
    }
}
