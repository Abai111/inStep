# 敏感词AOP校验系统使用说明

## 系统概述

基于AOP的敏感词校验和拦截系统，支持对帖子、评论、招募等内容进行敏感词检测和处理。

## 核心组件

### 1. 内容类型枚举 (ContentTypeEnum)

```java
public enum ContentTypeEnum {
    POST("post", "动态帖子"),
    COMMENT("comment", "评论"),
    WANTED("wanted", "招募");
}
```

### 2. 敏感词校验注解 (@SensitiveCheck)

```java
@SensitiveCheck(value = ContentTypeEnum.POST, fields = {"content"})
public void publishPost(PostInfo post) {
    // 业务逻辑
}
```

### 3. 敏感词级别

- **1级（警告）**：记录日志，但允许发布，拦截次数+1
- **2级（替换）**：自动将敏感词替换为 `*`，允许发布，拦截次数+1
- **3级（禁止）**：禁止发布，抛出 BusinessException，**拦截次数+1**（使用独立事务确保记录成功）

### 4. 工厂模式处理器

系统使用工厂模式管理不同类型的敏感词处理器：

- `PostSensitiveWordHandler` - 处理帖子
- `CommentSensitiveWordHandler` - 处理评论
- `WantedSensitiveWordHandler` - 处理招募

## 使用方法

### 基本使用

```java
@Service
public class PostService {
    
    /**
     * 发布帖子 - 校验content字段
     */
    @SensitiveCheck(value = ContentTypeEnum.POST, fields = {"content"})
    public void publishPost(PostInfo post) {
        // 1. AOP拦截器会自动检查post.content字段
        // 2. 如果发现3级敏感词，会抛出BusinessException
        // 3. 如果发现2级敏感词，会自动替换为*
        // 4. 如果发现1级敏感词，会记录日志但允许发布
        // 5. 拦截记录会保存到interception_records表
        // 6. 敏感词的拦截次数会自动+1
        
        // 您的业务逻辑
        postMapper.insert(post);
    }
}
```

### 多字段校验

```java
@SensitiveCheck(value = ContentTypeEnum.POST, fields = {"content", "title"})
public void updatePost(PostInfo post) {
    // 同时校验content和title字段
    postMapper.update(post);
}
```

### 自动字段检测

```java
@SensitiveCheck(ContentTypeEnum.COMMENT)
public void publishComment(CommentInfo comment) {
    // 不指定fields时，系统会自动检查以下字段：
    // content, text, description, title
    commentMapper.insert(comment);
}
```

## 处理流程

1. **拦截请求**：AOP切面拦截带有 @SensitiveCheck 注解的方法
2. **提取内容**：从方法参数中提取需要检查的字段
3. **敏感词检测**：遍历所有生效的敏感词进行匹配
4. **级别判断**：
    - 1级：记录警告日志
    - 2级：替换敏感词为 `*`
    - 3级：抛出异常，阻止发布
5. **记录拦截**：将拦截信息保存到数据库（**使用独立事务REQUIRES_NEW**）
6. **更新统计**：敏感词拦截次数+1（**使用独立事务REQUIRES_NEW**）
7. **重要**：即使3级敏感词禁止发布，拦截记录和拦截次数也会成功保存
7. **策略处理**：调用对应的处理器进行业务处理
8. **继续执行**：如果通过检查，继续执行原方法

## 数据库表

### sensitive_words（敏感词表）

- `id` - 敏感词ID
- `word` - 敏感词内容
- `level` - 级别（1/2/3）
- `interception_quantity` - 拦截次数
- `sensitive_words_status` - 状态（0=生效，1=停用）

### interception_records（拦截记录表）

- `id` - 记录ID
- `interception_type` - 类型（post/comment/wanted）
- `interception_id` - 内容ID
- `interception_text` - 拦截的文本内容

## 配置要求

确保在Spring配置中启用了AOP：

```java
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
    // AOP配置
}
```

## 注意事项

1. 注解只对第一个参数对象生效
2. 被校验的对象必须有对应的字段（使用反射获取）
3. 只检查状态为"0"（生效）的敏感词
4. 3级敏感词会阻止方法执行，需要在Controller层捕获BusinessException
5. 2级敏感词会修改原始对象的字段值
6. **重要**：所有级别的敏感词（包括3级禁止发布）都会记录拦截信息和更新拦截次数，使用独立事务（REQUIRES_NEW）确保即使外层事务回滚也能保存

## 扩展自定义处理器

如果需要为特定类型添加自定义处理逻辑，可以修改对应的Handler：

```java
@Component
public class PostSensitiveWordHandler implements SensitiveWordHandler {
    
    @Override
    public Object handle(SensitiveCheckResult result, Object originalObject) {
        // 自定义处理逻辑
        if (result.getMaxLevel() == 1) {
            // 1级警告的特殊处理
        }
        return originalObject;
    }
    
    @Override
    public String getType() {
        return ContentTypeEnum.POST.getType();
    }
}
```

## 示例Controller

```java
@RestController
@RequestMapping("/post")
public class PostController {
    
    @Resource
    private PostService postService;
    
    @PostMapping("/publish")
    public ResponseVO publishPost(@RequestBody PostInfo post) {
        try {
            postService.publishPost(post);
            return ResponseVO.success("发布成功");
        } catch (BusinessException e) {
            // 捕获3级敏感词的异常
            return ResponseVO.error(e.getMessage());
        }
    }
}
```

## 日志输出

系统会自动记录敏感词检测的日志：

```
INFO  - 检测到敏感词 [敏感词1, 敏感词2] 在 动态帖子 中, 级别: 2
WARN  - 内容包含1级敏感词: [警告词]
```
