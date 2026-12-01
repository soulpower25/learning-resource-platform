package com.edushare;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * 举报模块集成测试：提交举报、重复举报拦截、管理员处理并通知
 */
class ReportFlowTests extends BaseApiTest {

    @Test
    @DisplayName("提交举报 -> 管理员忽略 -> 举报人收到通知")
    void reportAndHandle() throws Exception {
        MockHttpSession learner = login("linshen", "12345678");
        MockHttpSession admin = login("admin", "admin123");

        MvcResult created = mockMvc.perform(post("/api/reports")
                        .session(learner)
                        .contentType(APPLICATION_JSON)
                        .content("{\"targetType\":\"RESOURCE\",\"targetId\":12,\"reason\":\"集成测试：涉嫌广告引流\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();
        long reportId = readData(created).path("id").asLong();

        mockMvc.perform(post("/api/reports")
                        .session(learner)
                        .contentType(APPLICATION_JSON)
                        .content("{\"targetType\":\"RESOURCE\",\"targetId\":12,\"reason\":\"重复举报\"}"))
                .andExpect(jsonPath("$.code").value(400));

        MvcResult pending = mockMvc.perform(get("/api/admin/reports")
                        .param("status", "PENDING")
                        .param("size", "100")
                        .session(admin))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        assertThat(containsId(readData(pending), reportId)).isTrue();

        mockMvc.perform(post("/api/admin/reports/" + reportId + "/handle")
                        .session(admin)
                        .contentType(APPLICATION_JSON)
                        .content("{\"action\":\"IGNORE\",\"result\":\"经核查举报不成立\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("IGNORED"))
                .andExpect(jsonPath("$.data.handleResult").value("经核查举报不成立"));

        MvcResult notices = mockMvc.perform(get("/api/notices").session(learner))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        assertThat(readData(notices).toString()).contains("举报已处理");
    }

    private boolean containsId(JsonNode page, long id) {
        for (JsonNode node : page.path("list")) {
            if (node.path("id").asLong() == id) {
                return true;
            }
        }
        return false;
    }
}
