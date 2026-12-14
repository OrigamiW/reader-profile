# 读者资料编辑器

[English](README.md)

读者可以选择头像、修改显示名、填写联系方式和个性签名。输入时，读者卡片会实时预览修改。保存后，页面将四个字段发送给 Spring Boot 接口。在同一浏览器会话中刷新页面，就能看到已保存的资料。

[查看编辑器与读者卡片截图](images/profile.png)

## 项目背景

我在[在线阅读追踪团队项目](https://github.com/EthanTianyiWu/Daily-Reading-Tracker)中参与开发了用户资料模块。原始仓库的[资料控制器](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L33)、[资料展示对象](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/UserVo.java#L15)和[用户模型](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/User.java#L56)中保留了我与队友的共同署名。

本仓库重新实现了可以单独运行的资料编辑流程。[前端](src/main/resources/static/)在本地保留草稿，方便预览或放弃修改。[后端](src/main/java/io/github/origamiw/reader/ProfileController.java)为每个 HTTP 会话分别保存一份资料。新会话从虚构读者的示例资料开始，连续 30 分钟无操作后会话失效。

## 本地运行

使用 JDK 17 或 21、Maven 3.9，在仓库根目录执行以下命令，运行测试并启动应用。

```sh
mvn clean package
java -jar target/reader-profile-1.0.0.jar
```

打开[读者资料页](http://127.0.0.1:8080/)，修改头像和签名，保存后刷新页面。在独立的隐私浏览窗口中访问同一地址，可以看到另一份独立资料。恢复示例只会重置当前会话。

## 接口与校验

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| GET | `/api/profile` | 读取当前会话中的资料。 |
| PUT | `/api/profile` | 校验四个字段，全部通过后替换已保存的资料。 |
| POST | `/api/profile/reset` | 恢复示例资料。 |

[资料对象](src/main/java/io/github/origamiw/reader/Profile.java)将显示名、联系方式和签名的长度分别限制为 40、100 和 160 个字符。显示名不能留空或只含空白字符，联系方式和签名可以清空。四种头像的标识为 `fern`、`sun`、`moon` 和 `wave`。

[MockMvc 测试](src/test/java/io/github/origamiw/reader/ProfileControllerTest.java)覆盖正常修改、无效请求、会话隔离和重置。校验失败时，已保存的资料保持不变。
