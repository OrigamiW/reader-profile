# ReadQuest · User profiles

[Simplified Chinese](README.zh-CN.md) · [Team project](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/tree/bea58e23cf97977244624e5732cbeb4200919f7b)

I was responsible for the profile module in Daily Reading Tracker. Readers and administrators can view their account details, upload a photo, edit their username and signature, and change their password.

![Reader profile with the default avatar and sample account details](images/readquest-profile.png)

The [reader page](src/main/resources/templates/readinglog/profile.html) and [administrator page](src/main/resources/templates/administration/admin-profile.html) have different navigation menus. They share the same [stylesheet](src/main/resources/static/css/readinglog/profile.css) and [JavaScript](src/main/resources/static/js/readinglog/profile.js).

## What happens when a reader changes their username

1. The [form](src/main/resources/static/js/readinglog/profile.js#L54-L104) checks that the username is 4 to 20 characters long and submits it with the signature.
2. The [Spring MVC controller](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L139-L166) looks up the signed-in user. If the new name is taken, the form shows an error next to the field. If it is available, the controller also updates the username in the violation log.
3. After saving the changes, the controller returns a [UserVo](src/main/java/com/group20/dailyreadingtracker/user/UserVo.java#L48-L58). The page displays the updated username and signature without a reload.

## Other features and tests

| Feature | Implementation |
| --- | --- |
| Profile pages | The [controller](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L53-L80) loads the signed-in user’s details for the reader or administrator view. |
| Avatar uploads | The [browser](src/main/resources/static/js/readinglog/profile.js#L10-L52) uploads a JPEG or PNG image. The [controller](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L82-L119) stores the new file and updates the avatar filename. |
| Password changes | The [form](src/main/resources/static/js/readinglog/profile.js#L106-L188) checks the new password’s format and confirmation. The [controller](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L121-L137) verifies the current password, saves the change and sends an email notification. |
| Unit tests | [Nine tests](src/test/java/com/group20/dailyreadingtracker/user/UserControllerTest.java) cover page loading, avatar uploads, password changes and username conflicts. |

## Source and credits

The profile module and its tests use the original files and paths from [team commit `bea58e2`](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/commit/bea58e23cf97977244624e5732cbeb4200919f7b). Sofiia Mamonova and I share credit for [UserController](src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L24-L35) and [UserVo](src/main/java/com/group20/dailyreadingtracker/user/UserVo.java#L5-L17).

To run the module and its tests, use the [full application](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/tree/bea58e23cf97977244624e5732cbeb4200919f7b). The shared [User entity](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/User.java#L108-L118), [password change request](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/PasswordChangeRequest.java) and [navigation styles](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/resources/static/css/readinglog/home.css) live in the team repository.
