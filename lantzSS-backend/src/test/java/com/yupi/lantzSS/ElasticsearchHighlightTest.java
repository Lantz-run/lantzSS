package com.yupi.lantzSS;

import org.apache.http.HttpHost;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.junit.Test;

import java.io.IOException;
import java.util.Map;

import static org.junit.Assert.*;

public class ElasticsearchHighlightTest {

    private final RestHighLevelClient client = createClient();

    // 创建客户端的方法（实际使用时需要正确配置）
    private RestHighLevelClient createClient() {
        return new RestHighLevelClient(
                RestClient.builder(new HttpHost("localhost", 9200, "http"))
        );
    }

    @Test
    public void testSearchWithHighlight() throws IOException {
        // 1. 构建搜索请求
        SearchRequest request = new SearchRequest("post");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        
        // 2. 设置查询条件
        sourceBuilder.query(new MatchQueryBuilder("content", "学习"));
        
        // 3. 配置高亮
        HighlightBuilder highlightBuilder = new HighlightBuilder();
        highlightBuilder.field("content");
        highlightBuilder.preTags("<span>");
        highlightBuilder.postTags("</span>");
        sourceBuilder.highlighter(highlightBuilder);
        
        request.source(sourceBuilder);

        // 4. 执行搜索
        SearchResponse response = client.search(request, RequestOptions.DEFAULT);
        SearchHits hits = response.getHits();
        
        // 5. 验证结果并提取高亮
        assertTrue("应返回命中文档", hits.getTotalHits().value > 0);
        
        for (SearchHit hit : hits.getHits()) {
            // 获取高亮字段
            Map<String, HighlightField> highlightFields = hit.getHighlightFields();
            
            // 检查特定字段的高亮
            HighlightField contentHighlight = highlightFields.get("content");
            assertNotNull("content 字段应有高亮", contentHighlight);
            
            // 获取高亮片段（可能有多个片段）
            Text[] fragments = contentHighlight.getFragments();
            assertTrue("高亮片段不应为空", fragments.length > 0);
            
            // 打印高亮内容
            System.out.println("文档 ID: " + hit.getId());
            for (Text fragment : fragments) {
                String highlightedText = fragment.string();
                System.out.println("高亮内容: " + highlightedText);
                
                // 验证高亮格式
                assertTrue("应包含高亮标签", 
                           highlightedText.contains("<span>") && 
                           highlightedText.contains("</span>"));
            }
        }
    }
}