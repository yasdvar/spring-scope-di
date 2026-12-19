package az.iktex.organization.structure.testders;

import az.iktex.organization.structure.testders.dto.UserInfoRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ScopeDiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void singletonPrototypeRequestAndStatsWork() throws Exception {
        MvcResult firstCall = mockMvc.perform(get("/api/v1/scope-demo"))
                .andExpect(status().isOk())
                .andReturn();
        MvcResult secondCall = mockMvc.perform(get("/api/v1/scope-demo"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode j1 = objectMapper.readTree(firstCall.getResponse().getContentAsString());
        JsonNode j2 = objectMapper.readTree(secondCall.getResponse().getContentAsString());

        assertEquals(j1.get("singletonHashCode").asInt(), j2.get("singletonHashCode").asInt());
        assertNotEquals(j1.get("firstPrototypeAuditId").asText(), j1.get("secondPrototypeAuditId").asText());
        assertNotEquals(j1.get("requestId").asText(), j2.get("requestId").asText());

        UserInfoRequest req = new UserInfoRequest("Nigar", "Karimova", "nigar@example.com");
        MvcResult created = mockMvc.perform(post("/api/v1/user-info/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("nigar@example.com"))
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/user-info/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nigar"));

        mockMvc.perform(get("/api/v1/user-info/9999"))
                .andExpect(status().isNotFound());

        MvcResult statsResult = mockMvc.perform(get("/api/v1/stats"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode stats = objectMapper.readTree(statsResult.getResponse().getContentAsString());
        assertTrue(stats.get("createdUsers").asLong() >= 1);
        assertTrue(stats.get("getUserByIdCalls").asLong() >= 1);
    }

    @Test
    void sessionScopeTracksUniqueRecentUsersAndIsolatesSessions() throws Exception {
        MockHttpSession sessionA = new MockHttpSession();
        MockHttpSession sessionB = new MockHttpSession();

        mockMvc.perform(get("/api/v1/user-info/1").session(sessionA)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/user-info/3").session(sessionA)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/user-info/2").session(sessionA)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/user-info/1").session(sessionA)).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/user-info/recent").session(sessionA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[2].id").value(3));

        mockMvc.perform(get("/api/v1/user-info/recent").session(sessionB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
