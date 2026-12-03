# 💬 온앤오프 (On&Off)

일상과 업무를 나눠 쓰는 Java 메신저입니다.
친구와는 **일상** 탭에서 1:1로 가볍게 대화하고, 팀과는 **업무** 탭에서 공지와 회의 기능이 있는 그룹 대화를 할 수 있습니다.

- **개발 기간**: 2026. 11. 4. ~ 2026. 11. 29.
- **시연 영상**: [YouTube에서 보기](https://www.youtube.com/watch?v=Wob3f5S9ihE)

## 🕹️ 주요 기능

### 회원
- 아이디 중복 확인 → 비밀번호 → 닉네임 설정 순서의 회원가입
- 로그인 / 로그아웃

### 친구 · 프로필
- 아이디로 친구 추가 (추가하면 양쪽 모두 친구가 됨)
- 상태 변경: 온라인 / 자리 비움 (친구 화면에 실시간 반영)
- 닉네임 · 상태 메시지 수정

### 일상 탭 (1:1 대화)
- 친구와 1:1 대화 (같은 친구와는 같은 대화방을 계속 사용)
- 상대방 입력 중 표시
- 버즈: 상대방 대화창 흔들기
- 안 읽은 메시지 표시

### 업무 탭 (그룹 대화)
- 친구를 초대해서 업무방 만들기
- 공지 설정 / 해제: 메시지 하나를 방 위쪽에 고정
- 회의 시작 / 종료
- 회의 독려 알림: 회의 중 일정 시간 동안 발언하지 않은 참여자에게 의견을 내 달라는 알림 표시

## 🚀 실행 방법

### 바로 사용하기

서버와 DB는 Railway에 배포되어 있습니다.
[Releases](../../releases)에서 실행 파일을 받아 실행하면 별도 설정 없이 접속할 수 있습니다.

Eclipse에서 실행할 때는 `src/client/network/ChatClient.java`를 실행하면 됩니다.
(`Protocol.java`의 기본 주소가 Railway 서버로 설정되어 있음)

### 테스트 계정

| 아이디 | 비밀번호 | 닉네임 |
|---|---|---|
| `chulsoo` | `1234` | 철수 |
| `younghee` | `1234` | 영희 |
| `minsu` | `1234` | 민수 |

- 철수–영희, 철수–민수는 이미 친구입니다. 영희–민수는 친구가 아니라서 친구 추가를 시험해 볼 수 있습니다.
- 철수로 로그인하면 영희와의 1:1 방에 안 읽은 메시지가 있고, '팀 프로젝트방'에는 공지가 고정되어 있습니다.

### 입력 규칙

| 항목 | 규칙 |
|---|---|
| 아이디 | 영문 소문자 + 숫자, 20자 이하 |
| 비밀번호 | 숫자만, 20자 이하 |
| 닉네임 | 20자 이하 |
| 상태 메시지 | 100자 이하 |
| 업무방 이름 | 50자 이하 |

### 내 PC에서 서버 직접 실행하기

1. **DB 만들기**: MySQL에서 `db/schema.sql` → `db/sample_data.sql` 순서로 실행
   - ⚠️ `schema.sql`은 기존 `on-and-off` DB를 지우고 새로 만듭니다.
2. **접속 정보 설정**: `db.properties.example`을 복사해서 프로젝트 맨 위 폴더에 `db.properties`로 저장하고 비밀번호 입력
3. **주소 변경**: `src/common/Protocol.java`의 `HOST`, `PORT`를 바꿉니다.
   - 예시: `HOST = "localhost"`, `PORT = 50023`
   - 서버도 `Protocol.PORT`로 열립니다.
4. **실행**: `server.network.ChatServer` 실행 → `client.network.ChatClient` 실행

## 🛠️ 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 언어 | Java 21 |
| 화면 | Swing |
| 통신 | TCP 소켓, JSON (Gson 2.10.1) |
| DB | MySQL (로컬) / MariaDB (Railway) |
| 서버 배포 | Railway |
| 개발 도구 | Eclipse |

## 📁 폴더 구조

```
on-and-off
├─ db/                     DB 생성 스크립트, 테스트 데이터
├─ lib/                    gson, mysql-connector-j
└─ src/
    ├─ client/             클라이언트 (MVC: controller, model, network, view)
    ├─ server/             서버 (network → service → dao, session)
    ├─ common/             서버·클라이언트 공통 (명령어 목록, 메시지 형식, 상수)
    └─ dto/                주고받는 데이터 (request / response / common)
```

### 서버 구조

```
ChatServer ──접속마다──▶ ClientHandler(사용자 1명당 스레드 1개)
                              │
                              ▼
                      CommandDispatcher ──▶ Service ──▶ DAO ──▶ DB
                                               │
                                               ▼
                                        SessionRegistry ──▶ 다른 접속자에게 알림
```

클라이언트와 서버는 `{"type": 명령어, "data": 내용}` 형식의 JSON으로 통신하며, 명령어는 `common/Command.java`에 정의되어 있습니다.

## 🗄️ DB 구조

| 테이블 | 내용 |
|---|---|
| `users` | 회원 |
| `friends` | 친구 관계 (양방향 저장) |
| `chat_rooms` | 대화방 (`DAILY` = 1:1, `WORK` = 업무방), 고정 공지 |
| `messages` | 메시지 |
| `room_members` | 대화방 참여자, 마지막으로 읽은 메시지 |

## 👥 팀원 및 역할

| 이름 | 담당 기능 | 협업·관리 |
|---|---|---|
| 하경 | 서버 네트워크, UserService | PM, Git·노션 관리 |
| 희원 | 클라이언트 네트워크, ChatService | 클라이언트 총괄 |
| 다솜 | GUI, RoomService, MeetingService | GUI 총괄, 발표 |
| 예안 | DB, FriendService | DB 총괄, Railway 배포 |

## 🤝 협업 규칙

- **브랜치**: `main`(완성본) / `develop`(통합) / `타입/작업이름`(작업용). PR은 항상 `develop`으로 올립니다.
- **커밋·PR 제목**: `[타입] 한 일` 예) `[feat] UserService 구현`
- **타입**: `feat` 기능 추가 · `fix` 버그 수정 · `docs` 문서 · `style` 스타일 · `refactor` 구조 개선 · `test` 테스트 · `chore` 기타
- `db.properties`(DB 비밀번호)는 올리지 않습니다.
