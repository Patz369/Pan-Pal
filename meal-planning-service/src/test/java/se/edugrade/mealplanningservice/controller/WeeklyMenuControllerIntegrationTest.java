package se.edugrade.mealplanningservice.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import se.edugrade.mealplanningservice.model.MenuTheme;
import se.edugrade.mealplanningservice.model.Recipe;
import se.edugrade.mealplanningservice.model.RecipeStatus;
import se.edugrade.mealplanningservice.repository.RecipeRepository;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:weekly_menu_put;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class WeeklyMenuControllerIntegrationTest {

    private static final String MENUS = "/api/weekly-menus";
    private static final String MENU = MENUS + "/{id}";
    private static final String OWNER = "Anna";
    private static final String OTHER_USER = "Erik";
    private static final String ORIGINAL_MENU = """
            {
              "name": "Första menyn",
              "weekStartDate": "2026-11-30",
              "theme": "AUTUMN",
              "note": "Första anteckningen",
              "slots": [
                {"dayOfWeek": "MONDAY", "mealType": "LUNCH", "customText": "Soppa"},
                {"dayOfWeek": "MONDAY", "mealType": "DINNER", "customText": "Pasta"}
              ]
            }
            """;
    private static final String UPDATED_MENU = """
            {
              "name": "Ny meny",
              "weekStartDate": "2026-12-07",
              "theme": "WINTER",
              "note": "Ny anteckning",
              "slots": [
                {"dayOfWeek": "MONDAY", "mealType": "LUNCH", "customText": "Rester"},
                {"dayOfWeek": "TUESDAY", "mealType": "DINNER", "recipeId": %d}
              ]
            }
            """;
    private static final String MENU_WITH_RECIPE = """
            {
              "name": "Meny med gryta",
              "weekStartDate": "2026-11-30",
              "theme": "AUTUMN",
              "slots": [
                {"dayOfWeek": "MONDAY", "mealType": "LUNCH", "recipeId": %d,
                 "displayName": "Husets gryta", "description": "Serveras med ris"}
              ]
            }
            """;
    private static final String MONDAY_LUNCH = "$.slots[?(@.dayOfWeek == 'MONDAY' && @.mealType == 'LUNCH'";
    private static final String MONDAY_DINNER = "$.slots[?(@.dayOfWeek == 'MONDAY' && @.mealType == 'DINNER'";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RecipeRepository recipeRepository;

    @ParameterizedTest
    @EnumSource(value = MenuTheme.class, names = {"RETRO_DINNER", "CHALKBOARD", "RUSTIC_BISTRO"})
    void newTheme_canBeCreatedUpdatedAndRead(MenuTheme theme) throws Exception {
        long createdId = createMenu(ORIGINAL_MENU.replace("AUTUMN", theme.name()));
        getMenu(createdId).andExpect(jsonPath("$.theme").value(theme.name()));

        long updatedId = createMenu(ORIGINAL_MENU);
        updateMenu(updatedId, OWNER, ORIGINAL_MENU.replace("AUTUMN", theme.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.theme").value(theme.name()));
        getMenu(updatedId)
                .andExpect(jsonPath("$.theme").value(theme.name()))
                .andExpect(jsonPath(MONDAY_LUNCH + " && @.customText == 'Soppa')]", hasSize(1)));
    }

    @Test
    void updateWeeklyMenu_savesDetailsAndSlotsUnderSameId() throws Exception {
        long id = createMenu(ORIGINAL_MENU);
        long recipeId = createRecipe(OWNER, RecipeStatus.SAVED);

        updateMenu(id, OWNER, UPDATED_MENU.formatted(recipeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.slots", hasSize(14)));

        getMenu(id)
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Ny meny"))
                .andExpect(jsonPath("$.weekStartDate").value("2026-12-07"))
                .andExpect(jsonPath("$.theme").value("WINTER"))
                .andExpect(jsonPath("$.note").value("Ny anteckning"))
                .andExpect(jsonPath("$.slots", hasSize(14)))
                .andExpect(jsonPath(MONDAY_LUNCH + " && @.customText == 'Rester')]", hasSize(1)))
                .andExpect(jsonPath("$.slots[?(@.dayOfWeek == 'TUESDAY' && @.mealType == 'DINNER'"
                        + " && @.recipeId == " + recipeId + " && @.displayName == 'Gryta'"
                        + " && @.recipeMissing == false)]", hasSize(1)));
    }

    @Test
    void updateWeeklyMenu_clearsOmittedAndEmptySlotsAndKeepsOmittedTheme() throws Exception {
        long id = createMenu(ORIGINAL_MENU);

        updateMenu(id, OWNER, """
                {
                  "name": "Första menyn",
                  "weekStartDate": "2026-11-30",
                  "slots": [{"dayOfWeek": "MONDAY", "mealType": "DINNER"}]
                }
                """).andExpect(status().isOk());

        String emptySlot = " && @.recipeId == null && @.customText == null"
                + " && @.displayName == null && @.description == null)]";
        getMenu(id)
                .andExpect(jsonPath("$.theme").value("AUTUMN"))
                .andExpect(jsonPath("$.slots", hasSize(14)))
                .andExpect(jsonPath(MONDAY_LUNCH + emptySlot, hasSize(1)))
                .andExpect(jsonPath(MONDAY_DINNER + emptySlot, hasSize(1)));
    }

    @Test
    void updateWeeklyMenu_keepsExistingMissingRecipeInSameSlot() throws Exception {
        long recipeId = createRecipe(OWNER, RecipeStatus.SAVED);
        String menu = MENU_WITH_RECIPE.formatted(recipeId);
        long id = createMenu(menu);
        mockMvc.perform(delete("/api/recipes/{id}", recipeId).with(jwt().jwt(token -> token.subject(OWNER))))
                .andExpect(status().isNoContent());

        updateMenu(id, OWNER, menu.replace("Meny med gryta", "Uppdaterad meny med gryta"))
                .andExpect(status().isOk());

        getMenu(id)
                .andExpect(jsonPath("$.name").value("Uppdaterad meny med gryta"))
                .andExpect(jsonPath("$.slots", hasSize(14)))
                .andExpect(jsonPath(MONDAY_LUNCH
                        + " && @.recipeId == " + recipeId + " && @.displayName == 'Husets gryta'"
                        + " && @.description == 'Serveras med ris' && @.recipeMissing == true)]", hasSize(1)));
    }

    @Test
    void updateWeeklyMenu_asOtherUserReturnsNotFoundAndKeepsOriginalMenu() throws Exception {
        long id = createMenu(ORIGINAL_MENU);
        String before = getMenu(id).andReturn().getResponse().getContentAsString();
        long otherRecipeId = createRecipe(OTHER_USER, RecipeStatus.SAVED);

        updateMenu(id, OTHER_USER, UPDATED_MENU.formatted(otherRecipeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("WEEKLY_MENU_NOT_FOUND"));

        getMenu(id).andExpect(content().json(before, JsonCompareMode.LENIENT));
    }

    @ParameterizedTest(name = "Avvisar recept med status {0} som inte får länkas")
    @EnumSource(value = RecipeStatus.class, names = {"SAVED", "GENERATED"})
    void updateWeeklyMenu_rejectsOtherUsersSavedRecipeOrOwnGeneratedRecipe(RecipeStatus recipeStatus)
            throws Exception {
        long id = createMenu(ORIGINAL_MENU);
        String before = getMenu(id).andReturn().getResponse().getContentAsString();
        String recipeOwner = recipeStatus == RecipeStatus.SAVED ? OTHER_USER : OWNER;
        long invalidRecipeId = createRecipe(recipeOwner, recipeStatus);

        updateMenu(id, OWNER, UPDATED_MENU.formatted(invalidRecipeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RECIPE_NOT_FOUND"));

        getMenu(id).andExpect(content().json(before, JsonCompareMode.LENIENT));
    }

    private long createMenu(String body) throws Exception {
        String response = mockMvc.perform(post(MENUS)
                        .with(jwt().jwt(token -> token.subject(OWNER)))
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }

    private long createRecipe(String owner, RecipeStatus recipeStatus) {
        Recipe recipe = new Recipe("Gryta", 4, "Koka klart.", List.of());
        recipe.setCreatedBy(owner);
        recipe.setStatus(recipeStatus);
        return recipeRepository.saveAndFlush(recipe).getId();
    }

    private ResultActions updateMenu(long id, String owner, String body) throws Exception {
        return mockMvc.perform(put(MENU, id)
                .with(jwt().jwt(token -> token.subject(owner)))
                .contentType(APPLICATION_JSON)
                .content(body));
    }

    private ResultActions getMenu(long id) throws Exception {
        return mockMvc.perform(get(MENU, id).with(jwt().jwt(token -> token.subject(OWNER))))
                .andExpect(status().isOk());
    }
}
