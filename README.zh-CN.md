# ReadQuest · 个人资料模块

[English](README.md) · [团队原项目](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/tree/bea58e23cf97977244624e5732cbeb4200919f7b)

我在 Daily Reading Tracker 团队中负责个人资料模块。读者和管理员都可以查看自己的资料、上传头像、修改用户名和签名，以及更改密码。

![使用默认头像和示例账号的读者资料页](images/readquest-profile.png)

[读者资料页](src/main/resources/templates/readinglog/profile.html)和[管理员资料页](src/main/resources/templates/administration/admin-profile.html)各自保留了对应角色的导航菜单，共用一套[页面样式](src/main/resources/static/css/readinglog/profile.css)和[交互逻辑](src/main/resources/static/js/readinglog/profile.js)。

## 修改用户名时发生了什么

1. [前端表单](src/main/resources/static/js/readinglog/profile.js#L54-L104)检查用户名是否为 4 至 20 个字符，然后把用户名和签名一起提交给服务器。
2. [Spring MVC 控制器](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L139-L166)根据当前登录账号查找用户。如果新用户名已被占用，页面会在输入框旁显示提示。如果可以使用，系统会同步更新违规记录中的用户名。
3. 保存后，控制器通过 [UserVo](src/main/java/com/group20/dailyreadingtracker/user/UserVo.java#L48-L58) 返回更新后的资料，页面直接显示新的用户名和签名。

## 其他功能与测试

| 功能 | 原始实现 |
| --- | --- |
| 加载资料 | [控制器](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L53-L80)读取当前用户的资料，分别加载读者或管理员页面。 |
| 更换头像 | [前端](src/main/resources/static/js/readinglog/profile.js#L10-L52)上传 JPEG 或 PNG 图片。[后端](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L82-L119)保存新文件并更新头像文件名。 |
| 修改密码 | [表单](src/main/resources/static/js/readinglog/profile.js#L106-L188)检查新密码的格式和两次输入是否一致。[后端](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L121-L137)核对当前密码，保存新密码后发送邮件通知。 |
| 单元测试 | [9 个测试用例](src/test/java/com/group20/dailyreadingtracker/user/UserControllerTest.java)覆盖资料页加载、头像上传、密码修改和用户名冲突。 |

## 源码与分工

这里保留了[团队提交 `bea58e2`](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/commit/bea58e23cf97977244624e5732cbeb4200919f7b) 中的个人资料模块及其测试，文件路径与源码保持原样。我和 Sofiia Mamonova 在 [UserController](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L24-L35) 和 [UserVo](src/main/java/com/group20/dailyreadingtracker/user/UserVo.java#L5-L17) 中共同署名。

运行模块和测试需要[完整项目](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/tree/bea58e23cf97977244624e5732cbeb4200919f7b)。共用的 [User 实体](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/User.java#L108-L118)、[密码修改请求](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/PasswordChangeRequest.java)和[导航样式](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/resources/static/css/readinglog/home.css)保留在原仓库。
