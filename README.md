# Reader Profile

[Simplified Chinese](README.zh-CN.md)

A reader can choose an avatar, edit a display name, add contact details and write a short signature. The card updates as they type. Saving sends the four fields to a Spring Boot API, and reloading the page restores the saved card for that browser session.

![Bookleaf profile editor with a reader card and a choice of four illustrated avatars](images/profile.png)

## Project background

I worked on user profiles in the [Daily Reading Tracker team project](https://github.com/EthanTianyiWu/Daily-Reading-Tracker). The original source credits me alongside my teammates on the [profile controller](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/UserController.java#L33), the [profile view object](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/UserVo.java#L15) and the [user model](https://github.com/EthanTianyiWu/Daily-Reading-Tracker/blob/bea58e23cf97977244624e5732cbeb4200919f7b/src/main/java/com/group20/dailyreadingtracker/user/User.java#L56).

This repository is a standalone reimplementation of the profile workflow. The [editor](src/main/resources/static/) uses a local draft so edits can be previewed and discarded. The [API](src/main/java/io/github/origamiw/reader/ProfileController.java) stores one profile per HTTP session. Each session begins with a fictional reader and expires after 30 minutes of inactivity.

## Run locally

Use JDK 17 or 21 and Maven 3.9. From the repository root, run the tests and start the application.

```sh
mvn clean package
java -jar target/reader-profile-1.0.0.jar
```

Open [Reader Profile](http://127.0.0.1:8080/), change the avatar and signature, save and reload. Open the same address in a separate private browser window to see an independent profile. **Restore sample** resets the current session.

## API and validation

| Method | Route | Behavior |
| --- | --- | --- |
| GET | `/api/profile` | Read the current profile. |
| PUT | `/api/profile` | Validate all four fields and replace the saved profile. |
| POST | `/api/profile/reset` | Restore the sample profile. |

The [profile record](src/main/java/io/github/origamiw/reader/Profile.java) limits the display name to 40 characters, contact details to 100 and the signature to 160. The name must contain visible text. Contact information and the signature may be empty. Avatar choices are `fern`, `sun`, `moon` and `wave`.

The [MockMvc tests](src/test/java/io/github/origamiw/reader/ProfileControllerTest.java) cover valid edits, rejected requests, session isolation and resets. A failed edit leaves the saved profile intact.
