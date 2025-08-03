package com.yupi.lantzSS;

import lombok.var;
import org.apache.http.HttpHost;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.suggest.SuggestBuilder;
import org.elasticsearch.search.suggest.SuggestBuilders;
import org.elasticsearch.search.suggest.term.TermSuggestionBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class PostSuggesterTest {

    private RestHighLevelClient client;

    @Before
    public void setup() {
        // 创建ES客户端（根据实际ES配置修改）
        client = new RestHighLevelClient(
                RestClient.builder(
                        new HttpHost("localhost", 9200, "http")
                )
        );
    }

    @After
    public void cleanup() throws IOException {
        if (client != null) {
            client.close();
        }
    }

    @Test
    public void testTermSuggester() throws IOException {
        // 1. 构建查询请求
        SearchRequest searchRequest = new SearchRequest("post");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        
        // 2. 添加查询条件
        MatchQueryBuilder matchQuery = new MatchQueryBuilder("content", "长篇小说");
        sourceBuilder.query(matchQuery);
        
        // 3. 构建建议器
        TermSuggestionBuilder termSuggestion = SuggestBuilders
                .termSuggestion("content")  // 建议字段
                .text("长篇小说看不完");       // 建议文本
                
        SuggestBuilder suggestBuilder = new SuggestBuilder();
        suggestBuilder.addSuggestion("my-suggestion", termSuggestion); // 建议名称
        
        sourceBuilder.suggest(suggestBuilder);
        searchRequest.source(sourceBuilder);
        
        // 4. 执行查询
        SearchResponse response = client.search(searchRequest, RequestOptions.DEFAULT);
        
        // 5. 验证结果
        assertNotNull("响应不应为空", response);
        assertNotNull("建议结果不应为空", response.getSuggest());

    }
}