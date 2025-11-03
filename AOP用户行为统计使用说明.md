# AOP用户行为统计使用说明

## 功能概述

本项目实现了一个基于注解的AOP切面，用于监测用户动作行为并在Redis中记录统计信息。支持点赞帖子、收藏帖子、点赞评论等操作，统计周期分别为1天和7天。

## 核心组件

### 1. 注解类 (@UserActionStatistic)

- **位置**: `photo-common/src/main/java/com/aba1/annotation/UserActionStatistic.java`
- **功能**: 标记需要统计用户行为的方法
- **参数**:
    - `periods()`: 统计周期数组，默认[1, 7]（1天和7天）
    - `statisticType()`: 统计类型，默认USER_ACTION

### 2. AOP切面类 (UserActionStatisticAspect)

- **位置**: `photo-common/src/main/java/com/aba1/aspect/UserActionStatisticAspect.java`
- **功能**: 拦截带有@UserActionStatistic注解的方法，实现统计逻辑
- **特性**:
    - 自动识别新增/取消操作
    - 支持多周期统计
    - 使用Redis ZSET存储统计数据

### 3. 统计服务类 (UserActionStatisticService)

- **位置**: `photo-common/src/main/java/com/aba1/service/UserActionStatisticService.java`
- **功能**: 提供统计数据的查询接口
- **方法**:
    - `getUserActionStatistic()`: 获取用户行为统计
    - `getUserActionCount()`: 获取用户操作次数
    - `getHotTargetStatistic()`: 获取热门目标统计
    - `getTotalActionCount()`: 获取总操作次数
    - `getRecentDaysStatistic()`: 获取最近N天统计数据

## 使用方法

### 1. 启用AOP统计

在需要统计的方法上添加`@UserActionStatistic`注解：

```java

@Service("userActionService")
public class UserActionServiceImpl implements UserActionService {

    @Override
    @UserActionStatistic
    public void saveAction(UserAction bean) {
        // 原有的业务逻辑
        // AOP切面会自动拦截此方法并记录统计信息
    }
}
```

### 2. 查询统计数据

使用`UserActionStatisticService`查询统计数据：

```java

@Resource
private UserActionStatisticService userActionStatisticService;

// 获取用户行为统计
UserActionStatisticVO stat = userActionStatisticService.getUserActionStatistic(
        "user123",
        UserActionTypeEnum.POST_LIKE.getType(),
        1
);

// 获取热门帖子统计
List<HotTargetStatisticVO> hotPosts = userActionStatisticService.getHotTargetStatistic(
        UserActionTypeEnum.POST_LIKE.getType(),
        1,
        10
);
```

## Redis数据结构

### 统计Key格式

```
photo:stat:user_action:{action_type}:{period}d:{date_key}:{dimension}:{target_id}
```

**示例**:

- 帖子点赞1天统计: `photo:stat:user_action:post_like:1d:20241103:post:123`
- 评论点赞7天统计: `photo:stat:user_action:comment_like:7d:20241103:comment:456`

### 数据存储方式

- **存储结构**: Redis ZSET (有序集合)
- **Member**: 用户ID
- **Score**: 操作次数

## 新增/取消操作判断逻辑

AOP切面会自动判断操作类型：

1. **新增操作** (增加统计计数):
    - `actionTime`为null
    - `actionTime`距离当前时间小于1分钟

2. **取消操作** (减少统计计数):
    - `actionTime`不为空且距离当前时间超过1分钟

## 测试验证

### 单元测试

运行测试类验证AOP功能：

```java
UserActionStatisticAspectTest
```

### 演示类

查看演示类了解使用方法：

```java
UserActionStatisticServiceDemo
```

## 注意事项

1. **Redis配置**: 确保Redis服务正常运行
2. **时间同步**: 确保服务器时间准确，影响统计周期计算
3. **性能考虑**: 大量用户操作时，建议使用异步处理
4. **数据一致性**: AOP切面在业务方法执行后处理，确保数据一致性

## 扩展功能

如需扩展统计类型或周期，可修改：

1. `UserActionStatistic`注解的`periods()`参数
2. `UserActionStatisticAspect`中的统计逻辑
3. `UserActionStatisticService`中的查询方法

## 故障排除

1. **AOP不生效**: 检查注解是否正确添加，AspectJ配置是否正确
2. **Redis连接失败**: 检查Redis服务状态和配置
3. **统计数据异常**: 检查时间同步和操作判断逻辑