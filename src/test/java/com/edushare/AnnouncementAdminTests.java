package com.edushare;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * 公告模块集成测试：草稿保存、发布、更新、删除
 */
class AnnouncementAdminTests extends BaseApiTest {

    @Test
    @DisplayName("公告草稿 -> 发布 -> 公开展示 -> 删除")
    void announcementDraftPublishAndDelete() throws Exception {
        MockHttpSession admin = login("admin", "admin123");
        String title = "集成测试公告" + System.currentTimeMillis();

        MvcResult created = mockMvc.perform(post("/api/admin/announcements")
                        .session(admin)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"content\":\"公告正文内容\",\"status\":\"DRAFT\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn();
        long id = readData(created).path("id").asLong();

        mockMvc.perform(get("/api/announcements/" + id))
                .andExpect(jsonPath("$.code").value(404));

        mockMvc.perform(post("/api/admin/announcements/" + id + "/publish").session(admin))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.publishedAt").isNotEmpty());

        mockMvc.perform(get("/api/announcements").param("keyword", title))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));

        mockMvc.perform(get("/api/announcements/" + id))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.views").value(1));

        mockMvc.perform(put("/api/admin/announcements/" + id)
                        .session(admin)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "-更新\",\"content\":\"更新后的正文\",\"status\":\"PUBLISHED\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value(title + "-更新"));

        mockMvc.perform(delete("/api/admin/announcements/" + id).session(admin))
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/api/announcements/" + id))
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("管理员数据概览返回关键统计指标")
    void adminStats() throws Exception {
        MockHttpSession admin = login("admin", "admin123");
        MvcResult result = mockMvc.perform(get("/api/admin/stats").session(admin))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        JsonNode stats = readData(result);
        assertThat(stats.path("totalResources").asLong()).isGreaterThan(0);
        assertThat(stats.path("totalUsers").asLong()).isGreaterThan(0);
        assertThat(stats.path("categoryStats").isArray()).isTrue();
    }
}
