# 敏感词AOP校验系统实现总结

## 项目概述

基于Spring AOP的敏感词自动校验和拦截系统，支持对帖子、评论、招募等多种内容类型进行敏感词检测，并根据不同级别进行相应处理。

## 系统架构

### 1. 核心组件

#### 1.1 枚举类

- **ContentTypeEnum** (`com.aba1.entity.enums.ContentTypeEnum`)
    - 定义内容类型：POST（帖子）、COMMENT（评论）、WANTED（招募）
    - 使用枚举确保类型安全

#### 1.2 注解

- **@SensitiveCheck** (`com.aba1.annotation.SensitiveCheck`)
    - 作用于方法级别
    - 参数：
        - `value`: ContentTypeEnum - 内容类型
        - `fields`: String[] - 需要校验的字段名称数组

#### 1.3 AOP切面

- **SensitiveCheckAspect** (`com.aba1.aspect.SensitiveCheckAspect`)
    - 拦截所有带有 @SensitiveCheck 注解的方法
    - 提取目标字段内容进行敏感词检测
    - 根据级别进行相应处理
    - 记录拦截信息
    - 更新敏感词拦截次数

#### 1.4 服务层

- **SensitiveWordCheckService** (`com.aba1.service.SensitiveWordCheckService`)
    - 接口定义敏感词检查、记录拦截、更新统计等方法

- **SensitiveWordCheckServiceImpl** (`com.aba1.service.impl.SensitiveWordCheckServiceImpl`)
    - 实现敏感词文本检测逻辑
    - 查询生效的敏感词（status=0）
    - 根据级别进行处理：
        - 1级：警告
        - 2级：替换为 *
        - 3级：禁止发布
    - 保存拦截记录到数据库
    - 更新敏感词拦截次数

#### 1.5 策略模式（工厂模式）

- **SensitiveWordHandler** (`com.aba1.strategy.SensitiveWordHandler`)
    - 策略接口，定义处理方法

- **实现类**：
    - `PostSensitiveWordHandler` - 处理帖子
    - `CommentSensitiveWordHandler` - 处理评论
    - `WantedSensitiveWordHandler` - 处理招募

- **SensitiveWordHandlerFactory** (`com.aba1.strategy.SensitiveWordHandlerFactory`)
    - 工厂类，根据类型获取对应的处理器
    - 使用Spring依赖注入自动注册所有Handler

#### 1.6 数据传输对象

- **SensitiveCheckResult** (`com.aba1.entity.dto.SensitiveCheckResult`)
    - 封装敏感词检查结果
    - 包含：是否通过、最高级别、检测到的敏感词列表、处理后的文本、提示信息

## 处理流程

```
用户请求
    ↓
Controller层
    ↓
Service层方法（带@SensitiveCheck注解）
    ↓
AOP拦截器
    ↓
提取需要检查的字段内容
    ↓
调用SensitiveWordCheckService.checkText()
    ↓
遍历所有生效的敏感词进行匹配
    ↓
根据级别处理：
    - 1级：记录警告日志，允许发布
    - 2级：替换为*，允许发布
    - 3级：抛出BusinessException，禁止发布
    ↓
记录拦截信息到interception_records表（使用REQUIRES_NEW独立事务）
    ↓
更新敏感词的interception_quantity字段（+1）（使用REQUIRES_NEW独立事务）
    ↓
【重要】即使3级禁止发布，拦截记录和次数也会成功保存
    ↓
调用策略处理器进行业务处理
    ↓
继续执行原方法或返回异常
```

## 数据库设计

### sensitive_words（敏感词表）

```sql
CREATE TABLE `sensitive_words` (
    `id` bigint NOT NULL COMMENT '敏感词ID',
    `word` varchar(255) NOT NULL COMMENT '敏感词',
    `level` int DEFAULT '3' COMMENT '级别（1=警告，2=替换，3=禁止）',
    `interception_quantity` int DEFAULT '0' COMMENT '拦截次数',
    `sensitive_words_status` char(1) DEFAULT '0' COMMENT '状态（0=生效，1=停用）',
    PRIMARY KEY (`id`),
    KEY `idx_word` (`word`)
) COMMENT='敏感词表';
```

### interception_records（拦截记录表）

```sql
CREATE TABLE `interception_records` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '拦截记录ID',
    `interception_type` varchar(64) DEFAULT NULL COMMENT '类型（post/comment/wanted）',
    `interception_id` bigint DEFAULT NULL COMMENT '拦截对象ID',
    `interception_text` varchar(255) DEFAULT NULL COMMENT '拦截文本',
    PRIMARY KEY (`id`)
) COMMENT='拦截记录表';
```

## 使用示例

### 在Service层添加注解

```java
@Service("postInfoService")
public class PostInfoServiceImpl implements PostInfoService {
    
    /**
     * 新增帖子 - 校验title和content字段
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.POST, fields = {"title", "content"})
    public Integer add(PostInfo bean) {
        return this.postInfoMapper.insert(bean);
    }
    
    /**
     * 修改帖子 - 校验title和content字段
     */
    @Override
    @SensitiveCheck(value = ContentTypeEnum.POST, fields = {"title", "content"})
    public Integer updatePostInfoByPostId(PostInfo bean, Integer postId) {
        return this.postInfoMapper.updateByPostId(bean, postId);
    }
}
```

### Controller层异常处理

```java
@RestController
@RequestMapping("/postInfo")
public class PostInfoController {
    
    @RequestMapping("/add")
    public ResponseVO add(PostInfo post) {
        try {
            postInfoService.add(post);
            return ResponseVO.success("发布成功");
        } catch (BusinessException e) {
            // 捕获3级敏感词异常
            return ResponseVO.error(e.getMessage());
        }
    }
}
```

## 技术特点

### 1. AOP面向切面编程

- 无侵入式设计，业务代码与敏感词校验逻辑解耦
- 只需添加注解即可实现敏感词校验

### 2. 策略模式+工厂模式

- 支持不同内容类型的定制化处理
- 易于扩展新的内容类型

### 3. 三级敏感词处理机制

- **1级（警告）**：记录日志，不影响用户操作，拦截次数+1
- **2级（替换）**：自动替换为*，保护内容合规性，拦截次数+1
- **3级（禁止）**：直接拦截，防止违规内容发布，**拦截次数+1**（使用独立事务确保记录）

### 4. 完整的日志追踪（独立事务保障）

- 记录所有拦截事件到数据库
- 统计敏感词拦截次数，便于分析
- **使用独立事务（REQUIRES_NEW）**：确保即使3级敏感词禁止发布导致外层事务回滚，拦截记录和拦截次数也能成功保存

### 5. 高性能设计

- 只查询生效的敏感词（status=0）
- 使用反射机制动态获取字段值
- 支持多字段批量校验

## 配置要求

### Maven依赖（如果没有）

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

### Spring配置

确保启用了AOP：

```java
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
}
```

## 扩展指南

### 添加新的内容类型

1. 在 `ContentTypeEnum` 中添加新类型

```java
NEW_TYPE("new_type", "新类型描述")
```

2. 创建对应的Handler

```java
@Component
public class NewTypeSensitiveWordHandler implements SensitiveWordHandler {
    @Override
    public Object handle(SensitiveCheckResult result, Object originalObject) {
        // 自定义处理逻辑
        return originalObject;
    }
    
    @Override
    public String getType() {
        return ContentTypeEnum.NEW_TYPE.getType();
    }
}
```

3. 在Service方法上使用注解

```java
@SensitiveCheck(value = ContentTypeEnum.NEW_TYPE, fields = {"content"})
public void publishNewType(NewTypeBean bean) {
    // 业务逻辑
}
```

### 自定义敏感词处理逻辑

修改对应的Handler实现类：

```java
@Override
public Object handle(SensitiveCheckResult result, Object originalObject) {
    if (result.getMaxLevel() == 1) {
        // 1级警告的自定义处理
        // 例如：发送通知给用户
    } else if (result.getMaxLevel() == 2) {
        // 2级替换的自定义处理
        // 例如：记录替换详情
    }
    return originalObject;
}
```

## 文件清单

### 新创建的文件

1. `ContentTypeEnum.java` - 内容类型枚举
2. `SensitiveCheck.java` - 敏感词校验注解
3. `SensitiveCheckResult.java` - 检查结果DTO
4. `SensitiveWordHandler.java` - 策略接口
5. `PostSensitiveWordHandler.java` - 帖子处理器
6. `CommentSensitiveWordHandler.java` - 评论处理器
7. `WantedSensitiveWordHandler.java` - 招募处理器
8. `SensitiveWordHandlerFactory.java` - 工厂类
9. `SensitiveWordCheckService.java` - 检查服务接口
10. `SensitiveWordCheckServiceImpl.java` - 检查服务实现
11. `SensitiveCheckAspect.java` - AOP切面类
12. `SensitiveCheckExample.java` - 使用示例

### 修改的文件

1. `PostInfoServiceImpl.java` - 添加了@SensitiveCheck注解

## 注意事项

1. **注解只对第一个参数有效**：确保需要校验的对象是方法的第一个参数
2. **字段必须存在**：指定的fields必须是目标对象的实际字段
3. **状态管理**：只有状态为"0"的敏感词才会被检测
4. **异常处理**：Controller层需要捕获BusinessException
5. **独立事务保障**：拦截记录和拦截次数更新使用 `REQUIRES_NEW` 传播级别，即使3级敏感词导致外层事务回滚，拦截数据也能成功保存
6. **性能考虑**：敏感词数量过多时可能影响性能，建议定期清理无用敏感词

## 测试建议

### 单元测试

```java
@Test
public void testSensitiveWordCheck() {
    PostInfo post = new PostInfo();
    post.setTitle("正常标题");
    post.setContent("包含敏感词的内容");
    
    // 1级敏感词：应该通过，但有警告
    // 2级敏感词：应该通过，内容被替换
    // 3级敏感词：应该抛出异常
}
```

### 集成测试

1. 测试不同级别敏感词的处理
2. 测试多个敏感词同时出现
3. 测试拦截记录是否正确保存
4. 测试拦截次数是否正确累加

## 总结

本系统实现了一套完整的敏感词自动校验机制，具有以下优势：

- ✅ 使用AOP实现无侵入式设计
- ✅ 支持三级敏感词处理策略
- ✅ 采用工厂模式支持多种内容类型
- ✅ 完整的日志记录和统计功能
- ✅ 易于扩展和维护
- ✅ 高性能和高可用性

通过简单的注解配置，即可为任何方法添加敏感词校验功能，大大提高了开发效率和系统的内容安全性。
