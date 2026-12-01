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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 资源主流程集成测试：草稿 -> 提交审核 -> 审核通过 / 驳回，以及收藏、评论
 */
class ResourceFlowTests extends BaseApiTest {

    @Test
    @DisplayName("草稿保存 -> 提交审核 -> 管理员通过 -> 公开可见")
    void draftSubmitAndApprove() throws Exception {
        MockHttpSession learner = login("linshen", "12345678");
        MockHttpSession admin = login("admin", "admin123");
        String title = "集成测试草稿" + System.currentTimeMillis();

        MvcResult created = mockMvc.perform(post("/api/resources")
                        .session(learner)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"description\":\"集成测试描述\","
                                + "\"categoryId\":1,\"type\":\"文档\",\"tags\":\"测试,集成\",\"submit\":false}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn();
        long id = readData(created).path("id").asLong();
        assertThat(id).isPositive();

        mockMvc.perform(post("/api/resources/" + id + "/draft")
                        .session(learner)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "-已保存\",\"description\":\"草稿更新后的描述\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.title").value(title + "-已保存"));

        mockMvc.perform(post("/api/resources/" + id + "/submit").session(learner))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        MvcResult pending = mockMvc.perform(get("/api/admin/resources")
                        .param("status", "PENDING")
                        .param("size", "100")
                        .session(admin))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        assertThat(containsId(readData(pending), id)).isTrue();

        mockMvc.perform(post("/api/admin/resources/" + id + "/review")
                        .session(admin)
                        .contentType(APPLICATION_JSON)
                        .content("{\"result\":\"APPROVED\",\"reason\":\"集成测试通过\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.publishedAt").isNotEmpty());

        mockMvc.perform(get("/api/resources").param("keyword", title))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].title").value(title + "-已保存"));

        mockMvc.perform(get("/api/resources/" + id))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.viewCount").value(1));
    }

    @Test
    @DisplayName("审核驳回后写入驳回原因并发送通知")
    void rejectFlow() throws Exception {
        MockHttpSession learner = login("linshen", "12345678");
        MockHttpSession admin = login("admin", "admin123");
        String title = "集成测试驳回" + System.currentTimeMillis();

        MvcResult created = mockMvc.perform(post("/api/resources")
                        .session(learner)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"description\":\"待驳回资源\","
                                + "\"categoryId\":2,\"type\":\"代码\",\"submit\":true}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();
        long id = readData(created).path("id").asLong();

        mockMvc.perform(post("/api/admin/resources/" + id + "/review")
                        .session(admin)
                        .contentType(APPLICATION_JSON)
                        .content("{\"result\":\"REJECTED\",\"reason\":\"文件无法正常解压\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.rejectReason").value("文件无法正常解压"));

        mockMvc.perform(get("/api/resources/" + id))
                .andExpect(jsonPath("$.code").value(404));

        mockMvc.perform(get("/api/resources/" + id).session(learner))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("REJECTED"));

        MvcResult notices = mockMvc.perform(get("/api/notices").session(learner))
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        assertThat(readData(notices).toString()).contains("未通过审核");
    }

    @Test
    @DisplayName("收藏与评论：新增、查询、删除")
    void favoriteAndComment() throws Exception {
        MockHttpSession learner = login("linshen", "12345678");

        mockMvc.perform(post("/api/resources/3/favorite").session(learner))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.favorited").value(true));

        mockMvc.perform(get("/api/favorites").session(learner))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[?(@.id == 3)]").exists());

        mockMvc.perform(delete("/api/resources/3/favorite").session(learner))
                .andExpect(jsonPath("$.data.favorited").value(false));

        String content = "集成测试评论" + System.currentTimeMillis();
        MvcResult commented = mockMvc.perform(post("/api/resources/1/comments")
                        .session(learner)
                        .contentType(APPLICATION_JSON)
                        .content("{\"content\":\"" + content + "\"}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.nickname").value("林深见鹿"))
                .andReturn();
        long commentId = readData(commented).path("id").asLong();

        mockMvc.perform(get("/api/resources/1/comments"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[?(@.id == " + commentId + ")]").exists());

        mockMvc.perform(delete("/api/comments/" + commentId).session(learner))
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/api/resources/1/comments"))
                .andExpect(jsonPath("$.data[?(@.id == " + commentId + ")]").doesNotExist());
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
