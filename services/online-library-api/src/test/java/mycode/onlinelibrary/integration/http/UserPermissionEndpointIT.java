package mycode.onlinelibrary.integration.http;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserPermissionEndpointIT extends AbstractEndpointIntegrationTest {

    @Test
    void getUserPermissions_asLibrarianWithoutUserRead_returnsForbidden() throws Exception {
        var librarian = persistLibrarian();
        var member = persistMember();

        mockMvc.perform(get("/users/{userId}/permissions", member.getId())
                        .header("Authorization", bearerTokenFor(librarian)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getUserPermissions_asHeadLibrarian_returnsAssignedPermissions() throws Exception {
        var head = persistHeadLibrarian();
        var member = persistMember();

        mockMvc.perform(get("/users/{userId}/permissions", member.getId())
                        .header("Authorization", bearerTokenFor(head)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissions", hasItem("book:read")));
    }
}
