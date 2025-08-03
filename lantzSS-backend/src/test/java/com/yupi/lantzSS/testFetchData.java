package com.yupi.lantzSS;

import cn.hutool.core.util.ReUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.lantzSS.model.entity.Picture;
import com.yupi.lantzSS.model.entity.Post;
import com.yupi.lantzSS.service.PictureService;
import com.yupi.lantzSS.service.PostService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.hutool.core.lang.Console.log;

/**
 * <p>Project: lantzSS-backend
 * <p>Powered by Lantz On 2025/6/30
 *
 * @author Lantz
 * @version 1.0
 * @Description testFetchData
 * @since 1.8
 */
@SpringBootTest
public class testFetchData {

    @Resource
    private PostService postService;

    @Resource
    private PictureService pictureService;

    @Test
    void fetchData(){
        //请求列表页
        String listContent = HttpUtil.get("https://www.oschina.net/action/ajax/get_more_news_list?newsType=&p=2");
        //使用正则获取所有标题
        List<String> titles = ReUtil.findAll("<span class=\"text-ellipsis\">(.*?)</span>", listContent, 1);
        List<String> content = ReUtil.findAll("<div class=\"sc sc-text text-gradient wrap summary\">(.*?)</div>", listContent, 1);
        for (String title : titles) {
            //打印标题
            log(title);
            log(content);
        }

    }

    @Test
    void fetchCodefather(){
        String json = "{\n" +
                "  \"content\": \"\"\n" +
                "}";
        String url = "https://api.codefather.cn/api/recommend/list/page/vo";
//        String url = "https://api.codefather.cn/api/search/";
        String result = HttpRequest.post(url)
                .body(json)
                .execute().body();
//        Console.log(result2);
        // 2. json 转对象
        Map<String, Object> map = JSONUtil.toBean(result, Map.class);
        JSONObject jsonData = (JSONObject) map.get("data");
        JSONArray jsonRecord = (JSONArray) jsonData.get("records");
        List<Post> postList = new ArrayList<>();
        for (Object record : jsonRecord) {
            JSONObject tmpRecord = (JSONObject) record;
            Post post = new Post();
            post.setId(Long.valueOf(tmpRecord.getStr("id")));
            post.setTitle(tmpRecord.getStr("title"));
            post.setContent(tmpRecord.getStr("content"));
            JSONArray tagArray = (JSONArray) tmpRecord.get("tags");
            List<String> tag = tagArray.toList(String.class);
            post.setTags(JSONUtil.toJsonStr(tag));
            post.setThumbNum(tmpRecord.getInt("thumbNum"));
            post.setFavourNum(tmpRecord.getInt("favourNum"));
            post.setUserId(tmpRecord.getLong("userId"));
            post.setCreateTime(tmpRecord.getDate("createTime"));
            post.setUpdateTime(tmpRecord.getDate("updateTime"));
            postList.add(post);
        }
        System.out.println(postList);
        // 3. 数据入库
        boolean b = postService.saveBatch(postList);
        Assertions.assertTrue(b);

    }

    @Test
    void fetchWeibo(){
        Map<String, Object> paramMap = new HashMap<>();
        String url = "https://movie.douban.com/top250";
        //链式构建请求
        String result2 = HttpRequest.post(url)
                .header(Header.USER_AGENT, "Hutool http")//头信息，多个头信息多次调用此方法即可
                .form(paramMap)//表单内容
                .timeout(20000)//超时，毫秒
                .execute().body();
        log(result2);
    }

    @Test
    void fetchPictureData(){
//        String url = "https://cn.bing.com/images/search?q=沧元图&first=1";
        long current = 1;
        String url = "https://cn.bing.com/images/search?q=插画0&first=%s" + current;
        try {
            Document doc = Jsoup.connect(url).get();
            Elements elements = doc.select(".iuscp");
            List<Picture> pictureList = new ArrayList<>();
            for (Element img: elements) {
                // 获取图片的 murl
                String m = img.select(".iusc").get(0).attr("m");
                // json 转对象
                Map<String, Object> map = JSONUtil.toBean(m, Map.class);
                String murl = (String) map.get("murl");
                System.out.println(murl);
                // 获取图片的 title
                String title = img.select(".inflnk").get(0).attr("aria-label");
//                System.out.println(m);
                System.out.println(title);
                // 跳过空数据
                if ( murl.isEmpty() || title.isEmpty()) {
                    continue;
                }
                // 插入数据库
                Picture picture = new Picture();
                picture.setTitle(title);
                picture.setUrl(murl);
                pictureList.add(picture); // 数据持久化
            }
//            System.out.println(doc);
            System.out.println(pictureList);
//            boolean result = pictureService.saveBatch(pictureList);
//            Assertions.assertTrue(result);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @Test
    void fetchPicture() {
        Document doc = null;
        try {
            doc = Jsoup.connect("https://cn.bing.com/images/search?q=世界旅游圣地0&first=1").get();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        log(doc);
//        Elements newsHeadlines = doc.select("#mp-itn b a");
//        for (Element headline : newsHeadlines) {
//            log("%s\n\t%s",
//                    headline.attr("title"), headline.absUrl("href"));
//        }
    }

}
