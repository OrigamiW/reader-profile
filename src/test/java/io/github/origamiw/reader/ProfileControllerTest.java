package io.github.origamiw.reader;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProfileControllerTest {
    private static final String PATH = "/api/profile";
    private static final String INITIAL = """
            {"displayName":"Alex Morgan","contactInfo":"alex@example.com",
             "signature":"One chapter at a time.","avatar":"fern"}
            """;

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    private final MockHttpSession session = new MockHttpSession();

    private ResultActions save(String body) throws Exception {
        return mvc.perform(put(PATH).session(session).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions save(Profile profile) throws Exception {
        return save(mapper.writeValueAsString(profile));
    }

    @Test
    void freshSessionReturnsOnlyPublicProfileFields() throws Exception {
        mvc.perform(get(PATH).session(session))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().json(INITIAL, JsonCompareMode.STRICT));
    }

    @Test
    void updateAndResetStayWithinTheActiveSession() throws Exception {
        MockHttpSession other = new MockHttpSession();
        Profile changed = new Profile("Robin", "robin@example.com", "Reading more essays.", "moon");
        save(changed).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().json(mapper.writeValueAsString(changed), JsonCompareMode.STRICT));
        mvc.perform(get(PATH).session(other)).andExpect(content().json(INITIAL, JsonCompareMode.STRICT));
        mvc.perform(post(PATH + "/reset").session(other)).andExpect(status().isOk());
        mvc.perform(get(PATH).session(session))
                .andExpect(content().json(mapper.writeValueAsString(changed), JsonCompareMode.STRICT));
        mvc.perform(post(PATH + "/reset").session(session)).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().json(INITIAL, JsonCompareMode.STRICT));
        mvc.perform(get(PATH).session(session)).andExpect(content().json(INITIAL, JsonCompareMode.STRICT));
    }

    @Test
    void trimsPastedSpacesAndNormalizesLineEndings() throws Exception {
        String body = mapper.writeValueAsString(Map.of(
                "displayName", "\u00a0 Jordan  ", "contactInfo", "  ", "avatar", "wave",
                "signature", " First line\r\nSecond line 📚\r\n"));
        save(body).andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Jordan"))
                .andExpect(jsonPath("$.contactInfo").value(""))
                .andExpect(jsonPath("$.signature").value("First line\nSecond line 📚"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"fern", "sun", "moon", "wave"})
    void acceptsEachPresetAndEmptyOptionalText(String avatar) throws Exception {
        save(new Profile("Alex", "", "", avatar)).andExpect(status().isOk())
                .andExpect(jsonPath("$.avatar").value(avatar));
    }

    @Test
    void acceptsLimitsAndReturnsAllFieldErrorsForOverflow() throws Exception {
        Profile valid = new Profile("a".repeat(40), "b".repeat(100), "c".repeat(160), "sun");
        save(valid).andExpect(status().isOk());
        Profile invalid = new Profile("a".repeat(41), "b".repeat(101), "c".repeat(161), "planet");
        save(invalid).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.errors.displayName").isNotEmpty())
                .andExpect(jsonPath("$.errors.contactInfo").isNotEmpty())
                .andExpect(jsonPath("$.errors.signature").isNotEmpty())
                .andExpect(jsonPath("$.errors.avatar").isNotEmpty());
        mvc.perform(get(PATH).session(session))
                .andExpect(content().json(mapper.writeValueAsString(valid), JsonCompareMode.STRICT));
    }

    @Test
    void rejectsBlankNamesAndControlCharacters() throws Exception {
        save(new Profile("\u00a0\u3000\t", "first\nsecond", "one\ttwo", "sun"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.displayName").isNotEmpty())
                .andExpect(jsonPath("$.errors.contactInfo").isNotEmpty())
                .andExpect(jsonPath("$.errors.signature").isNotEmpty());
        save(new Profile("one\ntwo", "", "", "wave")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.displayName").isNotEmpty());
    }

    @Test
    void requiresAllFourKeysEvenWhenTextCanBeEmpty() throws Exception {
        save("{\"contactInfo\":null}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.displayName").isNotEmpty())
                .andExpect(jsonPath("$.errors.contactInfo").isNotEmpty())
                .andExpect(jsonPath("$.errors.signature").isNotEmpty())
                .andExpect(jsonPath("$.errors.avatar").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "1.5", "false", "[]", "{}", "null"})
    void rejectsNonStringValues(String token) throws Exception {
        save(INITIAL.replace("\"Alex Morgan\"", token)).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsExtraFieldsDuplicateKeysAndTrailingJson() throws Exception {
        for (String body : new String[] {
                INITIAL.replace("{", "{\"admin\":true,"),
                INITIAL.replace("{", "{\"avatar\":\"wave\","),
                INITIAL + "{}", "null", "{"
        }) {
            save(body).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty())
                    .andExpect(jsonPath("$.errors").isMap());
        }
        mvc.perform(get(PATH).session(session)).andExpect(content().json(INITIAL, JsonCompareMode.STRICT));
    }
}
