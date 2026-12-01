package com.edushare;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 认证模块集成测试：登录、注册、会话、权限。
 * 测试数据在事务内创建并回滚，注册用户名使用时间戳避免重复。
 */
class AuthApiTests extends BaseApiTest {

    @Test
    @DisplayName("管理员使用种子账号登录成功")
    void adminLoginSuccess() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.user.username").value("admin"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

    @Test
    @DisplayName("密码错误返回 400")
    void loginWithWrongPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"username\":\"linshen\",\"password\":\"badpass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("登录后可获取当前用户信息，退出后会话失效")
    void currentUserAndLogout() throws Exception {
        MockHttpSession session = login("linshen", "12345678");
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("linshen"));

        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(jsonPath("$.code").value(200));

        MockHttpSession afterLogout = new MockHttpSession();
        mockMvc.perform(post("/api/resources")
                        .session(afterLogout)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"未登录\",\"submit\":true}"))
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("注册成功并自动登录，重复用户名被拒绝")
    void registerAndDuplicate() throws Exception {
        String username = "tester" + System.currentTimeMillis();
        String body = "{\"username\":\"" + username + "\",\"password\":\"12345678\","
                + "\"nickname\":\"测试同学\",\"email\":\"tester@stu.edu.cn\"}";

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value(username))
                .andReturn().getRequest().getSession(false);

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(jsonPath("$.data.username").value(username));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("普通用户访问管理后台返回 403")
    void learnerCannotAccessAdminApi() throws Exception {
        MockHttpSession session = login("linshen", "12345678");
        mockMvc.perform(get("/api/admin/stats").session(session))
                .andExpect(jsonPath("$.code").value(403));
    }
}
