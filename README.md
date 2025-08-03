# lantzSS
基于Springboot2+Elasticsearch + MySQL + Vue的聚合搜索平台

# 怎么在项目中使用 ES

## 1）引入依赖

```xml
<!-- elasticsearch-->
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
```

## 2）配置 ES

```yaml
elasticsearch:
    uris: http://localhost:9200
    username: root
    password: 123456
```

# 怎么爬取数据

## Java

引入 `Hutool`工具库

```xml
<!-- https://hutool.cn/docs/index.html#/-->
<dependency>
    <groupId>cn.hutool</groupId>
    <artifactId>hutool-all</artifactId>
    <version>5.8.8</version>
</dependency>

```

获取 `codefather.cn`上的数据

由于 post 是一个对象，所以要把获取到的 json 数据转换成对象之后才可以顺利插入数据库中

```java
@Test
void fetchCodefather(){
    String json = "{\n" +
    "  \"content\": \"\"\n" +
    "}";
    String url = "https://api.codefather.cn/api/recommend/list/page/vo";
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
```

# 爬取 Bing 上的数据

示例 url

```java
String url = "https://www.bing.com/images/search?q=王者荣耀海报&form=HDRSC3&first=1&cw=1177&ch=773";
```

## 找到匹配图片的 class 名称

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1752055148156-cdcd65a4-1bcb-411b-a3ca-104c8d0520a4.png)

## 使用 jsoup 获取 html 的指定元素

```java
Elements elements = doc.select(".iuscp.varh");
```

需要获取 示例中 url 的 html 中的 murl，因为 murl 是直接返回一张图片的，purl 返回的是一个图片地址，也就是直接放访问到该图片的来源，但其实turl也可以直接访问到图片，不过 turl 是一个缩略图，没有 murl 的清晰

比如：

murl=[http://inews.gtimg.com/newsapp_match/0/13766805387/0](http://inews.gtimg.com/newsapp_match/0/13766805387/0)

purl=[https://syzs.qq.com/blog/news/20210715A01NBJ00](https://syzs.qq.com/blog/news/20210715A01NBJ00)

turl=[https://ts2.mm.bing.net/th?id=OIP.YoHN1vv2oLH5Nk4az7F2qAHaEK&amp;pid=15.1](https://ts2.mm.bing.net/th?id=OIP.YoHN1vv2oLH5Nk4az7F2qAHaEK&amp;pid=15.1)

## 是否要将图片插入数据库

不用，因为我们实际上是通过爬虫获取别人数据库中的图片，这就不用再插入到我们的数据库中了，如果每次都插入数据库的话，要是数据库没做任何缓存会导致数据库压力很大

![画板](https://cdn.nlark.com/yuque/0/2025/jpeg/56119019/1752305857179-59c0b539-1360-42dd-89b5-0563bae674e1.jpeg)

# 聚合接口

> 问题 -> 解决

1）请求数量比较多，可能会收到浏览器的限制 -> 用一个接口请求完所有数据（后端可以并发，几乎没有并发数量限制）

```java
{
    user =  userService.query
    post = postService.query
    picture = pictureService.query
    return user + post + picture
}

```

2）请求不同接口的参数可能不一致，增加前后端沟通成本 -> 用一个接口把请求参数统一，前端每次传固定的参数，后端去对参数进行转换

```java
{
    前端统一传 searchText
    后端把 searchText 转换为 userName => queryUser
}

```

3）前端写调用多个接口的代码，重复代码 -> 用一个接口，通过不同的参数去区分查询的数据源

```java
{
    前端传 type 调用后端同一个接口，后端根据 type 调用不同的 service 查询
    比如：type =  user，userService.query
}


```



## 异步搜索

### 方案一

直接在`SearchController`里面使用`CompletableFuture`对每个业务（帖子，图片，用户）进行封装异步

```java
// 异步化
CompletableFuture<Page<PostVO>> postTask = CompletableFuture.supplyAsync(() -> {
    // 帖子
    PostQueryRequest postQueryRequest = new PostQueryRequest();
    postQueryRequest.setSearchText(searchText);
    Page<PostVO> postVOPage = postService.listPostVOByPage(postQueryRequest, request);
    return postVOPage;
});

CompletableFuture<Page<Picture>> pictureTask = CompletableFuture.supplyAsync(() -> {
    // 图片
    Page<Picture> picturePage = pictureService.searchPicture(searchText, 1, 20);
    return picturePage;
});

CompletableFuture<Page<UserVO>> userTask = CompletableFuture.supplyAsync(() -> {
    //用户
    UserQueryRequest userQueryRequest = new UserQueryRequest();
    Page<UserVO> userVOPage = userService.listUserVOByPage(userQueryRequest, request);
    return userVOPage;
});

// join() 会阻塞当前线程，直到所有任务都执行完成
CompletableFuture.allOf(userTask, postTask, pictureTask).join();

```

但是结果并不是很好，在不适用搜索词搜索的时候时间会达到 1~2 s，没加之前是400~500 ms，相比于使用异步之前慢了一倍多。

### 方案二：使用线程池进行异步

创建线程池配置类

```java
@Configuration
public class ThreadPoolExecutorConfig {

    @Bean
    public ThreadPoolExecutor threadPoolExecutor(){
        ThreadFactory threadFactory = new ThreadFactory() {
            private int count = 1;
            @Override
            public Thread newThread(@NotNull Runnable r) {
                Thread thread = new Thread(r);
                thread.setName("线程" + count);
                count++;
                return thread;
            }
        };

        // 线程池
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
            4, // 核心线程数
            8, // 最大线程数
            100, // 存活时间
            TimeUnit.SECONDS, // 时间单位
            new ArrayBlockingQueue<>(4), // 工作队列
            threadFactory, // 线程工厂
            new CallerRunsPolicy() // 拒绝策略
        );
        return threadPoolExecutor;
    }
}

```

在`SearchController`中对三个业务异步化

比如帖子

```java
CompletableFuture<Page<PostVO>> postTask = CompletableFuture.supplyAsync(() -> {
    // 帖子
    PostQueryRequest postQueryRequest = new PostQueryRequest();
    postQueryRequest.setSearchText(searchText);
    Page<PostVO> postVOPage = postService.listPostVOByPage(postQueryRequest, request);
    return postVOPage;
}, threadPoolExecutor);

```

加入线程池，前端响应搜索也没有明显的效果，依旧是 700ms~1.05s

## 聚合接口优化

优化点：怎么让前端既可以一次搜索出所有的数据，又可以分别获取数据（分页场景）

解决方案：

新增一个`type`字段，不同的请求传入不同的`type`，前端传`type`调用后端的一个接口，后端根据`type`的调用不同的`Service`查询

比如：前端传入的 type 是 user，那后端执行 `userService.listUserVOByPage()`

```java
如果 type == null
    就搜索出所有数据
如果 type != null {
    如果type合法
        就搜索出对应的数据
    否则报错
}
    

```

### 最初实现：

对于需要多次使用的常量可以定义成一个枚举值，比如本项目的 post, user, picture

第一阶段（优点shi山代码）：

使用`if-else`和`switch case`实现

switch 部分：

```java
switch (searchEnum) {
    case POST:
        // 帖子
        PostQueryRequest postQueryRequest = new PostQueryRequest();
        postQueryRequest.setSearchText(searchText);
        Page<PostVO> postVOPage = postService.listPostVOByPage(postQueryRequest, request);
        searchVO.setPostList(postVOPage.getRecords());
        break;
    case PICTURE:
        Page<Picture> picturePage = pictureService.searchPicture(searchText, 1, 20);
        searchVO.setPictureList(picturePage.getRecords());
        break;
    case USER:
        //用户
        UserQueryRequest userQueryRequest = new UserQueryRequest();
        Page<UserVO> userVOPage = userService.listUserVOByPage(userQueryRequest, request);
        searchVO.setUserList(userVOPage.getRecords());
        break;
}

```

if-else 部分:

```java
ThrowUtils.throwIf(StringUtils.isBlank(type), ErrorCode.PARAMS_ERROR);
if (searchEnum == null) {
    异步化的代码
} else {
    switch {
    }
}

```



# 设计模式

## 门面模式

介绍：帮助我们用户（客户端）更轻松实现功能，不需要关心背后实现的细节

聚合搜索业务类都是门面模式：即前端不用去管后端从哪里、怎么去取不同的数据，怎么去聚合不同来源的数据

当调用系统（接口）的客户端起来很麻烦的时候，那应该去考虑一下门面模式了

![画板](https://cdn.nlark.com/yuque/0/2025/jpeg/56119019/1752675692720-89e2cfe8-82d0-4a8f-8d76-2c42d6a5d384.jpeg)



（个人感觉这个模式在本项目体现不大）

在聚合搜索项目里面：将 `SearchController`的`SearchAll`封装到管理包的`SearchFacade`，然后`controller`直接调用这个门面方法就行了，感觉只是减少controller层的代码



## 适配模式

为什么使用适配模式：

定义一套统一的数据源接入标准

- 什么数据源允许接入？
- 你的数据源接入时要满足什么要求？
- 需要接入方法注意什么事情？

问题：假如说我们的系统已经支持搜索功能，但是原有的方法参数和我们的规范不一致，怎么办？

回答：使用适配器模式：通过转换，让两个系统能够完成对接。

### 本系统要求

任何接入我们系统的数据，它必须要能够根据关键词搜素，并且能够根据分页搜索

通过生明接口的方式来定义规范



## 注册器模式（本质也是单例模式）

提前通过一个 Map 或者其他类型存储好后面需要调用的对象

优点：减少了`if...else...`或者`switch...case...`，代码量减少了，可维护性可扩展性提高了。



# Elastic Stack

官网：[https://www.elastic.co/cn/](https://www.elastic.co/cn/)

包含了数据的整合 -> 提取 -> 存储 -> 使用，一整套

各组件介绍：

- beats 套件：从不同类型的文件 / 应用中采集数据，比如：a,b,c,d,e,aa,cc
- Logstash：从多个采集器或者数据源中抽取 / 转换数据，向 es 发送，比如：a,bb,cc
- elasticsearch：存储、查询数据
- kibana：可视化 es 的数据

![](https://cdn.nlark.com/yuque/0/2025/svg/56119019/1752888708529-4c6b70cd-971b-4181-8ef4-83569316af98.svg)



## 安装 ES

官网安装路径：[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/zip-windows.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/zip-windows.html)

## 安装 kibana

官网安装路径：[https://www.elastic.co/guide/en/kibana/7.17/windows.html](https://www.elastic.co/guide/en/kibana/7.17/windows.html)



# Elasticsearch

> 把它当作 MySQL 一样的数据库去学习和理解

入门：

- Index 索引 -> MySQL 里的表（table）
- 建表、增删改查（查询需要的学习时间最多）
- 用客户端去调用 ElasticSearch（3种）
- 语法：SQL、代码的方法（4种语法）

ES 相比于 MySQL，能够自动帮我们做分词，能够非常高效、灵活地查询内容



## 索引（倒排索引）

正向索引：理解为书籍的目录，可以快速帮你找到对应的内容（怎么根据页码找到文章）

倒排索引：怎么根据内容找到文章

举个例子：

- 文章 A：你好，我是 rapper
- 文章 B：小马你好，我是小野

切词：

- 你好，我是，rapper
- 小马，你好，我是，小野

构建倒排索引表：

| **词** | **内容 id** |
| ------ | ----------- |
| 你好   | 文章 A，B   |
| 我是   | 文章 A，B   |
| rapper | 文章 A      |
| 小马   | 文章 B      |
| 小野   | 文章 B      |

用户搜：“小马小野”

ES 先切词：小马，小野

然后去倒排索引表找对应的文章

# <font style="color:rgb(60, 60, 88);">额外知识：什么是 RESTful？</font>

<font style="color:rgb(60, 60, 88);">RESTful 就是用 </font>**<font style="color:rgb(60, 60, 88);">HTTP 协议本身的方式</font>**<font style="color:rgb(60, 60, 88);">（GET、POST、PUT、DELETE 等）来操作资源，让接口设计更简洁、统一、可扩展。</font>

# ES 的几种调用方式

## 1）restful api 调用（http 请求）

GET 请求：[http://localhost:9200/](http://localhost:9200/)

curl 可以模拟请求

```bash
curl -X GET "localhost:9200/?pretty"

```

ES 的启动端口

- 9200：给外部用户（客户端调用）的接口
- 9300：给 ES 集群调用的（外部调用不了）

2）kibana devtool

- 可以通过命令提示符给出的访问端口访问：[http://localhost:5601/app/home#/](http://localhost:5601/app/home#/)
- 可以自由地对 ES 进行操作（本质也是 restful）
- devtool 不建议生产环境使用



# ES 的语法

## DSL

JSON 格式，好理解；和 http 兼容性最好，应用最广。

忘了 DSL 语法就看官网：

[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/getting-started.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/getting-started.html)

### 1）建表、插入数据

```json
POST post/_doc
{
  "title": "lantz的烂摊子",
  "@timestamp": "2099-05-06T16:21:15.000Z",
  "event": {
    "original": "192.0.2.42 - - [06/May/2099:16:21:15 +0000] \"GET /images/bg.jpg HTTP/1.0\" 200 24736"
  }
}

```



### 2）查询数据

```json
GET logs-my_app-default/_search
{
  "query": {
    "match_all": { }
  },
  "sort": [
    {
      "@timestamp": "desc"
    }
  ]
}

```

根据 id 去查询

```json
GET post/_doc/103-IZgBWqTNecbn6RxN

```

### 3）修改数据

```json
POST post/_doc/103-IZgBWqTNecbn6RxN 
{
  "title" : "lantz的烂摊子",
  "tag": "烂摊子，爱咋的咋咋滴"
}

```

### 4）删除

删除索引

```json
GET post1

```

删除数据流式索引

```json
DELETE _data_stream/logs-my_app-default

```

使用`_id`删除索引

```json
DELETE post/_doc/2E0BIpgBWqTNecbnlhxU

```

## EQL

专门用来查询 ECS 文档（标准指标文档）的数据的语法，更加规范，但只适用于特定场景（比如事件流）

文档地址：

[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/eql-ex-threat-detection.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/eql-ex-threat-detection.html)

### 创建数据

```json
POST post/_doc
{
  "title" : "lantz的烂摊子",
  "tag": "烂摊子，爱咋的咋咋滴"
}

```

### 查询数据

```json
GET post/_eql/search
{
  "query": """
    any where 1==1               
  """,
  "size": 200                                               
}

```



## SQL

文档：[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/sql-getting-started.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/sql-getting-started.html)

sql 学习成本低，但是可能需要插件支持，性能较低



### 建表

```json
PUT /library/book/_bulk?refresh
{"index":{"_id": "Leviathan Wakes"}}
{"name": "Leviathan Wakes", "author": "James S.A. Corey", "release_date": "2011-06-02", "page_count": 561}
{"index":{"_id": "Hyperion"}}
{"name": "Hyperion", "author": "Dan Simmons", "release_date": "1989-05-26", "page_count": 482}
{"index":{"_id": "Dune"}}
{"name": "Dune", "author": "Frank Herbert", "release_date": "1965-06-01", "page_count": 604}

```

### 查询数据

```json
POST /_sql?format=txt
{
  "query": "SELECT * FROM library WHERE release_date < '2000-01-01'"
}

# 查询结果
    author     |     name      |  page_count   |      release_date      
---------------+---------------+---------------+------------------------
Dan Simmons    |Hyperion       |482            |1989-05-26T00:00:00.000Z
Frank Herbert  |Dune           |604            |1965-06-01T00:00:00.000Z


```



## Mapping

文档：[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/explicit-mapping.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/explicit-mapping.html)

可以理解为数据表结构，有哪些字段、类型

ES 支持动态 mapping，表结构可以动态改变，而不像 MySQL 必须手动建表，没有的字段不能创建（ES 更省事）

总的来说就是 ES 的 mapping 想要在表结构中添加新的字段直接添加就可以了，而 MySQL 就需要通过修改表新增一个 column。

<font style="color:rgb(60, 60, 88);">对新写入的文档，ES 可以直接使用新字段，不必像 MySQL 那样事先改表，这对运维更友好；但让旧数据也拥有新字段的代价、后期回滚与磁盘消耗，并不必然比 MySQL 轻。是否‘更快’要看具体场景与数据量。</font>

> 性能要从实际场景、代价（内存、磁盘空间等考虑）、维护和是否可回滚判断

### 创建表

```json
PUT user
{
  "mappings": {
    "properties": {
      "age":    { "type": "integer" },  
      "email":  { "type": "keyword"  }, 
      "name":   { "type": "text"  },
      "phone": { "type": "keyword" }
    }
  }
}

```

### 更新表结构

```json
PUT user/_mapping
{
  "properties": {
    "user-id": {
      "type": "keyword",
      "index": false
    }
  }
}

```

### 获取表数据

```json
GET user/_mapping

```

# Elasticsearch 概念

ES  索引（Index）-> 表

ES field（字段）-> 列

Mapping 表结构：

- 自动生成 mapping
- 手动生成 mapping

## 分词器

指定了分词规则

内置的分词器：[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/analysis-analyzers.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/analysis-analyzers.html)

### 空格分词器：whitespace

```json
POST _analyze
{
  "analyzer": "whitespace",
  "text": "The 2 QUICK Brown-Foxes jumped over the lazy dog's bone."
}

```

结果：The, 2, QUICK, Brown-Foxes, jumped, over, the, lazy, dog's bone

```json
[ The, 2, QUICK, Brown-Foxes, jumped, over, the, lazy, dog's, bone. ]

```



## IK 分词器（ES 插件）

> 扩展：如何让 ik 按自己想法分词

下载地址：[https://release.infinilabs.com/analysis-ik/stable/](https://release.infinilabs.com/analysis-ik/stable/)

中文学习文档：[https://github.com/infinilabs/analysis-ik?tab=readme-ov-file](https://github.com/infinilabs/analysis-ik?tab=readme-ov-file)

下载完之后放到 elaticsearch 的 plugin 文件夹里

### 词典：

`ik_smart` 和 `ik_max_word`的区别：举例小黑子

`ik_smart`：智能分词，尽量选择最像一个词的拆分方式，比如：“小”，“黑子”

`ik_max_word`：尽可能地分词，可以包括组合词，比如：“小黑”，“黑子”

### 打分机制

比如：

1. 张三是学生
2. 张三是小学生
3. 我是小学生

用户搜索：

1. 张三：第一条最高，因为第一条匹配了关键词，而且更短（匹配比例更大）
2. 张三小学生：张，三，小学生，比分：2 > 1 > 3

## Java 操作 ES

### 1）ES 官方的 Java API

[https://www.elastic.co/guide/en/elasticsearch/client/java-api-client/7.17/_getting_started.html](https://www.elastic.co/guide/en/elasticsearch/client/java-api-client/7.17/_getting_started.html)

### 2）ES 以前的官方 Java API，HighLevelRestClient

该 API 已废弃

### 3）Spring Data Elaticsearch（推荐）

spring-data 系列：spring 提供的操作数据的框架

spring-data-redis：操作 redis 的一套方法

spring-data-mongodb：操作 mongodb 的一套方法

spring-data-elasticsearch：操作 elasticsearch 的一套方法

官方网址：[https://docs.spring.io/spring-data/elasticsearch/docs/4.4.10/reference/html/#preface](https://docs.spring.io/spring-data/elasticsearch/docs/4.4.10/reference/html/#preface)

自定义方法：用户可以指定接口的方法名称，框架帮你自动生成查询

## 用 ES 实现搜索接口

### 1、建表（建立索引）

MySQL 数据库表结构：

```sql
create table if not exists post
(
    id         bigint auto_increment comment 'id' primary key,
    title      varchar(512)                       null comment '标题',
    content    text                               null comment '内容',
    tags       varchar(1024)                      null comment '标签列表（json 数组）',
    thumbNum   int      default 0                 not null comment '点赞数',
    favourNum  int      default 0                 not null comment '收藏数',
    userId     bigint                             not null comment '创建用户 id',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除',
    index idx_userId (userId)
) comment '帖子' collate = utf8mb4_unicode_ci;

```



ES Mapping :

id（可以不放到字段设置里）

ES 中，尽量存放需要用户筛选（搜索）的数据

关键词解释：

- `aliases`：别名（为了后续方便数据迁移）
- 字段类型是`text`，这个字段是可以划分的、可模糊查询
- 字段类型是`keyword`，只能完全匹配、精确查询
- `analyzer`：存储时生效的分词器；用`ik_max_word`，拆得更碎、更多，更容易被查询出来
- `search_analyzer`：查询时生效的分词器；用`ik_smart`，更偏向于用户想搜的分词

表结构：

```json
POST 
{
  "aliases": {
    "post": {}
  },
  "mappings": {
    "properties": {
      "title": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart",
        "fields": {
          "keyword": {
            "type": "keyword",
            "ignore_above": 256
          }
        }
      },
      "content": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart",
        "fields": {
          "keyword": {
            "type": "keyword",
            "ignore_above": 256
          }
        }
      },
      "tags": {
        "type": "keyword"
      },
      "thumbNum": {
        "type": "long"
      },
      "favourNum": {
        "type": "long"
      },
      "userId": {
        "type": "keyword"
      },
      "createTime": {
        "type": "date"
      },
      "updateTime": {
        "type": "date"
      },
      "isDelete": {
        "type": "keyword"
      }
    }
  }
}

```

如果想要`text`类型的分词字段也支持精确查询，可以创建`keyword`类型的子字段

```json
"fields": {
  "keyword": {
    "type": "keyword",
    "ignore_above": 256 // 超过字符数则忽略查询
  }
}

```

### 2、增删改查

#### 第一种方式

继承`ElasticsearchRepository<PostEsDTO, Long>`，默认提供了简单的增删改查，多用于可预期的、相对复杂的查询、自定义查询，返回结果相对简单直接。

下面是 ES 提供的 CRUD 的源码

```java
@NoRepositoryBean
public interface CrudRepository<T, ID> extends Repository<T, ID> {
    <S extends T> S save(S entity);

    <S extends T> Iterable<S> saveAll(Iterable<S> entities);

    Optional<T> findById(ID id);

    boolean existsById(ID id);

    Iterable<T> findAll();

    Iterable<T> findAllById(Iterable<ID> ids);

    long count();

    void deleteById(ID id);

    void delete(T entity);

    void deleteAllById(Iterable<? extends ID> ids);

    void deleteAll(Iterable<? extends T> entities);

    void deleteAll();
}

```

ES 中，"_"开头的字段表示系统默认字段，比如`_id`，如果系统不指定，会自动生成。但是不会在`_source`中补充 id 的值，需要自己手动补充

举个例子：

手动生成的 id：

`"id" : 3,`

```json
{
  "_index" : "post",
  "_type" : "_doc",
  "_id" : "3",
  "_score" : 1.0,
  "_source" : {
    "_class" : "com.yupi.lantzSS.model.dto.post.PostEsDTO",
    "id" : 3,
    "title" : "lantz的烂摊子",
    "content" : "lantz的烂摊子，什么都是浮云，神来救救我",
    "tags" : [
      "摆烂",
      "生活"
    ],
    "userId" : 1,
    "createTime" : "2025-07-22T13:38:26.621Z",
    "updateTime" : "2025-07-22T13:38:26.621Z",
    "isDelete" : 0
  }
}

```

ES 自动生成的，没有 `id`，只有系统默认的`_id`，而且 ES 生成的 id 是String 类型的

```json
"hits" : {
  "total" : {
    "value" : 1,
    "relation" : "eq"
  },
  "max_score" : 1.0,
  "hits" : [
    {
      "_index" : ".ds-logs-my_app-default-2025.07.22-000001",
      "_type" : "_doc",
      "_id" : "fhZfMpgBpPIBUY4lPJC3",
      "_score" : 1.0,
      "_source" : {
        "title" : "lantz的烂摊子",
        "@timestamp" : "2099-05-06T16:21:15.000Z",
        "event" : {
          "original" : """192.0.2.42 - - [06/May/2099:16:21:15 +0000] "GET /images/bg.jpg HTTP/1.0" 200 24736"""
        }
      }
    }
  ]
}

```

ES 支持根据方法名自动生成方法，只需要调用而不需要再实现这个方法的逻辑，也就是说即创即用（不需要在`impl`包实现）。比如：

```java
List<PostEsDTO> findByTitle(String title);

List<PostEsDTO> findByTags(List<String> tags);

```

#### 第二种方式

> 适合复杂的查询

`Spring`默认给我们提供的操作 es 的客户端对象`ElasticsearchRestTemplate`，也提供了增删改查，`ElasticsearchRestTemplate`的增删改查更加灵活，适用于更复杂的操作，返回结果更完整，但需要自己解析

三个步骤：

1. 取参数
2. 把参数组合为 ES 支持的搜索条件
3. 从返回值中取结果

查询 DSL 可能要用的官方文档：

参考文档：

- [https://www.elastic.co/guide/en/elasticsearch/reference/7.17/compound-queries.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/compound-queries.html)
- [https://www.elastic.co/guide/en/elasticsearch/reference/7.17/query-filter-context.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/query-filter-context.html)

示例代码解释：

```json
GET post/_search
{
  "query": { 
    "bool": { // 组合条件
      "must": [ // 必须都满足
        { "match": { "title":   "鱼皮"        }}, // match 模糊查询
        { "match": { "content":   "知识星球"        }}
      ],
      "filter": [ 
        { "term":  { "status": "published" }}, // term 精确查询
        { "range": { "publish_date": { "gte": "2015-01-01" }}} // range 范围查询
      ]
    }
  }
}


```

`wildcard`：模糊查询

`regexp`：正则匹配查询

查询结果中，score 代表匹配分数

一定要先在`devtool`测试 DSL，再翻译成 Java

根据 Mapping 表结构构造出需要查询的 DSL，然后对照每个作用域翻译成 Java，一层层刨析

DSL：

```json
{
  "query": {
    "bool": {
      "must_not": [
        {
          "match": {
            "title": ""
          }
        },
      ]
      "should": [
        {
          "match": {
            "title": ""
          }
        },
        {
          "match": {
            "desc": ""
          }
        }
      ],
      "filter": [
        {
          "term": {
            "isDelete": 0
          }
        },
        {
          "term": {
            "id": 1
          }
        },
        {
          "term": {
            "tags": "java"
          }
        },
        {
          "term": {
            "tags": "框架"
          }
        }
      ],
      "minimum_should_match": 0
    }
  },
  "from": 0, // 分页
  "size": 5, // 分页
  "_source": ["name", "_createTime", "desc", "reviewStatus", "priority", "tags"], // 要查的字段
  "sort": [ // 排序
    {
      "priority": {
        "order": "desc"
      }
    },
    {
      "_score": {
        "order": "desc"
      }
    },
    {
      "publishTime": {
        "order": "desc"
      }
    }
  ]
}


```

翻译后 Java：

```java
Long id = postQueryRequest.getId();
Long notId = postQueryRequest.getNotId();	
String searchText = postQueryRequest.getSearchText();
String title = postQueryRequest.getTitle();
String content = postQueryRequest.getContent();
List<String> tagList = postQueryRequest.getTags();
List<String> orTagList = postQueryRequest.getOrTags();
Long userId = postQueryRequest.getUserId();
// es 起始页为 0
long current = postQueryRequest.getCurrent() - 1;
long pageSize = postQueryRequest.getPageSize();
String sortField = postQueryRequest.getSortField();
String sortOrder = postQueryRequest.getSortOrder();
BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
// 过滤
boolQueryBuilder.filter(QueryBuilders.termQuery("isDelete", 0));
if (id != null) {
    boolQueryBuilder.filter(QueryBuilders.termQuery("id", id));
}
if (notId != null) {
    boolQueryBuilder.mustNot(QueryBuilders.termQuery("id", notId));
}
if (userId != null) {
    boolQueryBuilder.filter(QueryBuilders.termQuery("userId", userId));
}
// 必须包含所有标签
if (CollUtil.isNotEmpty(tagList)) {
    for (String tag : tagList) {
        boolQueryBuilder.filter(QueryBuilders.termQuery("tags", tag));
    }
}
// 包含任何一个标签即可
if (CollUtil.isNotEmpty(orTagList)) {
    BoolQueryBuilder orTagBoolQueryBuilder = QueryBuilders.boolQuery();
    for (String tag : orTagList) {
        orTagBoolQueryBuilder.should(QueryBuilders.termQuery("tags", tag));
    }
    orTagBoolQueryBuilder.minimumShouldMatch(1);
    boolQueryBuilder.filter(orTagBoolQueryBuilder);
}
// 按关键词检索
if (StringUtils.isNotBlank(searchText)) {
    boolQueryBuilder.should(QueryBuilders.matchQuery("title", searchText));
    boolQueryBuilder.should(QueryBuilders.matchQuery("description", searchText));
    boolQueryBuilder.should(QueryBuilders.matchQuery("content", searchText));
    boolQueryBuilder.minimumShouldMatch(1);
}
// 按标题检索
if (StringUtils.isNotBlank(title)) {
    boolQueryBuilder.should(QueryBuilders.matchQuery("title", title));
    boolQueryBuilder.minimumShouldMatch(1);
}
// 按内容检索
if (StringUtils.isNotBlank(content)) {
    boolQueryBuilder.should(QueryBuilders.matchQuery("content", content));
    boolQueryBuilder.minimumShouldMatch(1);
}
// 排序
SortBuilder<?> sortBuilder = SortBuilders.scoreSort();
if (StringUtils.isNotBlank(sortField)) {
    sortBuilder = SortBuilders.fieldSort(sortField);
    sortBuilder.order(CommonConstant.SORT_ORDER_ASC.equals(sortOrder) ? SortOrder.ASC : SortOrder.DESC);
}
// 分页
PageRequest pageRequest = PageRequest.of((int) current, (int) pageSize);
// 构造查询
NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
        .withPageable(pageRequest).withSorts(sortBuilder).build();
SearchHits<PostEsDTO> searchHits = elasticsearchRestTemplate.search(searchQuery, PostEsDTO.class);
Page<Post> page = new Page<>();
page.setTotal(searchHits.getTotalHits());
List<Post> resourceList = new ArrayList<>();
// 查出结果后，从 db 获取最新动态数据（比如点赞数）
if (searchHits.hasSearchHits()) {
    List<SearchHit<PostEsDTO>> searchHitList = searchHits.getSearchHits();
    List<Long> postIdList = searchHitList.stream().map(searchHit -> searchHit.getContent().getId())
            .collect(Collectors.toList());
    List<Post> postList = baseMapper.selectBatchIds(postIdList);
    if (postList != null) {
        Map<Long, List<Post>> idPostMap = postList.stream().collect(Collectors.groupingBy(Post::getId));
        postIdList.forEach(postId -> {
            if (idPostMap.containsKey(postId)) {
                resourceList.add(idPostMap.get(postId).get(0));
            } else {
                // 从 es 清空 db 已物理删除的数据
                String delete = elasticsearchRestTemplate.delete(String.valueOf(postId), PostEsDTO.class);
                log.info("delete post {}", delete);
            }
        });
    }
}
page.setRecords(resourceList);
return page;

```

动静分离设计：先模糊筛选静态数据，查出数据后，再根据查到的内容 id 去数据库查找到 动态数据。



# 数据同步

一般来说，如果做查询搜索功能，使用 ES 来模糊搜索，但是数据是存放在 MySQL 里的，所以就需要我们把 MySQL 中的数据和 ES 进行同步，保证数据一致性（以 MySQL 为主）

![画板](https://cdn.nlark.com/yuque/0/2025/jpeg/56119019/1753369626594-e520ffd6-5e8e-46df-bc1d-533cb3f5cffd.jpeg)

首次安装完 ES，把 MySQL 数据全量同步到 ES 里，写一个单次脚本

有四种方式进行数据同步，全量同步（首次）+ 增量同步（新数据）

1. 定时任务：规定多少时间同步一次数据，找到 MySQL 过去几分钟内的数据（至少是定时周期的 2 倍），比如定时 2min 1 次，那下一次同步就要找到 MySQL 过去 4 min以上的数据，然后更新到 ES
   1. 优点：简单，占用资源少，不用引入第三方中间件
   2. 缺点：有时间差，如果刚好在这个时间差里有大量数据需要读写，就会使得 MySQL 的压力过大，性能下降，而且 ES 那边也不能及时收到读写的数据
   3. 应用场景：数据短时间内不同步影响不大，或者数据几乎不发生修改，也就是读多写少
2. 双写：写数据的时候，必须也去写 ES；更新删除数据库同理
   1. 事务：建议先保证 MySQL 写成功，如果 ES 写失败了，可以通过定时任务 + 日志 + 告警进行检测和修复（补偿）
3. 用`Logstash`数据同步管道（一般需要配合 kafka 消息队列 + beats 采集器）
4. `Canal`监听`MySQL Binlog`，实时同步

## Logstash

> 传输和处理数据的管道

官方文档：

[https://www.elastic.co/guide/en/logstash/7.17/installing-logstash.html](https://www.elastic.co/guide/en/logstash/7.17/installing-logstash.html)

下载地址：

[https://www.elastic.co/downloads/past-releases/logstash-7-17-29](https://www.elastic.co/downloads/past-releases/logstash-7-17-29)

### 优缺点：

好处：用起来方便，插件多

缺点：成本更大、一般要配合其他组件使用（比如 kafka）



![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753368940578-15a34f3b-05a0-4900-95ff-e9615e2dba04.png)

### 配置路径

需要配置`LS_JAVA_HOME`路径`C:\Program Files\Java\jdk1.8.0_221`

### Logstash 启动命令

```shell
D:\CompileSoft\Elasticsearch\logstash-7.17.29\bin>
logstash.bat -e "input { stdin { } } output { stdout {} }"

```

### 快速开始文档

[https://www.elastic.co/guide/en/logstash/7.17/first-event.html](https://www.elastic.co/guide/en/logstash/7.17/first-event.html)

[https://www.elastic.co/guide/en/logstash/7.17/running-logstash-windows.html](https://www.elastic.co/guide/en/logstash/7.17/running-logstash-windows.html)

在启动后的命令窗口中随便输入一个英文字符我们可以得到：

版本信息、输入的消息、输入消息的时间戳以及输入消息所在的主机名称

```shell
# 输入
lantz
# 输出
{
      "@version" => "1",
       "message" => "lantz\r",
    "@timestamp" => 2025-07-26T15:33:25.806Z,
          "host" => "Lantz-XiaoXinPro"
}

```

### 怎么手动启动 Logstash

官方文档：[https://www.elastic.co/guide/en/logstash/7.17/running-logstash-windows.html](https://www.elastic.co/guide/en/logstash/7.17/running-logstash-windows.html)

示例（监听 UDP）：

执行命令：

```shell
D:\CompileSoft\Elasticsearch\logstash-7.17.29>.\bin\logstash.bat -f .\config\mytask.conf

```

`mytask.conf`文件

- 位置

```shell
D:\CompileSoft\Elasticsearch\logstash-7.17.29\config

```

- 内容

```shell
# Sample Logstash configuration for receiving
# UDP syslog messages over port 514

input {
  udp {
    port => 514
    type => "syslog"
  }
}

output {
  stdout { codec => rubydebug }
}

```

### 把 MySQL 同步给 ES 

> 同步之前一定要先启动 ES 和 Kibana

可能会遇到的问题：找不到 MySQL 的 jar 包

解决：将包路径改为绝对路径，如下

```bash
jdbc_driver_library => "D:\CompileSoft\Elasticsearch\logstash-7.17.29\config\mysql-connector-java-8.0.29.jar"

```

终端启动命令

```shell
.\bin\logstash.bat -f .\config\mytask.conf

```

对应的`mytask.conf`

```bash
# Sample Logstash configuration for receiving
# UDP syslog messages over port 514
# */5 * * * * : 每五分钟执行一次

input {
  jdbc {
    jdbc_driver_library => "D:\CompileSoft\Elasticsearch\logstash-7.17.29\config\mysql-connector-java-8.0.29.jar"
    jdbc_driver_class => "com.mysql.jdbc.Driver"
    jdbc_connection_string => "jdbc:mysql://localhost:3306/lanSS"
    jdbc_user => "root"
    jdbc_password => "20031002"
    parameters => { "favorite_artist" => "Beethoven" }
    schedule => "*/5 * * * *"
    statement => "SELECT * from post where 1 = 1"
  }
}

output {
  stdout { codec => rubydebug }
}

```

解释`schedule`字段的意思

在 Cron 表达式里，5 个字段从左到右依次是：

- 第 1 个 *：分钟（0–59）
  - 表示“每分钟”。
- 第 2 个 *：小时（0–23）
  - 表示“每小时”。
- 第 3 个 *：日（1–31）
  - 表示“每一天”。
- 第 4 个 *：月（1–12）
  - 表示“每个月”。
- 第 5 个 *：星期（0–6，0 代表星期日）
  - 表示“每星期几都行”。

所以 "`*****`"（或写成 "`* * * * *`"）就是“每分钟都执行”

举个例子：

- **<font style="color:rgb(60, 60, 88);">每小时整点执行一次</font>**<font style="color:rgb(60, 60, 88);">  
  </font>`<font style="color:rgb(71, 101, 130);background-color:rgba(27, 31, 35, 0.05);">0 * * * *</font>`<font style="color:rgb(60, 60, 88);">  
  </font><font style="color:rgb(60, 60, 88);">解释：第 0 分钟、每小时、每天、每月、每星期。</font>
- **<font style="color:rgb(60, 60, 88);">每 5 分钟执行一次</font>**<font style="color:rgb(60, 60, 88);">  
  </font>`<font style="color:rgb(71, 101, 130);background-color:rgba(27, 31, 35, 0.05);">*/5 * * * *</font>`<font style="color:rgb(60, 60, 88);">  
  </font><font style="color:rgb(60, 60, 88);">解释：每 5 分钟一次（0,5,10,15…），其余字段全为 </font>`<font style="color:rgb(71, 101, 130);background-color:rgba(27, 31, 35, 0.05);">*</font>`<font style="color:rgb(60, 60, 88);"> 表示“不限”</font>



提问：增量配置：是不是可以只查最新更新的？

回答：可以记录上次更新数据的时间，只查出来 > 该更新时间的数据

预编译 SQL 的优点：

1. 灵活
2. 模板好理解
3. 快（有缓存）
4. 部分防注入



`sql_last_value`是去上次查到的数据的最后一行的指定的字段，如果要全量更新，

只要删除掉`D:\CompileSoft\Elasticsearch\logstash-7.17.29\data\plugins\inputs\jdbc\logstash_jdbc_last_run`文件即可，这个文件存储了上次同步到的数据

```nginx
# Sample Logstash configuration for receiving
# UDP syslog messages over port 514

input {
  jdbc {
    jdbc_driver_library => "D:\CompileSoft\Elasticsearch\logstash-7.17.29\config\mysql-connector-java-8.0.29.jar"
      jdbc_driver_class => "com.mysql.jdbc.Driver"
      jdbc_connection_string => "jdbc:mysql://localhost:3306/lanSS"
      jdbc_user => "root"
      jdbc_password => "20031002"
      parameters => { "favorite_artist" => "Beethoven" }
    schedule => "*/5 * * * *"
      statement => "SELECT * from post where updatetime > :sql_last_value"
      use_column_value => true
      tracking_column_type => "timestamp"
      tracking_column => "updatetime"
      jdbc_default_timezone => "Asia/Shanghai"
  }
}

output {
  stdout { codec => rubydebug }
}


```



注意查询语句中要按`updateTime`排序，保证最后一条数据是最大的

```nginx
# Sample Logstash configuration for receiving
# UDP syslog messages over port 514

input {
  jdbc {
    jdbc_driver_library => "D:\CompileSoft\Elasticsearch\logstash-7.17.29\config\mysql-connector-java-8.0.29.jar"
    jdbc_driver_class => "com.mysql.jdbc.Driver"
    jdbc_connection_string => "jdbc:mysql://localhost:3306/lanSS"
    jdbc_user => "root"
    jdbc_password => "20031002"
    parameters => { "favorite_artist" => "Beethoven" }
    schedule => "*/5 * * * *"
    statement => "SELECT * from post where updatetime > :sql_last_value and updaTime < now() order by desc"
    use_column_value => true
    tracking_column_type => "timestamp"
    tracking_column => "updatetime"
    jdbc_default_timezone => "Asia/Shanghai"
  }
}

output {
  stdout { codec => rubydebug }

  elasticsearch {
        hosts => "localhost:9200"
        index => "post"
        document_id => "%{id}"
      }
}

```

存在的问题：

1. 字段全变成小写了
2. 多了一些不想同步的字段

过滤：

官方文档：[https://www.elastic.co/guide/en/logstash/7.17/plugins-filters-mutate.html](https://www.elastic.co/guide/en/logstash/7.17/plugins-filters-mutate.html)

```nginx
# Sample Logstash configuration for receiving
# UDP syslog messages over port 514

input {
  jdbc {
    jdbc_driver_library => "D:\CompileSoft\Elasticsearch\logstash-7.17.29\config\mysql-connector-java-8.0.29.jar"
    jdbc_driver_class => "com.mysql.jdbc.Driver"
    jdbc_connection_string => "jdbc:mysql://localhost:3306/lanSS"
    jdbc_user => "root"
    jdbc_password => "20031002"
    parameters => { "favorite_artist" => "Beethoven" }
    schedule => "*/5 * * * *"
    statement => "SELECT * from post where updatetime > :sql_last_value and updateTime < now() order by updateTime desc"
    use_column_value => true
    tracking_column_type => "timestamp"
    tracking_column => "updatetime"
    jdbc_default_timezone => "Asia/Shanghai"
  }
}


filter {

    mutate {
        rename => {
          "userid" => "userId"
          "updatetime" => "updateTime"
          "createtime" => "createTime"
          "isdelete" => "isDelete"
        }
        remove_field => [ "thumbnum", "favournum" ]
    }
}


output {
  stdout { codec => rubydebug }

  elasticsearch {
        hosts => "localhost:9200"
        index => "post"
        document_id => "%{id}"
      }
}

```

### 创建一个仪表版，对数据进行可视化

第一步：进入 `dashboards` -> 点击`create dashboard`-> 点击`create visualization`

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753615372764-9e8d198f-17a8-46ba-99a3-813c5f0326f4.png)

第二步：创建索引

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753615548979-92b2b900-bfca-4c78-8991-658733a57ae5.png)

第三步：创建完之后返回`dashboard`创建虚拟数据看板，将可用字段拖进去看板，然后右上角选择时间段即可

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753615687441-1c6b437f-bd44-4f34-8ebb-04e7c8bd5e79.png)

最后要记得保存数据

## Canal -- 订阅数据库流水的同步方式

参考文档：[https://github.com/alibaba/canal/](https://github.com/alibaba/canal/)

优点：实时同步，实时性非常强

原理：数据库每次修改时，会修改 binlog 文件，只要监听该文件的修改，就能第一时间得到消息并处理。

### Canal 是干嘛的

帮助监听 binlog，并解析 binlog 为可以理解的内容

canal 伪装成 MySQL 的从节点（slave），获取主节点（master）要拷贝给从节点（slave）的 binlog

![](https://camo.githubusercontent.com/b25ada35f0b07f9f8c75b79ee6b1711f12d52f6e72e4214ba6fcdcf3b29d62dd/68747470733a2f2f696d672d626c6f672e6373646e696d672e636e2f32303139313130343130313733353934372e706e67)

快速开始文档：

[https://github.com/alibaba/canal/wiki/QuickStart](https://github.com/alibaba/canal/wiki/QuickStart)

Windows 下找到 MySQL 的安装目录，并在根目录新建文件`my.ini`，写入内容：

```properties
[mysqld]
log-bin=mysql-bin # 开启 binlog
binlog-format=ROW # 选择 ROW 模式
server_id=1 # 配置 MySQL replaction 需要定义，不要和 canal 的 slaveId 重复

```

问题：如果这个文件已经存在了怎么办？

答：直接写到已在的文件当中。

问：更新数据库 canal 没有监听到修改信息？？

答：查看canal的配置是否为官方要求的

```sql
show variables like 'log_bin';
// 对应 log-bin=mysql-bin # 开启 binlog

```

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753972513043-44df06f2-0b7c-48e9-987a-6ceb4a4e9192.png)

```sql
show variables where Variable_name like '%binlog_format%';
// 对应binlog-format=ROW # 选择 ROW 模式

```

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753972486032-97b951ff-6350-4207-9263-943f7bd27b52.png)



# 压力测试

学习文档：[https://blog.csdn.net/weixin_45189665/article/details/125278218](https://blog.csdn.net/weixin_45189665/article/details/125278218)

官方文档：[https://jmeter.apache.org/download_jmeter.cgi](https://jmeter.apache.org/download_jmeter.cgi)

找到 jar 包：`D:\CompileSoft\Elasticsearch\apache-jmeter-5.6.3\bin\ApacheJMeter.jar` 启动

操作步骤：

1、创建线程组：

<font style="color:rgb(60, 60, 88);">setUp 线程组（前置线程组）</font>  
<font style="color:rgb(60, 60, 88);">作用：在</font>**<font style="color:rgb(60, 60, 88);">所有</font>**<font style="color:rgb(60, 60, 88);">其他线程组</font>**<font style="color:rgb(60, 60, 88);">开始之前</font>**<font style="color:rgb(60, 60, 88);">先跑一次，用来做“全局初始化”</font>

<font style="color:rgb(60, 60, 88);">tearDown 线程组（后置线程组）  
</font><font style="color:rgb(60, 60, 88);">作用：在</font>**<font style="color:rgb(60, 60, 88);">所有</font>**<font style="color:rgb(60, 60, 88);">其他线程组</font>**<font style="color:rgb(60, 60, 88);">全部跑完后</font>**<font style="color:rgb(60, 60, 88);">才执行，用来做“全局清理”。</font>

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753799466162-7479b052-f4a0-45fe-9e98-0e5a19b60d11.png)

设置线程属性：Jmter 可以创建线程模拟真实用户，Ramp-up 为每段时间依次执行用户的请求，比如下图Ramp-up 的时间设为 1s，那么就要求在 1s 内把 10 个用户全部启动

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753799551336-88bfa1e5-ecf1-416b-aefd-3389c8fc8479.png)

创建线程就像模拟真实用户来给当前系统发送请求，然后我们对系统进行压力测试

2、创建 HTTP 信息头管理器

添加请求头信息：Content-Type:application/json

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753800359818-5b3c3da4-a70a-47c2-92a9-23b664f3af39.png) 

3、创建 HTTP 请求、响应断言、结果树和聚合报告

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753803076868-c7455b95-a3a2-4c61-81c5-63823e9fa6e2.png)

HTTP 请求数据设置示例：

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753803113673-9e8e6430-d190-40d1-9135-1486cc272570.png)

响应断言可以设置测试格式为：

```plain
"code":0

```

聚合报告

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753886232645-ee55623c-0663-44e2-b503-db8668ccecfb.png)

99% 百分位：99% 的用户的请求响应时间都在这个时间段内

吞吐量：每秒处理的 qps（<font style="color:rgb(60, 60, 88);">QPS（Queries Per Second）是每秒钟处理的请求数量）</font>

## 方法二

也可以使用命令提示符来执行压力测试

打开 jmeter 的 bin 目录，执行下面命令

相关参数说明：

testplan -> bin 目录下新建文件夹

testplan/test.jmx -> 将测试数据保存到该文件夹下

testplan/result/result.txt -> 在 testplan 文件夹下新建 reslut 文件夹，并新建 result.txt 文件用于保存测试结果

testplan/webreport -> 为 web 报告路径

```shell
jmeter -n -t testplan/test.jmx -l testplan/result/result.txt -e -o testplan/webreport

```

执行成功之后 webreport 会得到一个类似下图

![](https://cdn.nlark.com/yuque/0/2025/png/56119019/1753890069243-dbcc54a2-d98a-48c2-bd36-a446e4770da9.png)

# 搜索建议（Suggesters）-- 建议器

> todo

官方文档：[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/search-suggesters.html](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/search-suggesters.html)

<font style="color:rgb(60, 60, 88);">建议器的作用：建议器是一种功能强大的工具，用来提供自动补全或搜索建议功能。建议器通过分析用户输入并返回相关的建议，能够极大地提高用户体验和搜索效率。</font>

```json
POST post/_search
{
  "query" : {
    "match": {
      "content": "长篇小说看不完"
    }
  },
  "suggest" : {
    "my-suggestion" : {
      "text" : "长篇小说看不完",
      "term" : {
        "field" : "content"
      }
    }
  }
}

```



# 搜索高亮 -- highlight

官方文档：[https://www.elastic.co/guide/en/elasticsearch/reference/7.17/highlighting.html#highlight-all](https://www.elastic.co/guide/en/elasticsearch/reference/7.17/highlighting.html#highlight-all)

```json
GET post/_search
{
  "query": {
    "match": { "content": "学习" }
  },
  "highlight": {
    "fields": {
      "content": {
        "pre_tags": ["<span>"], "post_tags": ["</span>"]
      }
    }
  }
}

```

## 后端实现

使用`HighlightBuilder`构建高亮内容

```java
// 高亮构建器配置
HighlightBuilder highlightBuilder = new HighlightBuilder();
// 设置高亮字段（根据搜索字段动态添加）
if (StringUtils.isNotBlank(searchText)) {
    highlightBuilder.field("title")
    .field("description")
    .field("content");
}
// 设置高亮样式
highlightBuilder.preTags("<span>")
.postTags("</span>")
.requireFieldMatch(false);  // 允许跨字段匹配
// 构造查询
NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
        .withPageable(pageRequest)
        .withSorts(sortBuilder)
        .withHighlightBuilder(highlightBuilder) // 注入高亮配置
        .build();

```

构建完高亮内容后，把高亮内容传给 content 返回给数据库

```java
// 获取高亮内容
searchHitList.stream().forEach(searchHit -> {
    Long postId = searchHit.getContent().getId();
    List<String> highlightFieldsContent = searchHit.getHighlightField("content");
    List<String> highlightFieldsTitle = searchHit.getHighlightField("title");
    Post post = idPostMap.get(postId).get(0);
    if (CollUtil.isNotEmpty(highlightFieldsContent) && CollUtil.isNotEmpty(highlightFieldsTitle)) {
        // 每篇文章只匹配第一个高亮内容
        String contentHighlight = highlightFieldsContent.get(0);
        String titleHighlight = highlightFieldsTitle.get(0);
        if (StrUtil.isNotBlank(contentHighlight)) {
            post.setContent(contentHighlight);
            post.setTitle(titleHighlight);
        }
        resourceList.add(post);
    }
});

```

## 前端展示

只需要在`postList.vue`添加下面的语句即可

```vue
<template #description>
  <p v-html="item.content"></p>
</template>

```













