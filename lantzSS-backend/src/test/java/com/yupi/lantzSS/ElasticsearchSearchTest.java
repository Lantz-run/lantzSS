package com.yupi.lantzSS;

import org.apache.http.HttpHost;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.MatchQueryBuilder;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.suggest.Suggest;
import org.elasticsearch.search.suggest.SuggestBuilder;
import org.elasticsearch.search.suggest.SuggestBuilders;
import org.elasticsearch.search.suggest.SuggestionBuilder;
import org.elasticsearch.search.suggest.phrase.PhraseSuggestion;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

import static com.squareup.okhttp.internal.Internal.logger;
import static org.junit.Assert.assertTrue;

public class ElasticsearchSearchTest {

    private RestHighLevelClient client;

    @Before
    public void setup() {
        // 创建Elasticsearch客户端（实际使用时应配置正确的集群地址）
        client = new RestHighLevelClient(
                RestClient.builder(new HttpHost("localhost", 9200, "http"))
        );
    }

    @Test
    public void testHighlightSearch() throws IOException {
        //1、创建search请求
        SearchRequest searchRequest = new SearchRequest("post");

        //2、构造查询请求体
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(new MatchQueryBuilder("content", "长篇小说"));

        SuggestionBuilder phraseSuggestBuilder = SuggestBuilders.phraseSuggestion( "message").text("长篇小说");

        SuggestBuilder suggestBuilder = new SuggestBuilder();
        suggestBuilder.addSuggestion("my-suggestion",phraseSuggestBuilder);
        sourceBuilder.suggest(suggestBuilder);

        searchRequest.source(sourceBuilder);

        //3、发送请求
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        try {
            //4、处理响应
            //搜索状态信息
            if (RestStatus.OK.equals(searchResponse.status())){
                //获得建议
                Suggest suggest = searchResponse.getSuggest();
                PhraseSuggestion phraseSuggestion =suggest.getSuggestion("my-suggestion");
                for (PhraseSuggestion.Entry entry:phraseSuggestion){
                    logger.info("text:"+entry.getText().string());
                    for (PhraseSuggestion.Entry.Option option:entry){
                        String suggestText = option.getText().string();
                        logger.info("   suggest option :"+suggestText);
                    }
                }

            }
        } catch (Exception e){
            throw new IOException(e);
        }
    }

    @After
    public void cleanup() throws IOException {
        if (client != null) {
            client.close();
        }
    }
}