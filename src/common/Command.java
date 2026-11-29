package common;

import java.lang.reflect.Type;
import java.util.List;

import com.google.gson.reflect.TypeToken;

import dto.common.ChatRoomDTO;
import dto.common.MessageDTO;
import dto.common.UserDTO;
import dto.request.BuzzRequest;
import dto.request.ChatRequest;
import dto.request.FriendAddRequest;
import dto.request.IdCheckRequest;
import dto.request.JoinRequest;
import dto.request.LoginRequest;
import dto.request.MeetingEndRequest;
import dto.request.MeetingStartRequest;
import dto.request.NoticeSetRequest;
import dto.request.ProfileUpdateRequest;
import dto.request.RoomCreateRequest;
import dto.request.RoomEnterRequest;
import dto.request.RoomOpenRequest;
import dto.request.RoomReadRequest;
import dto.request.StatusRequest;
import dto.request.TypingRequest;
import dto.response.BuzzRecv;
import dto.response.ErrorDTO;
import dto.response.FriendAddResult;
import dto.response.IdCheckResult;
import dto.response.JoinResult;
import dto.response.LoginResult;
import dto.response.MeetingNoti;
import dto.response.NoticeNoti;
import dto.response.NudgeNoti;
import dto.response.ProfileUpdateResult;
import dto.response.RoomCreateResult;
import dto.response.RoomInfo;
import dto.response.StatusNoti;
import dto.response.TypingNoti;

/**
 * 서버와 클라이언트가 주고받는 모든 명령어(type).
 * 괄호 안은 그 명령어의 data를 담는 DTO 종류이고, data가 없으면 null이다.
 * Message.parse()가 이 정보를 보고 data를 알맞은 DTO로 바꾼다.
 *
 * 이름 규칙: 요청에 대한 응답은 반드시 "요청이름_RESULT"로 짓는다.
 * CommandDispatcher가 실패 응답을 보낼 때 이 규칙으로 응답 명령어를 찾는다.
 */

public enum Command {

    // ===== 4.1 회원 =====
    ID_CHECK(IdCheckRequest.class),                 // C→S
    ID_CHECK_RESULT(IdCheckResult.class),           // S→C
    JOIN(JoinRequest.class),                        // C→S
    JOIN_RESULT(JoinResult.class),                  // S→C
    LOGIN(LoginRequest.class),                      // C→S
    LOGIN_RESULT(LoginResult.class),                // S→C
    LOGOUT(null),                                   // C→S, data 없음 → {}

    // ===== 4.2 친구 =====
    FRIEND_ADD(FriendAddRequest.class),             // C→S
    FRIEND_ADD_RESULT(FriendAddResult.class),       // S→C
    FRIEND_NOTI(UserDTO.class),                     // S→C
    FRIEND_LIST(new TypeToken<List<UserDTO>>() { }.getType()),          // S→C

    // ===== 4.3 상태·프로필 =====
    STATUS(StatusRequest.class),                    // C→S
    STATUS_NOTI(StatusNoti.class),                  // S→C
    PROFILE_UPDATE(ProfileUpdateRequest.class),     // C→S
    PROFILE_UPDATE_RESULT(ProfileUpdateResult.class), // S→C
    PROFILE_NOTI(UserDTO.class),                    // S→C

    // ===== 4.4 대화방 =====
    ROOM_OPEN(RoomOpenRequest.class),               // C→S
    ROOM_ENTER(RoomEnterRequest.class),             // C→S
    ROOM_CREATE(RoomCreateRequest.class),           // C→S
    ROOM_CREATE_RESULT(RoomCreateResult.class),     // S→C
    ROOM_INFO(RoomInfo.class),                      // S→C
    ROOM_LIST(new TypeToken<List<ChatRoomDTO>>() { }.getType()),        // S→C
    ROOM_INVITED(ChatRoomDTO.class),                // S→C
    ROOM_READ(RoomReadRequest.class),               // C→S

    // ===== 4.5 채팅 =====
    CHAT(ChatRequest.class),                        // C→S
    CHAT_RECV(MessageDTO.class),                    // S→C
    TYPING(TypingRequest.class),                    // C→S
    TYPING_NOTI(TypingNoti.class),                  // S→C
    BUZZ(BuzzRequest.class),                        // C→S
    BUZZ_RECV(BuzzRecv.class),                      // S→C

    // ===== 4.6 업무 모드 =====
    NOTICE_SET(NoticeSetRequest.class),             // C→S
    NOTICE_NOTI(NoticeNoti.class),                  // S→C
    MEETING_START(MeetingStartRequest.class),       // C→S
    MEETING_END(MeetingEndRequest.class),           // C→S
    MEETING_NOTI(MeetingNoti.class),                // S→C
    NUDGE_NOTI(NudgeNoti.class),                    // S→C

    // ===== 4.7 공통 =====
    ERROR(ErrorDTO.class);                          // S→C _RESULT가 없는 실패·형식 오류 알림

    // ---------------------------------------------

    private final Type dataType; // 이 명령어의 data를 풀어낼 DTO 종류
    
    Command(Type dataType) {
        this.dataType = dataType;
    }

    // 이 명령어의 data를 어떤 DTO로 풀어야 하는지 알려줌
    // 하나짜리는 XxxDTO.class, data가 목록이면 TypeToken, data가 없으면 null
    public Type getDataType() {
        return dataType;
    }
}
