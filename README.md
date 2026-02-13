# nacos-test

一个基于 Spring Boot 的示例项目，当前已扩展为一个轻量级 Java Agent 应用，支持：

- 代码生成（根据 prompt 生成 Java 代码骨架）
- 定时任务（按固定频率执行工作流）
- Agent 编排（通过工作流串联多个任务，支持自定义动作）

## Agent API

### 1) 生成代码

`POST /agent/code/generate`

```json
{
  "prompt": "实现一个订单服务",
  "className": "OrderService",
  "packageName": "com.demo.generated",
  "language": "java"
}
```

### 2) 执行工作流编排

`POST /agent/workflows/run`

```json
{
  "id": "wf-dev-1",
  "name": "dev-flow",
  "tasks": [
    {
      "id": "t1",
      "name": "codegen",
      "type": "CODE_GENERATION",
      "config": {
        "prompt": "生成一个可运行任务类",
        "className": "GeneratedTask"
      }
    },
    {
      "id": "t2",
      "name": "notify",
      "type": "CUSTOM_ACTION",
      "config": {
        "channel": "console"
      }
    }
  ]
}
```

### 3) 创建定时工作流

`POST /agent/schedules/fixed-rate`

```json
{
  "jobName": "daily-dev-assistant",
  "intervalSeconds": 60,
  "workflow": {
    "id": "wf-dev-1",
    "name": "dev-flow",
    "tasks": [
      {
        "id": "t1",
        "name": "codegen",
        "type": "CODE_GENERATION",
        "config": {
          "prompt": "生成定时巡检任务"
        }
      }
    ]
  }
}
```

### 4) 查看定时任务

`GET /agent/schedules`

### 5) 取消定时任务

`DELETE /agent/schedules/{jobId}`
