package client.view.common;

import client.model.ChatModel;
import dto.common.ChatRoomDTO;
import dto.common.RoomType;
import dto.common.UserDTO;

// 일상방 상대방 조회 및 채팅방 제목 결정
public final class RoomDisplayHelper {
	private RoomDisplayHelper() {
	}

	// 1:1 채팅방에서 나와 대화하는 상대를 찾아서 UserDTO로 반환
	public static UserDTO peer(ChatRoomDTO room, ChatModel model) {
		if (room.getRoomType() != RoomType.DAILY || model.getMe() == null || room.getMembers() == null) {
			return null;
		}
		for (UserDTO member : room.getMembers()) {
			if (!member.getLoginId().equals(model.getMe().getLoginId())) {
				for (int i = 0; i < model.getFriends().size(); i++) {
					UserDTO friend = model.getFriends().get(i);
					if (friend.getLoginId().equals(member.getLoginId())) {
						return friend;
					}
				}
				return member;
			}
		}
		return null;
	}

	// 방 이름 설정
	public static String roomTitle(ChatRoomDTO room, UserDTO other) {
		if (other != null) {
			return other.getNickname();
		}
		if (room.getRoomName() != null && !room.getRoomName().isBlank()) {
			return room.getRoomName();
		}
		return "대화방 " + room.getRoomId();
	}
}
