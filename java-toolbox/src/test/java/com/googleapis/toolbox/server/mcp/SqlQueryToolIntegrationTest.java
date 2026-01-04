package com.googleapis.toolbox.server.mcp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "toolbox.toolsFile=classpath:tools-test-jdbc.yaml")
@AutoConfigureMockMvc
class SqlQueryToolIntegrationTest {
  @Autowired
  private MockMvc mockMvc;

  @BeforeEach
  void setupDatabase() throws Exception {
    Class.forName("org.h2.Driver");
    try (Connection connection = DriverManager.getConnection(
        "jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
         Statement statement = connection.createStatement()) {
      statement.execute("DROP TABLE IF EXISTS t");
      statement.execute("CREATE TABLE t(id int, name varchar)");
      statement.execute("INSERT INTO t values (1,'a'),(2,'b')");
    }
  }

  @Test
  void sqlTemplateReturnsRows() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 1,
          "method": "tools/call",
          "params": {
            "name": "select_users",
            "arguments": {
              "name": "a"
            }
          }
        }
        """;

    mockMvc.perform(post("/mcp/default")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.result.content[0].data.rowCount").value(1))
        .andExpect(jsonPath("$.result.content[0].data.rows[0].NAME").value("a"));
  }

  @Test
  void nonSelectQueryReturnsError() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 2,
          "method": "tools/call",
          "params": {
            "name": "sql_query",
            "arguments": {
              "sql": "delete from t"
            }
          }
        }
        """;

    mockMvc.perform(post("/mcp/default")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.error.code").value(-32602));
  }
}
