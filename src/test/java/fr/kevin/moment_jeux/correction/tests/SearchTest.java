package fr.kevin.moment_jeux.correction.tests;

import fr.kevin.moment_jeux.correction.pages.LoginPage;
import fr.kevin.moment_jeux.correction.pages.SearchBar;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@Feature("Recherche")
class SearchTest extends BaseTest {
    private SearchBar search;

    @BeforeEach
    void connect() {
        new LoginPage(driver).open().loginAs("jacklynhyde", "123").getLoggedUserName();
        search = new SearchBar(driver);
    }

    @Test @Story("Rechercher par nom")
    void testSearchCraft() {
        List<String> names = search.search("craft").getResultNames();
        assertEquals(4, names.size());
        assertEquals("Minecraft", names.getFirst());
    }

    @Test @Story("Aucun résultat")
    void testSearchWithoutResult() {
        assertTrue(search.search("zzz").isNoResultDisplayed());
    }

    @Test @Story("Rechercher par genre")
    void testSearchByGenre() {
        List<String> genres = search.search("fps").getResultGenres();
        assertEquals(4, genres.size());
        assertTrue(genres.stream().allMatch("FPS"::equals));
        assertEquals(5, search.search("rpg").getResultNames().size());
    }

    @Test @Story("Recherche trop courte")
    void testSearchTooShort() {
        assertFalse(search.search("w").isResultListDisplayed());
    }

    @Test @Story("Fermer la recherche et ouvrir un jeu")
    void testSearchEscapeAndClick() {
        search.search("pok").getResultNames();
        search.close();
        assertFalse(search.isResultListDisplayed());
        assertEquals("", search.getInputValue());
        assertEquals("Zelda : Tears of the Kingdom", search.search("zelda")
                .openResult("Zelda : Tears of the Kingdom").getName());
    }

    @ParameterizedTest(name = "Recherche {0} : {1} résultat(s)")
    @CsvSource({"craft,4", "pok,2", "fps,4", "rpg,5", "zzz,0"})
    @Story("Nombre de résultats")
    void testSearchResultsCount(String query, int expected) {
        assertEquals(expected, search.search(query).getResultNames().size());
    }

    @ParameterizedTest(name = "Recherche sans distinction de casse : {0}")
    @ValueSource(strings = {"craft", "CRAFT", "CrAfT"})
    @Story("Recherche insensible à la casse")
    void testSearchIsCaseInsensitive(String query) {
        List<String> expected = search.search("craft").getResultNames();
        assertEquals(expected, search.search(query).getResultNames());
    }
}
